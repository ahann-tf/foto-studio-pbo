package view;

import config.KoneksiDB;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

class DashboardPanel extends JPanel {

    private final JLabel lblSesiHariIni = new JLabel("-");
    private final JLabel lblSesiBulanIni = new JLabel("-");
    private final JLabel lblPendapatan = new JLabel("-");
    private final JLabel lblTotal = new JLabel("-");
    private final JLabel lblPesan = new JLabel(" ");
    private final DefaultTableModel modelJadwal;

    DashboardPanel(String namaAdmin, Runnable keBookingBaru) {
        setLayout(new BorderLayout(0, 14));
        setBackground(Util.WARNA_LATAR);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel sapaan = new JLabel("Selamat datang, " + namaAdmin);
        sapaan.setFont(new Font("SansSerif", Font.BOLD, 20));
        sapaan.setForeground(Util.WARNA_UTAMA);

        JLabel tanggal = new JLabel(LocalDate.now().format(
                DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.forLanguageTag("id-ID"))));
        tanggal.setForeground(new Color(100, 110, 125));

        JPanel teksSapaan = new JPanel(new GridLayout(2, 1));
        teksSapaan.setOpaque(false);
        teksSapaan.add(sapaan);
        teksSapaan.add(tanggal);

        JButton btnBaru = new JButton("+ Booking Baru");
        btnBaru.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnBaru.setBackground(Util.WARNA_AKSEN);
        btnBaru.setForeground(Color.WHITE);
        btnBaru.setFocusPainted(false);
        btnBaru.setPreferredSize(new Dimension(160, 38));
        btnBaru.addActionListener(e -> keBookingBaru.run());

        JPanel sisiTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        sisiTombol.setOpaque(false);
        sisiTombol.add(btnBaru);

        JPanel barisAtas = new JPanel(new BorderLayout());
        barisAtas.setOpaque(false);
        barisAtas.add(teksSapaan, BorderLayout.WEST);
        barisAtas.add(sisiTombol, BorderLayout.EAST);

        JPanel barisKartu = new JPanel(new GridLayout(1, 4, 12, 0));
        barisKartu.setOpaque(false);
        barisKartu.add(buatKartu("Sesi Hari Ini", lblSesiHariIni));
        barisKartu.add(buatKartu("Sesi Bulan Ini", lblSesiBulanIni));
        barisKartu.add(buatKartu("Pendapatan Bulan Ini (Lunas)", lblPendapatan));
        barisKartu.add(buatKartu("Total Semua Booking", lblTotal));

        JPanel atas = new JPanel(new BorderLayout(0, 14));
        atas.setOpaque(false);
        atas.add(barisAtas, BorderLayout.NORTH);
        atas.add(barisKartu, BorderLayout.CENTER);
        add(atas, BorderLayout.NORTH);

        modelJadwal = new DefaultTableModel(new String[]{"Tanggal", "Jam", "Pelanggan", "Paket", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int baris, int kolom) {
                return false;
            }
        };
        JTable tabel = new JTable(modelJadwal);
        tabel.setRowHeight(26);
        tabel.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));

        JScrollPane gulir = new JScrollPane(tabel);
        gulir.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Util.WARNA_GARIS), "Jadwal Sesi Terdekat",
                javax.swing.border.TitledBorder.LEFT, javax.swing.border.TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 13), Util.WARNA_UTAMA));
        add(gulir, BorderLayout.CENTER);

        lblPesan.setForeground(new Color(180, 40, 40));
        add(lblPesan, BorderLayout.SOUTH);
    }

    private JPanel buatKartu(String judul, JLabel nilai) {
        JPanel kartu = new JPanel(new BorderLayout(0, 6));
        kartu.setBackground(Color.WHITE);
        kartu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Util.WARNA_GARIS),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));

        JLabel lblJudul = new JLabel(judul);
        lblJudul.setForeground(new Color(100, 110, 125));

        nilai.setFont(new Font("SansSerif", Font.BOLD, 24));
        nilai.setForeground(Util.WARNA_UTAMA);

        kartu.add(lblJudul, BorderLayout.NORTH);
        kartu.add(nilai, BorderLayout.CENTER);
        return kartu;
    }

    void muat() {
        String hariIni = LocalDate.now().toString();
        String bulanIni = hariIni.substring(0, 7) + "%";

        modelJadwal.setRowCount(0);
        lblPesan.setText(" ");

        try (Connection conn = KoneksiDB.getConnection()) {
            lblSesiHariIni.setText(String.valueOf((long) nilai(conn,
                    "SELECT COUNT(*) FROM booking WHERE tanggal = ? AND status <> 'Dibatalkan'", hariIni)));
            lblSesiBulanIni.setText(String.valueOf((long) nilai(conn,
                    "SELECT COUNT(*) FROM booking WHERE tanggal LIKE ? AND status <> 'Dibatalkan'", bulanIni)));
            lblPendapatan.setText("Rp " + Util.rupiah(nilai(conn,
                    "SELECT COALESCE(SUM(total_harga), 0) FROM booking WHERE tanggal LIKE ? AND status = 'Lunas'", bulanIni)));
            lblTotal.setText(String.valueOf((long) nilai(conn, "SELECT COUNT(*) FROM booking")));

            String pkPelanggan = Util.kolomPk(conn, "pelanggan");
            String pkPaket = Util.kolomPk(conn, "paket");
            String sql = "SELECT b.tanggal, b.jam, p.nama, k.nama_paket, b.status FROM booking b "
                    + "JOIN pelanggan p ON b.id_pelanggan = p." + pkPelanggan + " "
                    + "JOIN paket k ON b.id_paket = k." + pkPaket + " "
                    + "WHERE b.tanggal >= ? AND b.status <> 'Dibatalkan' "
                    + "ORDER BY b.tanggal, b.jam LIMIT 10";

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, hariIni);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        modelJadwal.addRow(new Object[]{
                                rs.getString(1), rs.getString(2), rs.getString(3),
                                rs.getString(4), rs.getString(5)});
                    }
                }
            }
        } catch (SQLException ex) {
            lblSesiHariIni.setText("-");
            lblSesiBulanIni.setText("-");
            lblPendapatan.setText("-");
            lblTotal.setText("-");
            lblPesan.setText("Gagal memuat dashboard: " + ex.getMessage());
        }
    }

    private double nilai(Connection conn, String sql, String... parameter) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < parameter.length; i++) {
                ps.setString(i + 1, parameter[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0;
            }
        }
    }
}