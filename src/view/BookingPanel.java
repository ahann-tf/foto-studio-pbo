package view;

import config.KoneksiDB;
import model.*;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.text.NumberFormat;
import java.util.Locale;

public class BookingPanel extends JPanel {

    private record Spec(String nama, double harga, String durasiLbl, String e1Lbl, String e2Lbl, int e1Def, double e2Def) {}

    private static final Spec BASIC = new Spec(PaketBasic.NAMA_STANDAR, PaketBasic.HARGA_STANDAR, "Durasi (Jam):", "-", "-", 0, 0);
    private static final Spec PREMIUM = new Spec(PaketPremium.NAMA_STANDAR, PaketPremium.HARGA_STANDAR, "Durasi (Jam):",
            "Jumlah Cetak (lembar):", "Biaya Cetak / Lembar:", PaketPremium.JUMLAH_CETAK_STANDAR, PaketPremium.BIAYA_CETAK_STANDAR);
    private static final Spec WEDDING = new Spec(PaketWedding.NAMA_STANDAR, PaketWedding.HARGA_STANDAR, "Durasi (Hari):",
            "Jumlah Tim (orang):", "Biaya Lokasi (Rp):", PaketWedding.JUMLAH_TIM_STANDAR, PaketWedding.BIAYA_LOKASI_STANDAR);

    private final Runnable setelahSimpan;
    private final JTextField txtNama = new JTextField(), txtHp = new JTextField(), txtEmail = new JTextField();
    private final JTextField txtFgNama = new JTextField("Raka"), txtFgHp = new JTextField("081200001111"), txtFgSpec = new JTextField("Studio & Wedding");
    private final JComboBox<String> cmbPaket = new JComboBox<>(new String[]{"Basic", "Premium", "Wedding"});
    private final JTextField txtNamaPaket = new JTextField(), txtHarga = new JTextField(), txtDurasi = new JTextField("1");
    private final JTextField txtE1 = new JTextField("0"), txtE2 = new JTextField("0");
    private final JTextField txtTgl = new JTextField("2026-12-15"), txtJam = new JTextField("13:00");
    private final JComboBox<String> cmbBayar = new JComboBox<>(new String[]{"Tunai", "Transfer", "QRIS"});
    private final JTextField txtBayar = new JTextField("0");
    private final JLabel lblDurasi = label("Durasi (Jam):"), lblE1 = label("-"), lblE2 = label("-");
    private final JLabel lblEst = new JLabel("-"), lblBayar = label("Uang Diterima (Rp):");
    private final JTextArea txtStruk = new JTextArea(12, 30);
    private boolean manual, auto;

    public BookingPanel(Runnable setelahSimpan) {
        this.setelahSimpan = setelahSimpan;
        init();
        updatePaket();
    }

