package view;

import java.awt.Color;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;

final class Util {
    static final Color WARNA_UTAMA = new Color(30, 58, 95);
    static final Color WARNA_AKSEN = new Color(37, 99, 235);
    static final Color WARNA_LATAR = new Color(243, 245, 249);
    static final Color WARNA_GARIS = new Color(208, 214, 224);

    private Util() {
    }

    static String rupiah(double nilai) {
        return NumberFormat.getInstance(Locale.forLanguageTag("id-ID")).format(nilai);
    }

    static String kolomPk(Connection conn, String tabel) throws SQLException {
        DatabaseMetaData meta = conn.getMetaData();
        try (ResultSet rs = meta.getPrimaryKeys(conn.getCatalog(), null, tabel)) {
            if (rs.next()) {
                return rs.getString("COLUMN_NAME");
            }
        }
        return "id_" + tabel;
    }
}