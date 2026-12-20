package view;

import config.KoneksiDB;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.regex.Pattern;

class RiwayatPanel extends JPanel {

    private static final String[] KOLOM = {
            "ID", "Tanggal", "Jam", "Pelanggan", "Fotografer", "Paket", "Metode", "Total", "Status"};
    private static final int KOLOM_TOTAL = 7;
    private static final int KOLOM_STATUS = 8;

    private final DefaultTableModel model;
    private final TableRowSorter<DefaultTableModel> pengurut;
    private final JTextField txtCari = new JTextField();
    private final JLabel lblInfo = new JLabel(" ");
    private final JTable tabel;

    RiwayatPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(Util.WARNA_LATAR);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel judul = new JLabel("Riwayat Booking");
        judul.setFont(new Font("SansSerif", Font.BOLD, 20));
        judul.setForeground(Util.WARNA_UTAMA);

        JLabel lblCari = new JLabel("Cari:");
        txtCari.setPreferredSize(new Dimension(240, 30));

        JButton btnMuat = new JButton("Muat Ulang");
        btnMuat.setFocusPainted(false);
        btnMuat.addActionListener(e -> muat());

        JButton btnEdit = new JButton("Edit");
        btnEdit.setFocusPainted(false);
        btnEdit.addActionListener(e -> editBooking());

        JButton btnHapus = new JButton("Hapus");
        btnHapus.setFocusPainted(false);
        btnHapus.addActionListener(e -> hapusBooking());

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kanan.setOpaque(false);
        kanan.add(lblCari);
        kanan.add(txtCari);
        kanan.add(btnMuat);
        kanan.add(btnEdit);
        kanan.add(btnHapus);

        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        atas.add(judul, BorderLayout.WEST);
        atas.add(kanan, BorderLayout.EAST);
        add(atas, BorderLayout.NORTH);

        model = new DefaultTableModel(KOLOM, 0) {
            @Override
            public boolean isCellEditable(int baris, int kolom) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int kolom) {
                if (kolom == 0) return Integer.class;
                if (kolom == KOLOM_TOTAL) return Double.class;
                return String.class;
            }
        };

        tabel = new JTable(model);
        tabel.setRowHeight(26);
        tabel.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        pengurut = new TableRowSorter<>(model);
        tabel.setRowSorter(pengurut);
        tabel.getColumnModel().getColumn(KOLOM_TOTAL).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object nilai) {
                setText(nilai instanceof Number n ? "Rp " + Util.rupiah(n.doubleValue()) : "");
                setHorizontalAlignment(SwingConstants.RIGHT);
            }
        });
        tabel.getColumnModel().getColumn(0).setPreferredWidth(50);

        add(new JScrollPane(tabel), BorderLayout.CENTER);

        lblInfo.setForeground(new Color(100, 110, 125));
        add(lblInfo, BorderLayout.SOUTH);

        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                terapkanFilter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                terapkanFilter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                terapkanFilter();
            }
        });
    }

    private void terapkanFilter() {
        String teks = txtCari.getText().trim();
        pengurut.setRowFilter(teks.isEmpty() ? null : RowFilter.regexFilter("(?i)" + Pattern.quote(teks)));
    }

    private void editBooking() {
        int barisTampil = tabel.getSelectedRow();
        if (barisTampil == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris booking yang ingin diubah terlebih dahulu.");
            return;
        }

        int barisModel = tabel.convertRowIndexToModel(barisTampil);
        int idBooking = Integer.parseInt(model.getValueAt(barisModel, 0).toString());
        String tanggalLama = model.getValueAt(barisModel, 1).toString();
        String jamLama = model.getValueAt(barisModel, 2).toString();
        String statusLama = model.getValueAt(barisModel, KOLOM_STATUS).toString();

        JTextField txtTanggal = new JTextField(tanggalLama);
        JTextField txtJam = new JTextField(jamLama);
        JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"Lunas", "Menunggu Pembayaran", "Dibatalkan"});
        cmbStatus.setSelectedItem(statusLama);

        Object[] form = {
                "Tanggal (YYYY-MM-DD):", txtTanggal,
                "Jam:", txtJam,
                "Status:", cmbStatus
        };

        int hasil = JOptionPane.showConfirmDialog(this, form, "Edit Booking #" + idBooking, JOptionPane.OK_CANCEL_OPTION);
        if (hasil == JOptionPane.OK_OPTION) {
            try (Connection conn = KoneksiDB.getConnection()) {
                String pkBooking = Util.kolomPk(conn, "booking");
                String sql = "UPDATE booking SET tanggal = ?, jam = ?, status = ? WHERE " + pkBooking + " = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, txtTanggal.getText().trim());
                    ps.setString(2, txtJam.getText().trim());
                    ps.setString(3, cmbStatus.getSelectedItem().toString());
                    ps.setInt(4, idBooking);
                    ps.executeUpdate();
                }
                muat();
                JOptionPane.showMessageDialog(this, "Data booking berhasil diperbarui.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Gagal mengubah data: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void hapusBooking() {
        int barisTampil = tabel.getSelectedRow();
        if (barisTampil == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris booking yang ingin dihapus terlebih dahulu.");
            return;
        }

        int barisModel = tabel.convertRowIndexToModel(barisTampil);
        int idBooking = Integer.parseInt(model.getValueAt(barisModel, 0).toString());

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin menghapus booking #" + idBooking + "?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi == JOptionPane.YES_OPTION) {
            try (Connection conn = KoneksiDB.getConnection()) {
                String pkBooking = Util.kolomPk(conn, "booking");
                String sql = "DELETE FROM booking WHERE " + pkBooking + " = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, idBooking);
                    ps.executeUpdate();
                }
                muat();
                JOptionPane.showMessageDialog(this, "Data booking berhasil dihapus.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Gagal menghapus data: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    void muat() {
        model.setRowCount(0);
        lblInfo.setForeground(new Color(100, 110, 125));

        try (Connection conn = KoneksiDB.getConnection()) {
            String pkBooking = Util.kolomPk(conn, "booking");
            String pkPelanggan = Util.kolomPk(conn, "pelanggan");
            String pkFotografer = Util.kolomPk(conn, "fotografer");
            String pkPaket = Util.kolomPk(conn, "paket");

            String sql = "SELECT b." + pkBooking + ", b.tanggal, b.jam, p.nama, f.nama, k.nama_paket, "
                    + "b.metode_bayar, b.total_harga, b.status FROM booking b "
                    + "JOIN pelanggan p ON b.id_pelanggan = p." + pkPelanggan + " "
                    + "JOIN fotografer f ON b.id_fotografer = f." + pkFotografer + " "
                    + "JOIN paket k ON b.id_paket = k." + pkPaket + " "
                    + "ORDER BY b.tanggal DESC, b.jam DESC";

            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                            rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4),
                            rs.getString(5), rs.getString(6), rs.getString(7),
                            rs.getDouble(8), rs.getString(9)});
                }
            }
            lblInfo.setText(model.getRowCount() + " booking");
        } catch (SQLException ex) {
            lblInfo.setForeground(new Color(180, 40, 40));
            lblInfo.setText("Gagal memuat riwayat: " + ex.getMessage());
        }
    }
}