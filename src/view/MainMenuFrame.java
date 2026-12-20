package view;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainMenuFrame extends JFrame {

    static {
        try {
            Class.forName("com.formdev.flatlaf.FlatLightLaf").getMethod("setup").invoke(null);
        } catch (Exception e) {
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception ignored) {
            }
        }
    }

    private static final String KARTU_DASHBOARD = "dashboard";
    private static final String KARTU_BOOKING = "booking";
    private static final String KARTU_RIWAYAT = "riwayat";
    private static final Color WARNA_SIDEBAR = new Color(24, 46, 78);

    private final String namaAdmin;
    private final CardLayout tataLetak = new CardLayout();
    private final JPanel areaIsi = new JPanel(tataLetak);
    private final Map<String, JButton> menu = new LinkedHashMap<>();

    private DashboardPanel dashboard;
    private RiwayatPanel riwayat;

    public MainMenuFrame(String namaAdmin) {
        this.namaAdmin = namaAdmin;
        setTitle("Aplikasi Foto Studio - Admin: " + namaAdmin);
        setSize(1180, 760);
        setMinimumSize(new Dimension(1000, 680));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
    }

    private void initComponents() {
        dashboard = new DashboardPanel(namaAdmin, () -> tampilkan(KARTU_BOOKING));
        riwayat = new RiwayatPanel();
        BookingPanel booking = new BookingPanel(() -> {
            dashboard.muat();
            riwayat.muat();
        });

        areaIsi.setBackground(Util.WARNA_LATAR);
        areaIsi.add(dashboard, KARTU_DASHBOARD);
        areaIsi.add(booking, KARTU_BOOKING);
        areaIsi.add(riwayat, KARTU_RIWAYAT);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Util.WARNA_LATAR);
        root.add(buatHeader(), BorderLayout.NORTH);
        root.add(buatSidebar(), BorderLayout.WEST);
        root.add(areaIsi, BorderLayout.CENTER);
        setContentPane(root);

        SwingUtilities.invokeLater(() -> tampilkan(KARTU_DASHBOARD));
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Util.WARNA_UTAMA);
        header.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JLabel judul = new JLabel("Kasir & Booking Foto Studio");
        judul.setFont(new Font("SansSerif", Font.BOLD, 20));
        judul.setForeground(Color.WHITE);

        JLabel admin = new JLabel("Admin: " + namaAdmin);
        admin.setFont(new Font("SansSerif", Font.PLAIN, 13));
        admin.setForeground(new Color(200, 215, 240));

        header.add(judul, BorderLayout.WEST);
        header.add(admin, BorderLayout.EAST);
        return header;
    }

    private JPanel buatSidebar() {
        JButton btnDashboard = buatTombolMenu("Dashboard");
        JButton btnBooking = buatTombolMenu("Booking Baru");
        JButton btnRiwayat = buatTombolMenu("Riwayat Booking");
        JButton btnKeluar = buatTombolMenu("Keluar");

        menu.put(KARTU_DASHBOARD, btnDashboard);
        menu.put(KARTU_BOOKING, btnBooking);
        menu.put(KARTU_RIWAYAT, btnRiwayat);

        btnDashboard.addActionListener(e -> tampilkan(KARTU_DASHBOARD));
        btnBooking.addActionListener(e -> tampilkan(KARTU_BOOKING));
        btnRiwayat.addActionListener(e -> tampilkan(KARTU_RIWAYAT));
        btnKeluar.addActionListener(e -> keluar());

        JPanel daftarMenu = new JPanel(new GridLayout(0, 1, 0, 6));
        daftarMenu.setOpaque(false);
        daftarMenu.add(btnDashboard);
        daftarMenu.add(btnBooking);
        daftarMenu.add(btnRiwayat);

        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(WARNA_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(210, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(14, 10, 14, 10));
        sidebar.add(daftarMenu, BorderLayout.NORTH);
        sidebar.add(btnKeluar, BorderLayout.SOUTH);
        return sidebar;
    }

    private JButton buatTombolMenu(String teks) {
        JButton tombol = new JButton(teks);
        tombol.setHorizontalAlignment(SwingConstants.LEFT);
        tombol.setFont(new Font("SansSerif", Font.PLAIN, 14));
        tombol.setForeground(Color.WHITE);
        tombol.setBackground(WARNA_SIDEBAR);
        tombol.setOpaque(true);
        tombol.setFocusPainted(false);
        tombol.setBorderPainted(false);
        tombol.setMargin(new Insets(10, 16, 10, 16));
        tombol.setPreferredSize(new Dimension(0, 42));
        return tombol;
    }

    private void tampilkan(String kartu) {
        tataLetak.show(areaIsi, kartu);
        for (Map.Entry<String, JButton> entri : menu.entrySet()) {
            entri.getValue().setBackground(entri.getKey().equals(kartu) ? Util.WARNA_AKSEN : WARNA_SIDEBAR);
        }
        if (KARTU_DASHBOARD.equals(kartu)) {
            dashboard.muat();
        } else if (KARTU_RIWAYAT.equals(kartu)) {
            riwayat.muat();
        }
    }

    private void keluar() {
        int pilihan = JOptionPane.showConfirmDialog(this, "Keluar dari aplikasi?", "Keluar",
                JOptionPane.YES_NO_OPTION);
        if (pilihan == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }
}