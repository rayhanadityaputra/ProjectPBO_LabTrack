package id.ac.untidar.labtrack.ui;

import id.ac.untidar.labtrack.model.*;
import id.ac.untidar.labtrack.notification.*;
import id.ac.untidar.labtrack.repository.*;
import id.ac.untidar.labtrack.repository.memory.*;
import id.ac.untidar.labtrack.service.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LabTrackGUI extends JFrame {
    // Palet Warna Modern
    private static final Color BG_APP = new Color(241, 245, 249);
    private static final Color BG_CARD = Color.WHITE;
    private static final Color PRIMARY_DARK = new Color(30, 41, 59);
    private static final Color PRIMARY_BLUE = new Color(37, 99, 235);
    private static final Color SUCCESS_GREEN = new Color(5, 150, 105);
    private static final Color WARNING_AMBER = new Color(217, 119, 6);
    private static final Color DANGER_RED = new Color(220, 38, 38);
    private static final Color TEXT_MAIN = new Color(15, 23, 42);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color BORDER_LIGHT = new Color(226, 232, 240);
    private static final Color ROW_ALT = new Color(248, 250, 252);

    // Dependency Services & Repositories
    private final BarangRepository barangRepo;
    private final TransaksiRepository transaksiRepo;
    private final PeminjamanService peminjamanService;
    private final PengembalianService pengembalianService;
    private final InventarisService inventarisService;

    // Daftar Pengguna Terdaftar (Database Memori Akun)
    private final List<Pengguna> daftarPengguna = new ArrayList<>();
    private Pengguna penggunaAktif;
    private double akumulasiDenda = 0.0;

    // Navigasi Layar (Login vs Dashboard)
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel mainContainer = new JPanel(cardLayout);

    // Komponen Global
    private final JTextArea areaNotifikasi = new JTextArea(4, 50);
    private JLabel lblValJenisAlat;
    private JLabel lblValTotalStok;
    private JLabel lblValPending;
    private JLabel lblValDenda;

    public LabTrackGUI() {
        barangRepo = new MemoryBarangRepository();
        transaksiRepo = new MemoryTransaksiRepository();

        areaNotifikasi.setEditable(false);
        areaNotifikasi.setFont(new Font("Consolas", Font.PLAIN, 12));
        areaNotifikasi.setBackground(new Color(15, 23, 42));
        areaNotifikasi.setForeground(new Color(52, 211, 153));
        areaNotifikasi.setBorder(new EmptyBorder(8, 10, 8, 10));

        Notifikasi notifGui = (penerima, pesan) -> {
            String log = "► [" + penerima + "] " + pesan;
            System.out.println(log);
            areaNotifikasi.append(log + "\n");
            areaNotifikasi.setCaretPosition(areaNotifikasi.getDocument().getLength());
        };

        HitungDenda dendaTelat = new DendaTerlambat(5000.0);
        HitungDenda dendaRusak = new DendaKerusakan(1.0);

        peminjamanService = new PeminjamanService(transaksiRepo, barangRepo, notifGui);
        pengembalianService = new PengembalianService(transaksiRepo, barangRepo, notifGui, dendaTelat, dendaRusak);
        inventarisService = new InventarisService(barangRepo);

        initSeedData();

        setTitle("LAB-TRACK UNTIDAR — Sistem Peminjaman Alat Laboratorium");
        setSize(1020, 700);
        setMinimumSize(new Dimension(920, 620));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        mainContainer.add(buatPanelLogin(), "LOGIN");
        add(mainContainer);

        cardLayout.show(mainContainer, "LOGIN");
    }

    private void initSeedData() {
        BarangLab router = new BarangElektronik("ELK-001", "Router MikroTik RB750", 5, "Rak A-1", 750000.0, true, "TERKALIBRASI");
        BarangLab oscilloscope = new BarangElektronik("ELK-002", "Oscilloscope Digital 100MHz", 3, "Rak A-2", 4500000.0, true, "TERKALIBRASI");
        BarangLab multimeter = new BarangElektronik("ELK-003", "Multimeter Digital Fluke", 6, "Rak A-3", 1200000.0, true, "TERKALIBRASI");
        BarangLab arduino = new BarangElektronik("ELK-004", "Arduino Uno R3 Starter Kit", 10, "Rak A-4", 350000.0, false, "BAIK");

        BarangLab kabel = new BarangKonsumabel("KNS-001", "Kabel UTP Cat6 (Meter)", 20, "Rak B-1", 35000.0, "2028-12-31");
        BarangLab konektor = new BarangKonsumabel("KNS-002", "Konektor RJ45 Pack (50 pcs)", 15, "Rak B-2", 45000.0, "2029-06-30");
        BarangLab timah = new BarangKonsumabel("KNS-003", "Timah Solder Roll 0.8mm", 8, "Rak B-3", 65000.0, "2027-10-15");

        inventarisService.tambahBarang(router);
        inventarisService.tambahBarang(oscilloscope);
        inventarisService.tambahBarang(multimeter);
        inventarisService.tambahBarang(arduino);
        inventarisService.tambahBarang(kabel);
        inventarisService.tambahBarang(konektor);
        inventarisService.tambahBarang(timah);

        Mahasiswa mhs1 = new Mahasiswa("USR-MHS1", "Rayhan Aditya Putra", "mhs@untidar.ac.id", "123", "2505060005", "Teknologi Informasi");
        Mahasiswa mhs2 = new Mahasiswa("USR-MHS2", "Nabila Putri Maharani", "nabila@untidar.ac.id", "123", "2505060012", "Teknologi Informasi");
        Dosen dsn1 = new Dosen("USR-DSN1", "Dr. Budi Santoso, M.Kom.", "dosen@untidar.ac.id", "123", "0612088501", "Teknik Elektro");
        AdminLab adm1 = new AdminLab("USR-ADM1", "Siti Aminah, S.T.", "admin@untidar.ac.id", "admin123", "199004122019032001", "Kepala Laboratorium");

        daftarPengguna.add(mhs1);
        daftarPengguna.add(mhs2);
        daftarPengguna.add(dsn1);
        daftarPengguna.add(adm1);

        TransaksiPeminjaman txDummy1 = new TransaksiPeminjaman("TRX-001", mhs2, LocalDate.now(), LocalDate.now().plusDays(7));
        txDummy1.tambahItem(oscilloscope, 1);
        peminjamanService.ajukanPeminjaman(txDummy1);

        TransaksiPeminjaman txDummy2 = new TransaksiPeminjaman("TRX-002", dsn1, LocalDate.now().minusDays(2), LocalDate.now().plusDays(12));
        txDummy2.tambahItem(multimeter, 2);
        peminjamanService.ajukanPeminjaman(txDummy2);
        peminjamanService.approvePeminjaman("TRX-002");

        TransaksiPeminjaman txDummy3 = new TransaksiPeminjaman("TRX-003", mhs1, LocalDate.now(), LocalDate.now().plusDays(5));
        txDummy3.tambahItem(arduino, 1);
        peminjamanService.ajukanPeminjaman(txDummy3);
    }

    // =========================================================================
    // 1. LAYAR LOGIN & REGISTRASI AKUN NYATA
    // =========================================================================
    private JPanel buatPanelLogin() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(BG_APP);

        JPanel card = new JPanel(new BorderLayout(0, 18));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT, 1),
                new EmptyBorder(0, 0, 24, 0)
        ));
        card.setBackground(BG_CARD);
        card.setPreferredSize(new Dimension(450, 480));

        JPanel banner = new JPanel(new GridLayout(2, 1, 0, 4));
        banner.setBackground(PRIMARY_DARK);
        banner.setBorder(new EmptyBorder(22, 25, 22, 25));

        JLabel lblJudul = new JLabel("LAB-TRACK UNTIDAR", SwingConstants.CENTER);
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblJudul.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Sistem Peminjaman & Inventaris Alat Laboratorium", SwingConstants.CENTER);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(new Color(148, 163, 184));

        banner.add(lblJudul);
        banner.add(lblSub);
        card.add(banner, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(4, 1, 6, 6));
        form.setBackground(BG_CARD);
        form.setBorder(new EmptyBorder(5, 35, 5, 35));

        JTextField txtEmail = buatInputModern("");
        JPasswordField txtPass = new JPasswordField();
        txtPass.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtPass.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                new EmptyBorder(6, 10, 6, 10)
        ));

        JLabel lblEmail = new JLabel("Email Kampus:");
        lblEmail.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblEmail.setForeground(TEXT_MAIN);

        JLabel lblPass = new JLabel("Password:");
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblPass.setForeground(TEXT_MAIN);

        form.add(lblEmail);
        form.add(txtEmail);
        form.add(lblPass);
        form.add(txtPass);
        card.add(form, BorderLayout.CENTER);

        JPanel panelTombol = new JPanel(new GridLayout(4, 1, 8, 8));
        panelTombol.setBackground(BG_CARD);
        panelTombol.setBorder(new EmptyBorder(0, 35, 0, 35));

        JButton btnLogin = buatTombolModern("Masuk (Login)", PRIMARY_BLUE);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JButton btnDaftar = buatTombolModern("Daftar Akun Baru (Registrasi)", SUCCESS_GREEN);
        btnDaftar.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JPanel quickPanel = new JPanel(new GridLayout(1, 3, 6, 0));
        quickPanel.setBackground(BG_CARD);
        JButton btnQuickMhs = buatTombolOutline("Akun Mhs");
        JButton btnQuickDsn = buatTombolOutline("Akun Dosen");
        JButton btnQuickAdm = buatTombolOutline("Akun Admin");
        quickPanel.add(btnQuickMhs);
        quickPanel.add(btnQuickDsn);
        quickPanel.add(btnQuickAdm);

        JLabel lblHint = new JLabel("Daftar akun baru di atas atau pilih akun uji coba cepat", SwingConstants.CENTER);
        lblHint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblHint.setForeground(TEXT_MUTED);

        panelTombol.add(btnLogin);
        panelTombol.add(btnDaftar);
        panelTombol.add(quickPanel);
        panelTombol.add(lblHint);
        card.add(panelTombol, BorderLayout.SOUTH);

        btnQuickMhs.addActionListener(e -> { txtEmail.setText("mhs@untidar.ac.id"); txtPass.setText("123"); });
        btnQuickDsn.addActionListener(e -> { txtEmail.setText("dosen@untidar.ac.id"); txtPass.setText("123"); });
        btnQuickAdm.addActionListener(e -> { txtEmail.setText("admin@untidar.ac.id"); txtPass.setText("admin123"); });

        btnDaftar.addActionListener(e -> bukaDialogRegistrasi(txtEmail, txtPass));

        Runnable prosesLogin = () -> {
            String email = txtEmail.getText().trim();
            String pass = new String(txtPass.getPassword());

            if (email.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Email dan password wajib diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Pengguna ditemukan = null;
            for (Pengguna p : daftarPengguna) {
                if (p.getEmail().equalsIgnoreCase(email) && p.loginValid(pass)) {
                    ditemukan = p;
                    break;
                }
            }

            if (ditemukan != null) {
                penggunaAktif = ditemukan;
                txtPass.setText("");
                bukaDashboardSesuaiRole();
            } else {
                JOptionPane.showMessageDialog(this, "Email atau password tidak cocok dengan akun terdaftar!", "Login Gagal", JOptionPane.ERROR_MESSAGE);
            }
        };

        btnLogin.addActionListener(e -> prosesLogin.run());
        txtPass.addActionListener(e -> prosesLogin.run());

        wrapper.add(card);
        return wrapper;
    }

    private void bukaDialogRegistrasi(JTextField txtEmailLogin, JPasswordField txtPassLogin) {
        JDialog dialog = new JDialog(this, "Registrasi Akun Pengguna Baru", true);
        dialog.setSize(420, 430);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(6, 2, 8, 10));
        form.setBackground(BG_CARD);
        form.setBorder(new EmptyBorder(20, 22, 15, 22));

        JComboBox<String> cbRole = new JComboBox<>(new String[]{"Mahasiswa", "Dosen", "Admin Lab"});
        JTextField txtNama = buatInputModern("");
        JTextField txtEmail = buatInputModern("");
        JPasswordField txtPass = new JPasswordField();
        txtPass.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                new EmptyBorder(5, 8, 5, 8)
        ));

        JLabel lblNomorInduk = new JLabel("NPM Mahasiswa:");
        JTextField txtNomorInduk = buatInputModern("");

        JLabel lblUnit = new JLabel("Program Studi:");
        JTextField txtUnit = buatInputModern("Teknologi Informasi");

        cbRole.addActionListener(e -> {
            String role = (String) cbRole.getSelectedItem();
            if ("Mahasiswa".equals(role)) {
                lblNomorInduk.setText("NPM Mahasiswa:");
                lblUnit.setText("Program Studi:");
            } else if ("Dosen".equals(role)) {
                lblNomorInduk.setText("NIDN Dosen:");
                lblUnit.setText("Fakultas / Jurusan:");
            } else {
                lblNomorInduk.setText("NIP Laboran:");
                lblUnit.setText("Jabatan Lab:");
            }
        });

        form.add(new JLabel("Peran (Role):"));
        form.add(cbRole);
        form.add(new JLabel("Nama Lengkap:"));
        form.add(txtNama);
        form.add(new JLabel("Email Kampus:"));
        form.add(txtEmail);
        form.add(new JLabel("Password:"));
        form.add(txtPass);
        form.add(lblNomorInduk);
        form.add(txtNomorInduk);
        form.add(lblUnit);
        form.add(txtUnit);

        JPanel panelBtn = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        panelBtn.setBackground(BG_APP);
        JButton btnBatal = buatTombolOutline("Batal");
        JButton btnSimpan = buatTombolModern("Simpan & Daftar", SUCCESS_GREEN);
        panelBtn.add(btnBatal);
        panelBtn.add(btnSimpan);

        btnBatal.addActionListener(e -> dialog.dispose());

        btnSimpan.addActionListener(e -> {
            String role = (String) cbRole.getSelectedItem();
            String nama = txtNama.getText().trim();
            String email = txtEmail.getText().trim();
            String pass = new String(txtPass.getPassword()).trim();
            String nomorInduk = txtNomorInduk.getText().trim();
            String unit = txtUnit.getText().trim();

            if (nama.isEmpty() || email.isEmpty() || pass.isEmpty() || nomorInduk.isEmpty() || unit.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Semua kolom wajib diisi!", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }

            boolean emailSudahAda = daftarPengguna.stream()
                    .anyMatch(p -> p.getEmail().equalsIgnoreCase(email));
            if (emailSudahAda) {
                JOptionPane.showMessageDialog(dialog, "Email sudah terdaftar! Gunakan email lain.", "Gagal", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String idBaru = "USR-" + (daftarPengguna.size() + 1);
            Pengguna penggunaBaru;
            if ("Mahasiswa".equals(role)) {
                penggunaBaru = new Mahasiswa(idBaru, nama, email, pass, nomorInduk, unit);
            } else if ("Dosen".equals(role)) {
                penggunaBaru = new Dosen(idBaru, nama, email, pass, nomorInduk, unit);
            } else {
                penggunaBaru = new AdminLab(idBaru, nama, email, pass, nomorInduk, unit);
            }

            daftarPengguna.add(penggunaBaru);
            areaNotifikasi.append("► [REGISTRASI] Akun baru terdaftar: " + nama + " (" + role + ")\n");

            txtEmailLogin.setText(email);
            txtPassLogin.setText(pass);

            JOptionPane.showMessageDialog(dialog,
                    "Registrasi berhasil untuk " + nama + "!\nSilakan klik 'Masuk (Login)' untuk masuk ke akun Anda.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            dialog.dispose();
        });

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(panelBtn, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void bukaDashboardSesuaiRole() {
        JPanel dashboard = new JPanel(new BorderLayout(0, 12));
        dashboard.setBackground(BG_APP);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBorder(new EmptyBorder(12, 20, 12, 20));
        topBar.setBackground(PRIMARY_DARK);

        boolean isAdmin = penggunaAktif instanceof AdminLab;
        JPanel leftNav = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        leftNav.setOpaque(false);

        JLabel lblBrand = new JLabel("LAB-TRACK");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblBrand.setForeground(Color.WHITE);

        JLabel lblBadgeRole = new JLabel(" " + penggunaAktif.getRole() + " ");
        lblBadgeRole.setOpaque(true);
        lblBadgeRole.setBackground(isAdmin ? PRIMARY_BLUE : SUCCESS_GREEN);
        lblBadgeRole.setForeground(Color.WHITE);
        lblBadgeRole.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblBadgeRole.setBorder(new EmptyBorder(3, 8, 3, 8));

        JLabel lblInfoUser = new JLabel("Login sebagai: " + penggunaAktif.getNama() + " (" + penggunaAktif.getEmail() + ")");
        lblInfoUser.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblInfoUser.setForeground(new Color(226, 232, 240));

        leftNav.add(lblBrand);
        leftNav.add(lblBadgeRole);
        leftNav.add(lblInfoUser);

        JButton btnLogout = buatTombolModern("Logout / Ganti Akun", DANGER_RED);
        btnLogout.addActionListener(e -> {
            penggunaAktif = null;
            cardLayout.show(mainContainer, "LOGIN");
        });

        topBar.add(leftNav, BorderLayout.WEST);
        topBar.add(btnLogout, BorderLayout.EAST);
        dashboard.add(topBar, BorderLayout.NORTH);

        JPanel centerWrapper = new JPanel(new BorderLayout(12, 12));
        centerWrapper.setBackground(BG_APP);
        centerWrapper.setBorder(new EmptyBorder(0, 16, 0, 16));

        centerWrapper.add(buatPanelKPI(), BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabbedPane.setBackground(BG_CARD);

        if (isAdmin) {
            tabbedPane.addTab("  1. Kelola Inventaris Barang  ", buatPanelKatalog(true));
            tabbedPane.addTab("  2. Verifikasi & Pengembalian Alat  ", buatPanelTransaksiAdmin());
            tabbedPane.addTab("  3. Laporan Bulanan  ", buatPanelLaporan());
        } else {
            tabbedPane.addTab("  1. Katalog Alat Laboratorium  ", buatPanelKatalog(false));
            tabbedPane.addTab("  2. Ajukan & Riwayat Peminjaman Saya  ", buatPanelTransaksiPeminjam());
        }
        centerWrapper.add(tabbedPane, BorderLayout.CENTER);
        dashboard.add(centerWrapper, BorderLayout.CENTER);

        JPanel panelLog = new JPanel(new BorderLayout());
        panelLog.setBackground(BG_APP);
        panelLog.setBorder(new EmptyBorder(0, 16, 12, 16));

        JScrollPane scrollLog = new JScrollPane(areaNotifikasi);
        scrollLog.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT),
                "Log Aktivitas & Notifikasi Sistem"
        ));
        panelLog.add(scrollLog, BorderLayout.CENTER);
        dashboard.add(panelLog, BorderLayout.SOUTH);

        updateStatistikKPI();
        mainContainer.add(dashboard, "DASHBOARD");
        cardLayout.show(mainContainer, "DASHBOARD");
    }

    private JPanel buatPanelKPI() {
        JPanel gridKPI = new JPanel(new GridLayout(1, 4, 12, 0));
        gridKPI.setOpaque(false);

        lblValJenisAlat = new JLabel("0");
        lblValTotalStok = new JLabel("0");
        lblValPending = new JLabel("0");
        lblValDenda = new JLabel("Rp 0");

        gridKPI.add(buatKartuKPI("Jenis Alat Terdaftar", lblValJenisAlat, PRIMARY_BLUE));
        gridKPI.add(buatKartuKPI("Total Unit Tersedia", lblValTotalStok, SUCCESS_GREEN));
        gridKPI.add(buatKartuKPI("Menunggu Persetujuan", lblValPending, WARNING_AMBER));
        gridKPI.add(buatKartuKPI("Akumulasi Denda", lblValDenda, DANGER_RED));

        return gridKPI;
    }

    private JPanel buatKartuKPI(String judul, JLabel lblNilai, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accentColor),
                new EmptyBorder(12, 15, 12, 15)
        ));

        JLabel lblTitle = new JLabel(judul);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblTitle.setForeground(TEXT_MUTED);

        lblNilai.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblNilai.setForeground(TEXT_MAIN);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblNilai, BorderLayout.CENTER);
        return card;
    }

    private void updateStatistikKPI() {
        if (lblValJenisAlat == null) return;
        List<BarangLab> listBarang = barangRepo.cariSemua();
        int totalUnit = listBarang.stream().mapToInt(BarangLab::getStok).sum();
        long pending = transaksiRepo.cariSemua().stream()
                .filter(t -> t.getStatus() == TransaksiPeminjaman.Status.DIAJUKAN)
                .count();

        lblValJenisAlat.setText(listBarang.size() + " Item");
        lblValTotalStok.setText(totalUnit + " Unit");
        lblValPending.setText(pending + " Transaksi");
        lblValDenda.setText("Rp " + String.format("%,.0f", akumulasiDenda));
    }

    // =========================================================================
    // 2. PANEL KATALOG BARANG
    // =========================================================================
    private JPanel buatPanelKatalog(boolean isAdmin) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG_CARD);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        String[] kolom = {"Kode", "Nama Barang", "Kategori", "Stok Tersedia", "Lokasi", "Harga Estimasi (Rp)"};
        DefaultTableModel modelBarang = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable tabelBarang = new JTable(modelBarang);
        percantiTabel(tabelBarang, -1);
        muatDataBarang(modelBarang);
        panel.add(new JScrollPane(tabelBarang), BorderLayout.CENTER);

        if (isAdmin) {
            JPanel formPanel = new JPanel(new GridLayout(2, 6, 8, 6));
            formPanel.setBackground(ROW_ALT);
            formPanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_LIGHT),
                    new EmptyBorder(10, 12, 10, 12)
            ));

            JTextField txtKode = buatInputModern("");
            JTextField txtNama = buatInputModern("");
            JComboBox<String> cbKategori = new JComboBox<>(new String[]{"ELEKTRONIK", "KONSUMABEL"});
            JTextField txtStok = buatInputModern("");
            JTextField txtLokasi = buatInputModern("");
            JTextField txtHarga = buatInputModern("");
            JButton btnTambah = buatTombolModern("Simpan Barang", SUCCESS_GREEN);

            formPanel.add(new JLabel("Kode:"));
            formPanel.add(new JLabel("Nama Barang:"));
            formPanel.add(new JLabel("Kategori:"));
            formPanel.add(new JLabel("Stok:"));
            formPanel.add(new JLabel("Lokasi:"));
            formPanel.add(new JLabel("Harga (Rp):"));

            formPanel.add(txtKode);
            formPanel.add(txtNama);
            formPanel.add(cbKategori);
            formPanel.add(txtStok);
            formPanel.add(txtLokasi);
            formPanel.add(txtHarga);

            JPanel southWrapper = new JPanel(new BorderLayout(10, 0));
            southWrapper.setBackground(BG_CARD);
            southWrapper.add(formPanel, BorderLayout.CENTER);
            southWrapper.add(btnTambah, BorderLayout.EAST);
            panel.add(southWrapper, BorderLayout.SOUTH);

            btnTambah.addActionListener(e -> {
                try {
                    BarangLab b = cbKategori.getSelectedItem().equals("ELEKTRONIK")
                            ? new BarangElektronik(txtKode.getText().trim(), txtNama.getText().trim(),
                            Integer.parseInt(txtStok.getText().trim()), txtLokasi.getText().trim(),
                            Double.parseDouble(txtHarga.getText().trim()), true, "TERKALIBRASI")
                            : new BarangKonsumabel(txtKode.getText().trim(), txtNama.getText().trim(),
                            Integer.parseInt(txtStok.getText().trim()), txtLokasi.getText().trim(),
                            Double.parseDouble(txtHarga.getText().trim()), "2028-12-31");

                    inventarisService.tambahBarang(b);
                    muatDataBarang(modelBarang);
                    updateStatistikKPI();
                    areaNotifikasi.append("► [INVENTARIS] Admin menambahkan barang: " + b.getNamaBarang() + "\n");

                    txtKode.setText(""); txtNama.setText(""); txtStok.setText("");
                    txtLokasi.setText(""); txtHarga.setText("");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Input tidak valid: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            });
        }

        return panel;
    }

    // =========================================================================
    // 3. PANEL TRANSAKSI KHUSUS PEMINJAM
    // =========================================================================
    private JPanel buatPanelTransaksiPeminjam() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG_CARD);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        String infoAturan = (penggunaAktif instanceof Mahasiswa mhs)
                ? "Aturan Mahasiswa: Maksimal " + mhs.batasItem() + " item per transaksi (Durasi 7 hari)"
                : "Aturan Dosen: Prioritas riset, durasi pinjam maksimal " + ((Dosen) penggunaAktif).batasHari() + " hari";

        JPanel formPinjam = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        formPinjam.setBackground(ROW_ALT);
        formPinjam.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT),
                "Form Pengajuan Peminjaman — " + infoAturan
        ));

        JTextField txtIdTx = buatInputModern("TRX-00" + (transaksiRepo.cariSemua().size() + 1));
        txtIdTx.setColumns(8);

        JComboBox<String> cbPilihBarang = new JComboBox<>();
        for (BarangLab b : barangRepo.cariSemua()) {
            cbPilihBarang.addItem(b.getKodeBarang() + " - " + b.getNamaBarang() + " (Stok: " + b.getStok() + ")");
        }

        JTextField txtQty = buatInputModern("1");
        txtQty.setColumns(4);
        JTextField txtDurasi = buatInputModern("7");
        txtDurasi.setColumns(4);
        JButton btnAjukan = buatTombolModern("Ajukan Peminjaman", PRIMARY_BLUE);

        formPinjam.add(new JLabel("ID Transaksi:"));
        formPinjam.add(txtIdTx);
        formPinjam.add(new JLabel("Pilih Alat:"));
        formPinjam.add(cbPilihBarang);
        formPinjam.add(new JLabel("Jumlah:"));
        formPinjam.add(txtQty);
        formPinjam.add(new JLabel("Durasi (Hari):"));
        formPinjam.add(txtDurasi);
        formPinjam.add(btnAjukan);
        panel.add(formPinjam, BorderLayout.NORTH);

        String[] kolom = {"ID Transaksi", "Barang Dipinjam", "Tgl Pinjam", "Batas Kembali", "Total Item", "Status"};
        DefaultTableModel modelTxPeminjam = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable tabelTx = new JTable(modelTxPeminjam);
        percantiTabel(tabelTx, 5);
        muatDataTransaksi(modelTxPeminjam, true);
        panel.add(new JScrollPane(tabelTx), BorderLayout.CENTER);

        JPanel panelBawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBawah.setBackground(BG_CARD);
        JButton btnBatal = buatTombolModern("Batalkan Pengajuan Terpilih", DANGER_RED);
        panelBawah.add(btnBatal);
        panel.add(panelBawah, BorderLayout.SOUTH);

        btnAjukan.addActionListener(e -> {
            try {
                String idTx = txtIdTx.getText().trim();
                String terpilih = (String) cbPilihBarang.getSelectedItem();
                if (terpilih == null) return;
                String kode = terpilih.split(" - ")[0].trim();

                int qty = Integer.parseInt(txtQty.getText().trim());
                int durasi = Integer.parseInt(txtDurasi.getText().trim());

                BarangLab barang = barangRepo.cariByKode(kode);
                TransaksiPeminjaman tx = new TransaksiPeminjaman(idTx, penggunaAktif, LocalDate.now(), LocalDate.now().plusDays(durasi));
                tx.tambahItem(barang, qty);

                if (peminjamanService.ajukanPeminjaman(tx)) {
                    muatDataTransaksi(modelTxPeminjam, true);
                    updateStatistikKPI();
                    txtIdTx.setText("TRX-00" + (transaksiRepo.cariSemua().size() + 1));
                    JOptionPane.showMessageDialog(this, "Pengajuan " + idTx + " berhasil dikirim! Menunggu persetujuan Admin Lab.");
                } else {
                    JOptionPane.showMessageDialog(this, "Pengajuan ditolak sistem! Periksa batas kuota/durasi atau stok tersedia.", "Gagal", JOptionPane.ERROR_MESSAGE);
                }
            } catch (HeadlessException | NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Input tidak valid: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnBatal.addActionListener(e -> {
            int row = tabelTx.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(this, "Pilih baris transaksi yang ingin dibatalkan!"); return; }
            String idTx = modelTxPeminjam.getValueAt(row, 0).toString();
            if (peminjamanService.batalkanPeminjaman(idTx)) {
                muatDataTransaksi(modelTxPeminjam, true);
                updateStatistikKPI();
                JOptionPane.showMessageDialog(this, "Pengajuan " + idTx + " berhasil dibatalkan.");
            } else {
                JOptionPane.showMessageDialog(this, "Hanya transaksi berstatus DIAJUKAN yang dapat dibatalkan.");
            }
        });

        return panel;
    }

    // =========================================================================
    // 4. PANEL TRANSAKSI KHUSUS ADMIN LAB
    // =========================================================================
    private JPanel buatPanelTransaksiAdmin() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG_CARD);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        String[] kolom = {"ID Transaksi", "Nama Peminjam", "Role", "Tgl Pinjam", "Batas Kembali", "Total Item", "Status"};
        DefaultTableModel modelTxAdmin = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable tabelTx = new JTable(modelTxAdmin);
        percantiTabel(tabelTx, 6);
        muatDataTransaksi(modelTxAdmin, false);
        panel.add(new JScrollPane(tabelTx), BorderLayout.CENTER);

        JPanel panelKontrol = new JPanel(new GridLayout(2, 1, 6, 6));
        panelKontrol.setBackground(ROW_ALT);
        panelKontrol.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT),
                new EmptyBorder(10, 12, 10, 12)
        ));

        JPanel barisApproval = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        barisApproval.setOpaque(false);
        JButton btnApprove = buatTombolModern("Setujui Peminjaman (Approve)", SUCCESS_GREEN);
        JButton btnReject = buatTombolModern("Tolak Peminjaman (Reject)", DANGER_RED);
        JLabel lblStep1 = new JLabel("Verifikasi Pengajuan Baru: ");
        lblStep1.setFont(new Font("Segoe UI", Font.BOLD, 12));
        barisApproval.add(lblStep1);
        barisApproval.add(btnApprove);
        barisApproval.add(btnReject);

        JPanel barisKembali = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        barisKembali.setOpaque(false);
        JTextField txtTelat = buatInputModern("0");
        txtTelat.setColumns(3);
        JComboBox<PengembalianLab.Kondisi> cbKondisi = new JComboBox<>(PengembalianLab.Kondisi.values());
        JButton btnKembali = buatTombolModern("Proses Pengembalian & Hitung Denda", PRIMARY_BLUE);
        JLabel lblStep2 = new JLabel("Pengembalian Alat -> Keterlambatan (hari):");
        lblStep2.setFont(new Font("Segoe UI", Font.BOLD, 12));

        barisKembali.add(lblStep2);
        barisKembali.add(txtTelat);
        barisKembali.add(new JLabel("Kondisi Alat:"));
        barisKembali.add(cbKondisi);
        barisKembali.add(btnKembali);

        panelKontrol.add(barisApproval);
        panelKontrol.add(barisKembali);
        panel.add(panelKontrol, BorderLayout.SOUTH);

        btnApprove.addActionListener(e -> {
            int row = tabelTx.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(this, "Pilih transaksi terlebih dahulu!"); return; }
            String idTx = modelTxAdmin.getValueAt(row, 0).toString();
            if (peminjamanService.approvePeminjaman(idTx)) {
                muatDataTransaksi(modelTxAdmin, false);
                updateStatistikKPI();
                JOptionPane.showMessageDialog(this, "Transaksi " + idTx + " DISETUJUI. Stok barang otomatis berkurang.");
            } else {
                JOptionPane.showMessageDialog(this, "Hanya transaksi berstatus DIAJUKAN yang bisa di-approve.");
            }
        });

        btnReject.addActionListener(e -> {
            int row = tabelTx.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(this, "Pilih transaksi terlebih dahulu!"); return; }
            String idTx = modelTxAdmin.getValueAt(row, 0).toString();
            if (peminjamanService.rejectPeminjaman(idTx)) {
                muatDataTransaksi(modelTxAdmin, false);
                updateStatistikKPI();
                JOptionPane.showMessageDialog(this, "Transaksi " + idTx + " DITOLAK.");
            } else {
                JOptionPane.showMessageDialog(this, "Hanya transaksi berstatus DIAJUKAN yang bisa ditolak.");
            }
        });

        btnKembali.addActionListener(e -> {
            int row = tabelTx.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(this, "Pilih transaksi yang dikembalikan!"); return; }
            String idTx = modelTxAdmin.getValueAt(row, 0).toString();
            TransaksiPeminjaman tx = transaksiRepo.cariById(idTx);

            if (tx == null || tx.getStatus() != TransaksiPeminjaman.Status.DISETUJUI) {
                JOptionPane.showMessageDialog(this, "Hanya transaksi berstatus DISETUJUI yang dapat diproses pengembaliannya!");
                return;
            }

            try {
                int telat = Integer.parseInt(txtTelat.getText().trim());
                PengembalianLab.Kondisi kondisi = (PengembalianLab.Kondisi) cbKondisi.getSelectedItem();
                LocalDate tglAktual = tx.getBatasKembali().plusDays(telat);

                double denda = pengembalianService.prosesPengembalian(idTx, tglAktual, kondisi);
                akumulasiDenda += denda;
                muatDataTransaksi(modelTxAdmin, false);
                updateStatistikKPI();
                JOptionPane.showMessageDialog(this, "Pengembalian selesai!\nTotal Denda: Rp " + String.format("%,.2f", denda));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Input keterlambatan tidak valid!");
            }
        });

        return panel;
    }

    // =========================================================================
    // 5. PANEL LAPORAN BULANAN
    // =========================================================================
    private JPanel buatPanelLaporan() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG_CARD);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JTextArea areaLaporan = new JTextArea();
        areaLaporan.setFont(new Font("Consolas", Font.PLAIN, 14));
        areaLaporan.setBackground(ROW_ALT);
        areaLaporan.setForeground(TEXT_MAIN);
        areaLaporan.setBorder(new EmptyBorder(15, 15, 15, 15));
        areaLaporan.setEditable(false);
        panel.add(new JScrollPane(areaLaporan), BorderLayout.CENTER);

        JButton btnCetak = buatTombolModern("Generate Rekap Laporan Bulanan", PRIMARY_BLUE);
        btnCetak.addActionListener(e -> {
            LaporanPeminjaman lap = new LaporanPeminjaman("LAP-" + System.currentTimeMillis(), "November 2026");
            areaLaporan.setText(lap.generateRekap(transaksiRepo.cariSemua().size(), akumulasiDenda));
        });

        panel.add(btnCetak, BorderLayout.SOUTH);
        return panel;
    }

    // =========================================================================
    // HELPER STYLING & REFRESH TABEL
    // =========================================================================
    private void percantiTabel(JTable table, int kolomStatusIndex) {
        table.setRowHeight(32);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setShowVerticalLines(false);
        table.setGridColor(BORDER_LIGHT);
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(TEXT_MAIN);

        JTableHeader header = table.getTableHeader();
        header.setBackground(PRIMARY_DARK);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setPreferredSize(new Dimension(header.getWidth(), 36));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSel, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, val, isSel, hasFocus, row, col);
                setBorder(new EmptyBorder(0, 10, 0, 10));

                if (!isSel) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : ROW_ALT);
                }

                if (col == kolomStatusIndex && val != null) {
                    String status = val.toString();
                    setFont(new Font("Segoe UI", Font.BOLD, 12));
                    switch (status) {
                        case "DIAJUKAN" -> c.setForeground(WARNING_AMBER);
                        case "DISETUJUI" -> c.setForeground(SUCCESS_GREEN);
                        case "DITOLAK", "DIBATALKAN" -> c.setForeground(DANGER_RED);
                        case "SELESAI" -> c.setForeground(PRIMARY_BLUE);
                        default -> c.setForeground(TEXT_MAIN);
                    }
                } else {
                    c.setForeground(TEXT_MAIN);
                }
                return c;
            }
        });
    }

    private JButton buatTombolModern(String teks, Color bg) {
        JButton btn = new JButton(teks);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));

        Color hoverBg = bg.darker();
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { btn.setBackground(hoverBg); }
            @Override
            public void mouseExited(MouseEvent e) { btn.setBackground(bg); }
        });
        return btn;
    }

    private JButton buatTombolOutline(String teks) {
        JButton btn = new JButton(teks);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        btn.setBackground(ROW_ALT);
        btn.setForeground(TEXT_MAIN);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                new EmptyBorder(6, 8, 6, 8)
        ));
        return btn;
    }

    private JTextField buatInputModern(String defaultText) {
        JTextField tf = new JTextField(defaultText);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                new EmptyBorder(5, 8, 5, 8)
        ));
        return tf;
    }

    private void muatDataBarang(DefaultTableModel model) {
        model.setRowCount(0);
        for (BarangLab b : barangRepo.cariSemua()) {
            model.addRow(new Object[]{
                    b.getKodeBarang(), b.getNamaBarang(), b.getKategori(),
                    b.getStok(), b.getLokasi(), String.format("%,.0f", b.getHargaEstimasi())
            });
        }
    }

    private void muatDataTransaksi(DefaultTableModel model, boolean filterUserAktif) {
        model.setRowCount(0);
        for (TransaksiPeminjaman tx : transaksiRepo.cariSemua()) {
            if (filterUserAktif) {
                if (!tx.getPeminjam().getIdUser().equals(penggunaAktif.getIdUser())) continue;
                String ringkasanBarang = tx.getItems().isEmpty() ? "-" : tx.getItems().get(0).getBarang().getNamaBarang();
                model.addRow(new Object[]{
                        tx.getIdTransaksi(), ringkasanBarang,
                        tx.getTanggalPinjam(), tx.getBatasKembali(),
                        tx.totalItem(), tx.getStatus()
                });
            } else {
                model.addRow(new Object[]{
                        tx.getIdTransaksi(), tx.getPeminjam().getNama(), tx.getPeminjam().getRole(),
                        tx.getTanggalPinjam(), tx.getBatasKembali(),
                        tx.totalItem(), tx.getStatus()
                });
            }
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (ClassNotFoundException | IllegalAccessException | InstantiationException | UnsupportedLookAndFeelException ignored) {}

        SwingUtilities.invokeLater(() -> new LabTrackGUI().setVisible(true));
    }
}