    private void init() {
        Color abu = new Color(238, 241, 246);
        for (JTextField f : new JTextField[]{txtNamaPaket, txtHarga}) { f.setEditable(false); f.setBackground(abu); }
        lblEst.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblEst.setForeground(Util.WARNA_AKSEN);

        JButton btnProses = new JButton("Proses Booking & Simpan");
        btnProses.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnProses.setBackground(Util.WARNA_AKSEN);
        btnProses.setForeground(Color.WHITE);
        btnProses.setFocusPainted(false);
        JButton btnReset = new JButton("Reset Form");
        JPanel barisTombol = new JPanel(new GridLayout(1, 2, 8, 0));
        barisTombol.setOpaque(false);
        barisTombol.add(btnReset);
        barisTombol.add(btnProses);
        barisTombol.setPreferredSize(new Dimension(0, 40));

        txtStruk.setEditable(false);
        txtStruk.setFont(new Font("Monospaced", Font.PLAIN, 13));
        txtStruk.setMargin(new Insets(8, 10, 8, 10));
        JScrollPane scroll = new JScrollPane(txtStruk);
        scroll.setOpaque(false);
        scroll.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0),
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Util.WARNA_GARIS), "Struk",
                        TitledBorder.LEFT, TitledBorder.TOP, new Font("SansSerif", Font.BOLD, 13), Util.WARNA_UTAMA)));

        JButton btnCetak = new JButton("Cetak Struk"), btnSimpan = new JButton("Simpan Struk ke File (.txt)");
        JPanel bawah = new JPanel(new GridLayout(1, 2, 8, 0));
        bawah.setOpaque(false);
        bawah.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        bawah.add(btnCetak);
        bawah.add(btnSimpan);

        JPanel kiri = box(
                kartu("Data Pelanggan", label("Nama:"), txtNama, label("No. HP:"), txtHp, label("Email:"), txtEmail),
                kartu("Data Fotografer", label("Nama:"), txtFgNama, label("No. HP:"), txtFgHp, label("Spesialisasi:"), txtFgSpec),
                kartu("Paket Foto", label("Jenis Paket:"), cmbPaket, label("Nama Paket:"), txtNamaPaket, label("Harga Paket (Rp):"), txtHarga,
                        lblDurasi, txtDurasi, lblE1, txtE1, lblE2, txtE2, label("Estimasi Total:"), lblEst));
        JPanel kananAtas = box(
                kartu("Jadwal Sesi", label("Tanggal (YYYY-MM-DD):"), txtTgl, label("Jam:"), txtJam),
                kartu("Pembayaran", label("Metode:"), cmbBayar, lblBayar, txtBayar), barisTombol);

        JPanel kanan = new JPanel(new BorderLayout());
        kanan.setOpaque(false);
        kanan.add(kananAtas, BorderLayout.NORTH);
        kanan.add(scroll, BorderLayout.CENTER);
        kanan.add(bawah, BorderLayout.SOUTH);

        JPanel isi = new JPanel(new GridLayout(1, 2, 14, 0));
        isi.setOpaque(false);
        isi.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        isi.add(wrapNorth(kiri));
        isi.add(kanan);

        setLayout(new BorderLayout());
        setBackground(Util.WARNA_LATAR);
        add(isi, BorderLayout.CENTER);

        cmbPaket.addActionListener(e -> updatePaket());
        for (JTextField f : new JTextField[]{txtDurasi, txtE1, txtE2}) listen(f, this::hitung);
        cmbBayar.addActionListener(e -> updateBayar());
        listen(txtBayar, () -> { if (!auto) manual = true; });
        btnProses.addActionListener(e -> proses());
        btnReset.addActionListener(e -> reset());
        btnCetak.addActionListener(e -> runStruk(() -> { try { txtStruk.print(); } catch (Exception ex) { err("Gagal cetak: " + ex.getMessage()); } }));
        btnSimpan.addActionListener(e -> runStruk(this::simpanTxt));
    }

    private Spec spec() {
        return switch ((String) cmbPaket.getSelectedItem()) {
            case "Premium" -> PREMIUM;
            case "Wedding" -> WEDDING;
            default -> BASIC;
        };
    }

    private void updatePaket() {
        Spec s = spec();
        boolean extra = s != BASIC;
        txtNamaPaket.setText(s.nama());
        txtHarga.setText(num(s.harga()));
        lblDurasi.setText(s.durasiLbl());
        lblE1.setText(s.e1Lbl());
        lblE2.setText(s.e2Lbl());
        txtE1.setText(String.valueOf(s.e1Def()));
        txtE2.setText(num(s.e2Def()));
        txtE1.setEnabled(extra);
        txtE2.setEnabled(extra);
        txtDurasi.setText("1");
        hitung();
    }

    private Paket paket() {
        String nama = txtNamaPaket.getText().trim();
        double h = Double.parseDouble(txtHarga.getText().trim()), e2 = Double.parseDouble(txtE2.getText().trim());
        int d = Integer.parseInt(txtDurasi.getText().trim()), e1 = Integer.parseInt(txtE1.getText().trim());
        return switch ((String) cmbPaket.getSelectedItem()) {
            case "Premium" -> new PaketPremium(nama, h, d, e1, e2);
            case "Wedding" -> new PaketWedding(nama, h, d, e1, e2);
            default -> new PaketBasic(nama, h, d);
        };
    }

    private void hitung() {
        try {
            Paket p = paket();
            if (p.getDurasi() < 1) { lblEst.setText("-"); return; }
            double total = p.hitungHarga();
            lblEst.setText("Rp " + Util.rupiah(total));
            if ("Tunai".equals(cmbBayar.getSelectedItem()) && !manual) setAuto(txtBayar, num(Math.ceil(total)));
        } catch (NumberFormatException ex) { lblEst.setText("-"); }
    }

    private void updateBayar() {
        String m = (String) cmbBayar.getSelectedItem();
        if ("Tunai".equals(m)) { lblBayar.setText("Uang Diterima (Rp):"); manual = false; hitung(); return; }
        lblBayar.setText("Transfer".equals(m) ? "Nama Bank:" : "Kode QRIS:");
        setAuto(txtBayar, "Transfer".equals(m) ? "BCA" : "QRIS-STUDIO-01");
    }

    private void setAuto(JTextField f, String val) { auto = true; f.setText(val); auto = false; }

    private void proses() {
        try {
            if (txtNama.getText().trim().isEmpty()) { info("Nama pelanggan wajib diisi!"); return; }
            Paket p = paket();
            if (p.getDurasi() < 1) { info("Durasi minimal 1 " + p.getSatuanDurasi() + "."); return; }

            Pelanggan plg = new Pelanggan(0, txtNama.getText().trim(), txtHp.getText().trim(), txtEmail.getText().trim());
            Fotografer fg = new Fotografer(0, txtFgNama.getText().trim(), txtFgHp.getText().trim(), txtFgSpec.getText().trim());
            String m = (String) cmbBayar.getSelectedItem(), d = txtBayar.getText().trim();
            Pembayaran bayar = "Tunai".equals(m) ? new PembayaranTunai(Double.parseDouble(d))
                    : "Transfer".equals(m) ? new PembayaranTransfer(d.isEmpty() ? "BCA" : d, "1234567890")
                    : new PembayaranQris(d.isEmpty() ? "QRIS-STUDIO-01" : d);

            Booking b = new Booking(1, plg, fg, p, txtTgl.getText().trim(), txtJam.getText().trim());
            if (!b.prosesBayar(bayar)) { JOptionPane.showMessageDialog(this, "Pembayaran belum mencukupi atau data pembayaran tidak valid!", "Pembayaran Gagal", JOptionPane.WARNING_MESSAGE); return; }

            b.setIdBooking(simpan(plg, fg, p, b, m));
            String extra = bayar instanceof PembayaranTunai t
                    ? "\nKembalian  : Rp " + NumberFormat.getInstance(Locale.forLanguageTag("id-ID")).format(t.getKembalian(b.getTotalHarga())) : "";
            txtStruk.setText(b.cetakStruk() + extra);
            info("Booking berhasil diproses dan disimpan ke database!");
            setelahSimpan.run();
        } catch (NumberFormatException ex) { err("Pastikan kolom angka diisi angka yang valid!"); }
        catch (SQLException ex) { err("Gagal menyimpan ke database: " + ex.getMessage()); }
    }

    private int simpan(Pelanggan plg, Fotografer fg, Paket p, Booking b, String metode) throws SQLException {
        try (Connection c = KoneksiDB.getConnection()) {
            c.setAutoCommit(false);
            try {
                int idPlg = insert(c, "INSERT INTO pelanggan (nama, no_hp, email) VALUES (?, ?, ?)", plg.getNama(), plg.getNoHp(), plg.getEmail());
                int idFg = insert(c, "INSERT INTO fotografer (nama, no_hp, spesialisasi) VALUES (?, ?, ?)", fg.getNama(), fg.getNoHp(), fg.getSpesialisasi());
                String jenis = p instanceof PaketBasic ? "Basic" : p instanceof PaketPremium ? "Premium" : "Wedding";
                Integer ctk = p instanceof PaketPremium prem ? prem.getJumlahCetak() : null;
                Integer tim = p instanceof PaketWedding wed ? wed.getJumlahTim() : null;
                Double lok = p instanceof PaketWedding wed ? wed.getBiayaLokasi() : null;
                int idPkt = insert(c, "INSERT INTO paket (nama_paket, jenis_paket, harga_dasar, durasi_jam, jumlah_cetak, jumlah_tim, biaya_lokasi) VALUES (?, ?, ?, ?, ?, ?, ?)",
                        p.getNamaPaket(), jenis, p.getHargaDasar(), p.getDurasi(), ctk, tim, lok);
                int idB = insert(c, "INSERT INTO booking (id_pelanggan, id_fotografer, id_paket, tanggal, jam, total_harga, metode_bayar, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                        idPlg, idFg, idPkt, b.getTanggal(), b.getJam(), b.getTotalHarga(), metode, b.getStatus());
                c.commit();
                return idB;
            } catch (SQLException ex) { c.rollback(); throw ex; }
            finally { c.setAutoCommit(true); }
        }
    }

    private int insert(Connection c, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) { rs.next(); return rs.getInt(1); }
        }
    }

    private void runStruk(Runnable aksi) {
        if (txtStruk.getText().isBlank()) { info("Belum ada struk. Proses booking dulu."); return; }
        aksi.run();
    }

    private void simpanTxt() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("struk-booking.txt"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try (FileWriter w = new FileWriter(fc.getSelectedFile(), StandardCharsets.UTF_8)) {
            w.write(txtStruk.getText().replace("\n", System.lineSeparator()));
            info("Struk tersimpan di:\n" + fc.getSelectedFile().getAbsolutePath());
        } catch (Exception ex) { err("Gagal menyimpan struk: " + ex.getMessage()); }
    }

    private void reset() { txtNama.setText(""); txtHp.setText(""); txtEmail.setText(""); manual = false; updateBayar(); txtStruk.setText(""); }
    private JLabel label(String t) { JLabel l = new JLabel(t); l.setPreferredSize(new Dimension(150, 26)); return l; }
    private String num(double v) { return String.valueOf((long) v); }
    private void info(String m) { JOptionPane.showMessageDialog(this, m); }
    private void err(String m) { JOptionPane.showMessageDialog(this, m, "Error", JOptionPane.ERROR_MESSAGE); }
    private JPanel wrapNorth(JComponent c) { JPanel p = new JPanel(new BorderLayout()); p.setOpaque(false); p.add(c, BorderLayout.NORTH); return p; }

    private JPanel box(JComponent... comps) {
        JPanel p = new JPanel(); p.setOpaque(false); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        for (int i = 0; i < comps.length; i++) { if (i > 0) p.add(Box.createVerticalStrut(10)); comps[i].setAlignmentX(Component.LEFT_ALIGNMENT); p.add(comps[i]); }
        return p;
    }

    private JPanel kartu(String judul, Component... pair) {
        JPanel k = new JPanel(new GridBagLayout()); k.setBackground(Color.WHITE);
        k.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Util.WARNA_GARIS), judul,
                TitledBorder.LEFT, TitledBorder.TOP, new Font("SansSerif", Font.BOLD, 13), Util.WARNA_UTAMA), BorderFactory.createEmptyBorder(2, 8, 8, 8)));
        GridBagConstraints g = new GridBagConstraints(); g.insets = new Insets(4, 4, 4, 4); g.anchor = GridBagConstraints.WEST;
        for (int i = 0; i + 1 < pair.length; i += 2) {
            g.gridy = i / 2; g.gridx = 0; g.weightx = 0; g.fill = GridBagConstraints.NONE; k.add(pair[i], g);
            g.gridx = 1; g.weightx = 1; g.fill = GridBagConstraints.HORIZONTAL; k.add(pair[i + 1], g);
        }
        return k;
    }

    private void listen(JTextField f, Runnable r) {
        f.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { r.run(); }
            public void removeUpdate(DocumentEvent e) { r.run(); }
            public void changedUpdate(DocumentEvent e) { r.run(); }
        });
    }
}