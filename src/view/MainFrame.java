package view;

import controller.SimbarController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.PaketFactory;
import model.PaketMakanan;
import model.SekolahPenerima;
import model.TransaksiDistribusi;

// Dibantu AI: Penyusunan antarmuka Swing, penanganan error aman, dan operasi latar belakang SwingWorker pada MainFrame.
public class MainFrame extends JFrame {

    private final SimbarController controller = new SimbarController();

    // Komponen Tab 1: Transaksi Distribusi
    private JComboBox<SekolahPenerima> cbSekolah;
    private JComboBox<PaketMakanan> cbPaket;
    private JTextField txtIdTrx, txtJumlah;
    private JButton btnKirim, btnEkspor;
    private DefaultTableModel modelTrx;
    private JLabel lblTotalTrx, lblTotalPorsi, lblTotalAnggaran;

    // Komponen Tab 2: Master Sekolah (CRUD)
    private JTextField txtNpsn, txtNamaSekolah, txtAlamatSekolah, txtKuotaSekolah;
    private DefaultTableModel modelSekolah;
    private JTable tblSekolah;

    // Komponen Tab 3: Master Paket Makanan (CRUD)
    private JTextField txtKodePaket, txtNamaPaket, txtMenuUtama, txtStokAwal, txtHargaDasar, txtAtributKhusus, txtTambahStok;
    private JComboBox<String> cbTipePaket;
    private JCheckBox chkBonusSusu;
    private JLabel lblAtributDinamis;
    private DefaultTableModel modelPaket;
    private JTable tblPaket;
    private List<PaketMakanan> cacheDaftarPaket;

    public MainFrame() {
        setTitle("SIMBAR v2.0 - Sistem Informasi Distribusi & Stok Makan Bergizi Gratis");
        setSize(1020, 660);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initHeader();
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));

        tabbedPane.addTab("  1. Distribusi & Laporan  ", buatPanelDistribusi());
        tabbedPane.addTab("  2. Data Sekolah Penerima (CRUD)  ", buatPanelSekolah());
        tabbedPane.addTab("  3. Paket Makanan & Stok Dapur (CRUD)  ", buatPanelPaket());

        add(tabbedPane, BorderLayout.CENTER);
        muatSemuaData();
    }

    private void initHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(22, 101, 52));
        header.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel title = new JLabel("SIMBAR — Sistem Informasi Distribusi Makan Bergizi Gratis");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));

        JLabel subtitle = new JLabel("Manajemen Alokasi Sekolah, Stok Dapur Polimorfik & Pelaporan Terpadu");
        subtitle.setForeground(new Color(220, 252, 231));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setOpaque(false);
        textPanel.add(title);
        textPanel.add(subtitle);

        header.add(textPanel, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);
    }

    // ==================== TAB 1: DISTRIBUSI ====================
    private JPanel buatPanelDistribusi() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 15, 15, 15));

        JPanel panelStat = new JPanel(new GridLayout(1, 3, 15, 0));
        lblTotalTrx = buatKartuStat("Total Pengiriman", "0 Transaksi", new Color(240, 253, 244));
        lblTotalPorsi = buatKartuStat("Total Porsi Tersalur", "0 Porsi", new Color(239, 246, 255));
        lblTotalAnggaran = buatKartuStat("Total Anggaran Produksi", "Rp 0", new Color(254, 252, 232));
        panelStat.add(lblTotalTrx);
        panelStat.add(lblTotalPorsi);
        panelStat.add(lblTotalAnggaran);

        JPanel panelForm = new JPanel(new GridLayout(5, 2, 10, 8));
        panelForm.setBorder(BorderFactory.createTitledBorder("Form Input Transaksi Distribusi"));

        txtIdTrx = new JTextField(generateIdTrx());
        cbSekolah = new JComboBox<>();
        cbPaket = new JComboBox<>();
        txtJumlah = new JTextField();

        btnKirim = new JButton("Proses & Kirim Paket");
        btnKirim.setBackground(new Color(22, 163, 74));
        btnKirim.setForeground(Color.WHITE);
        btnKirim.setFont(new Font("Segoe UI", Font.BOLD, 12));

        btnEkspor = new JButton("Ekspor Riwayat ke CSV");

        panelForm.add(new JLabel("ID Transaksi:"));
        panelForm.add(txtIdTrx);
        panelForm.add(new JLabel("Sekolah Penerima:"));
        panelForm.add(cbSekolah);
        panelForm.add(new JLabel("Paket Makanan:"));
        panelForm.add(cbPaket);
        panelForm.add(new JLabel("Jumlah Porsi Kirim:"));
        panelForm.add(txtJumlah);
        panelForm.add(btnEkspor);
        panelForm.add(btnKirim);

        JPanel topWrapper = new JPanel(new BorderLayout(10, 10));
        topWrapper.add(panelStat, BorderLayout.NORTH);
        topWrapper.add(panelForm, BorderLayout.CENTER);

        String[] kolom = {
            "ID Transaksi", "Tanggal", "Sekolah Penerima", "Nama Paket",
            "Kategori", "Porsi", "Total Anggaran", "Status"
        };
        modelTrx = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable tblTrx = new JTable(modelTrx);
        tblTrx.setRowHeight(24);

        panel.add(topWrapper, BorderLayout.NORTH);
        panel.add(new JScrollPane(tblTrx), BorderLayout.CENTER);

        btnKirim.addActionListener(e -> aksiProsesDistribusi());
        btnEkspor.addActionListener(e -> aksiEksporTrx());

        return panel;
    }

    private JLabel buatKartuStat(String judul, String nilai, Color bg) {
        JLabel lbl = new JLabel(
                "<html><div style='padding:6px;'><b>" + judul
                        + "</b><br><span style='font-size:14px;'>" + nilai + "</span></div></html>");
        lbl.setOpaque(true);
        lbl.setBackground(bg);
        lbl.setBorder(BorderFactory.createLineBorder(new Color(203, 213, 225)));
        return lbl;
    }

    // ==================== TAB 2: MASTER SEKOLAH (CRUD) ====================
    private JPanel buatPanelSekolah() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 15, 15, 15));

        JPanel form = new JPanel(new GridLayout(5, 2, 10, 8));
        form.setBorder(BorderFactory.createTitledBorder("Kelola Data Sekolah Penerima"));

        txtNpsn = new JTextField();
        txtNamaSekolah = new JTextField();
        txtAlamatSekolah = new JTextField();
        txtKuotaSekolah = new JTextField();

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnReset = new JButton("Reset Form");
        JButton btnTambah = new JButton("Tambah Sekolah");
        JButton btnUbah = new JButton("Simpan Perubahan");
        JButton btnHapus = new JButton("Hapus Sekolah");
        btnHapus.setForeground(Color.RED);

        panelTombol.add(btnReset);
        panelTombol.add(btnTambah);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);

        form.add(new JLabel("NPSN (Kode Unik):"));
        form.add(txtNpsn);
        form.add(new JLabel("Nama Sekolah:"));
        form.add(txtNamaSekolah);
        form.add(new JLabel("Alamat Lengkap:"));
        form.add(txtAlamatSekolah);
        form.add(new JLabel("Kuota Siswa Maksimal:"));
        form.add(txtKuotaSekolah);
        form.add(new JLabel("Aksi Data:"));
        form.add(panelTombol);

        String[] kolom = {"NPSN", "Nama Sekolah", "Alamat", "Kuota Siswa"};
        modelSekolah = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblSekolah = new JTable(modelSekolah);
        tblSekolah.setRowHeight(24);

        tblSekolah.getSelectionModel().addListSelectionListener(e -> {
            int row = tblSekolah.getSelectedRow();
            if (row >= 0) {
                txtNpsn.setText(modelSekolah.getValueAt(row, 0).toString());
                txtNpsn.setEditable(false);
                txtNamaSekolah.setText(modelSekolah.getValueAt(row, 1).toString());
                txtAlamatSekolah.setText(modelSekolah.getValueAt(row, 2).toString());
                txtKuotaSekolah.setText(modelSekolah.getValueAt(row, 3).toString());
            }
        });

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(tblSekolah), BorderLayout.CENTER);

        btnReset.addActionListener(e -> {
            txtNpsn.setText("");
            txtNpsn.setEditable(true);
            txtNamaSekolah.setText("");
            txtAlamatSekolah.setText("");
            txtKuotaSekolah.setText("");
            tblSekolah.clearSelection();
        });

        btnTambah.addActionListener(e -> {
            try {
                int kuota = Integer.parseInt(txtKuotaSekolah.getText().trim());
                controller.simpanSekolahBaru(
                        txtNpsn.getText(), txtNamaSekolah.getText(), txtAlamatSekolah.getText(), kuota);
                JOptionPane.showMessageDialog(this, "Sekolah baru berhasil ditambahkan!");
                btnReset.doClick();
                muatSemuaData();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(
                        this, "Kuota siswa harus berupa angka!", "Error", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        this, ambilPesanError(ex), "Gagal Simpan", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnUbah.addActionListener(e -> {
            try {
                int kuota = Integer.parseInt(txtKuotaSekolah.getText().trim());
                controller.perbaruiSekolah(
                        txtNpsn.getText(), txtNamaSekolah.getText(), txtAlamatSekolah.getText(), kuota);
                JOptionPane.showMessageDialog(this, "Data sekolah berhasil diperbarui!");
                btnReset.doClick();
                muatSemuaData();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(
                        this, "Kuota siswa harus berupa angka!", "Error", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        this, ambilPesanError(ex), "Gagal Update", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnHapus.addActionListener(e -> {
            int row = tblSekolah.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Pilih baris sekolah di tabel terlebih dahulu!");
                return;
            }
            String npsn = modelSekolah.getValueAt(row, 0).toString();
            int konfirm = JOptionPane.showConfirmDialog(
                    this, "Hapus sekolah NPSN " + npsn + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (konfirm == JOptionPane.YES_OPTION) {
                try {
                    controller.hapusSekolah(npsn);
                    btnReset.doClick();
                    muatSemuaData();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Tidak bisa menghapus sekolah yang sudah memiliki riwayat transaksi.",
                            "Error Relasi DB",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        return panel;
    }

    // ==================== TAB 3: MASTER PAKET & STOK (CRUD) ====================
    private JPanel buatPanelPaket() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 15, 15, 15));

        JPanel form = new JPanel(new GridLayout(5, 4, 10, 8));
        form.setBorder(BorderFactory.createTitledBorder("Tambah Paket Makanan Baru & Restok Dapur"));

        txtKodePaket = new JTextField();
        txtNamaPaket = new JTextField();
        txtMenuUtama = new JTextField();
        txtStokAwal = new JTextField();
        txtHargaDasar = new JTextField();
        cbTipePaket = new JComboBox<>(new String[]{"REGULER", "KHUSUS"});
        lblAtributDinamis = new JLabel("Jenjang (SD/SMP/SMA):");
        txtAtributKhusus = new JTextField("SD");
        chkBonusSusu = new JCheckBox("Bonus Susu (+Rp3.000)", true);

        JButton btnTambahPaket = new JButton("Simpan Paket Baru");
        JButton btnHapusPaket = new JButton("Hapus Paket Terpilih");
        btnHapusPaket.setForeground(Color.RED);

        txtTambahStok = new JTextField(6);
        JButton btnRestok = new JButton("+ Tambah Stok Terpilih");
        JPanel panelRestok = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        panelRestok.add(new JLabel("Porsi:"));
        panelRestok.add(txtTambahStok);
        panelRestok.add(btnRestok);

        form.add(new JLabel("Kode Paket:"));
        form.add(txtKodePaket);
        form.add(new JLabel("Tipe Paket:"));
        form.add(cbTipePaket);

        form.add(new JLabel("Nama Paket:"));
        form.add(txtNamaPaket);
        form.add(lblAtributDinamis);
        form.add(txtAtributKhusus);

        form.add(new JLabel("Menu Utama:"));
        form.add(txtMenuUtama);
        form.add(new JLabel("Opsi Tambahan:"));
        form.add(chkBonusSusu);

        form.add(new JLabel("Stok Awal (Porsi):"));
        form.add(txtStokAwal);
        form.add(new JLabel("Harga Dasar (Rp):"));
        form.add(txtHargaDasar);

        form.add(btnHapusPaket);
        form.add(btnTambahPaket);
        form.add(new JLabel("Restok Harian:"));
        form.add(panelRestok);

        cbTipePaket.addActionListener(e -> {
            boolean isReguler = "REGULER".equals(cbTipePaket.getSelectedItem());
            if (isReguler) {
                lblAtributDinamis.setText("Jenjang (SD/SMP/SMA):");
                txtAtributKhusus.setText("SD");
                chkBonusSusu.setEnabled(true);
            } else {
                lblAtributDinamis.setText("Jenis Kebutuhan Khusus:");
                txtAtributKhusus.setText("Bebas Alergi");
                chkBonusSusu.setSelected(false);
                chkBonusSusu.setEnabled(false);
            }
        });

        String[] kolom = {
            "Kode", "Nama Paket", "Kategori", "Menu Utama",
            "Stok Dapur", "Harga Dasar", "Estimasi 1 Porsi"
        };
        modelPaket = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblPaket = new JTable(modelPaket);
        tblPaket.setRowHeight(24);

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(tblPaket), BorderLayout.CENTER);

        btnTambahPaket.addActionListener(e -> {
            try {
                String tipe = cbTipePaket.getSelectedItem().toString();
                String kode = txtKodePaket.getText().trim();
                String nama = txtNamaPaket.getText().trim();
                String menu = txtMenuUtama.getText().trim();
                int stok = Integer.parseInt(txtStokAwal.getText().trim());
                double harga = Double.parseDouble(txtHargaDasar.getText().trim());
                boolean bonusSusu = "REGULER".equalsIgnoreCase(tipe) && chkBonusSusu.isSelected();

                PaketMakanan paketBaru = PaketFactory.buatPaket(
                        tipe, kode, nama, menu, stok, harga,
                        txtAtributKhusus.getText().trim(), bonusSusu, 2500.0
                );
                controller.simpanPaketBaru(paketBaru);
                JOptionPane.showMessageDialog(this, "Paket makanan baru berhasil ditambahkan!");
                txtKodePaket.setText("");
                txtNamaPaket.setText("");
                txtMenuUtama.setText("");
                txtStokAwal.setText("");
                txtHargaDasar.setText("");
                muatSemuaData();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(
                        this, "Stok dan Harga Dasar harus berupa angka!", "Input Salah", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        this, ambilPesanError(ex), "Gagal Simpan Paket", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnRestok.addActionListener(e -> {
            int row = tblPaket.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Pilih baris paket di tabel terlebih dahulu!");
                return;
            }
            if (cacheDaftarPaket == null || row >= cacheDaftarPaket.size()) {
                JOptionPane.showMessageDialog(this, "Data paket belum sinkron, silakan tunggu muat ulang.");
                return;
            }
            try {
                int tambahan = Integer.parseInt(txtTambahStok.getText().trim());
                PaketMakanan paketDipilih = cacheDaftarPaket.get(row);
                controller.tambahStokDapur(paketDipilih, tambahan);
                JOptionPane.showMessageDialog(
                        this, "Stok " + paketDipilih.getNamaPaket() + " berhasil ditambah!");
                txtTambahStok.setText("");
                muatSemuaData();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(
                        this, "Masukkan angka porsi yang valid!", "Error", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        this, ambilPesanError(ex), "Gagal Restok", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnHapusPaket.addActionListener(e -> {
            int row = tblPaket.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Pilih baris paket di tabel terlebih dahulu!");
                return;
            }
            String kode = modelPaket.getValueAt(row, 0).toString();
            try {
                controller.hapusPaket(kode);
                muatSemuaData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "Paket tidak bisa dihapus karena sudah dipakai di transaksi.",
                        "Error Relasi DB",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        return panel;
    }

    // ==================== SINKRONISASI SEMUA DATA (SWINGWORKER) ====================
    // Dibantu oleh AI Gemini untuk pemuatan data basis data di background thread
    private void muatSemuaData() {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            List<SekolahPenerima> listSekolah;
            List<PaketMakanan> listPaketBaru;
            List<TransaksiDistribusi> listTrx;

            @Override
            protected Void doInBackground() throws Exception {
                listSekolah = controller.muatDaftarSekolah();
                listPaketBaru = controller.muatDaftarPaket();
                listTrx = controller.muatRiwayatTransaksi();
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    cacheDaftarPaket = listPaketBaru;

                    cbSekolah.removeAllItems();
                    modelSekolah.setRowCount(0);
                    for (SekolahPenerima s : listSekolah) {
                        cbSekolah.addItem(s);
                        modelSekolah.addRow(new Object[]{
                            s.getNpsn(), s.getNamaSekolah(), s.getAlamat(), s.getKuotaSiswa()
                        });
                    }

                    cbPaket.removeAllItems();
                    modelPaket.setRowCount(0);
                    for (PaketMakanan p : cacheDaftarPaket) {
                        cbPaket.addItem(p);
                        modelPaket.addRow(new Object[]{
                            p.getKodePaket(), p.getNamaPaket(), p.getKategoriPaket(), p.getMenuUtama(),
                            p.getStokPorsi() + " porsi", String.format("Rp %,.0f", p.getHargaDasar()),
                            String.format("Rp %,.0f", p.hitungBiayaProduksi(1))
                        });
                    }

                    modelTrx.setRowCount(0);
                    int totalPorsi = 0;
                    double totalDana = 0;
                    for (TransaksiDistribusi t : listTrx) {
                        totalPorsi += t.getJumlahPorsi();
                        totalDana += t.getTotalAnggaran();
                        modelTrx.addRow(new Object[]{
                            t.getIdTransaksi(), t.getTanggalKirim(), t.getSekolah().getNamaSekolah(),
                            t.getPaket().getNamaPaket(), t.getPaket().getKategoriPaket(),
                            t.getJumlahPorsi(), String.format("Rp %,.0f", t.getTotalAnggaran()),
                            t.getStatusPengiriman()
                        });
                    }

                    lblTotalTrx.setText(
                            "<html><div style='padding:6px;'><b>Total Pengiriman</b><br><span style='font-size:14px;'>"
                                    + listTrx.size() + " Transaksi</span></div></html>");
                    lblTotalPorsi.setText(
                            "<html><div style='padding:6px;'><b>Total Porsi Tersalur</b><br><span style='font-size:14px;'>"
                                    + String.format("%,d", totalPorsi) + " Porsi</span></div></html>");
                    lblTotalAnggaran.setText(
                            "<html><div style='padding:6px;'><b>Total Anggaran Produksi</b><br><span style='font-size:14px;'>Rp "
                                    + String.format("%,.0f", totalDana) + "</span></div></html>");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(
                            MainFrame.this,
                            "Gagal memuat data: " + ambilPesanError(ex),
                            "Error DB",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void aksiProsesDistribusi() {
        String id = txtIdTrx.getText();
        SekolahPenerima sekolah = (SekolahPenerima) cbSekolah.getSelectedItem();
        PaketMakanan paket = (PaketMakanan) cbPaket.getSelectedItem();
        int jumlah;

        try {
            jumlah = Integer.parseInt(txtJumlah.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Jumlah porsi harus berupa angka bulat tanpa titik/koma!",
                    "Input Tidak Valid",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        btnKirim.setEnabled(false);
        SwingWorker<TransaksiDistribusi, Void> worker = new SwingWorker<>() {
            @Override
            protected TransaksiDistribusi doInBackground() throws Exception {
                return controller.prosesDistribusi(id, sekolah, paket, jumlah);
            }

            @Override
            protected void done() {
                btnKirim.setEnabled(true);
                try {
                    TransaksiDistribusi hasil = get();
                    JOptionPane.showMessageDialog(
                            MainFrame.this,
                            "Distribusi berhasil dicatat!\nTotal Anggaran: Rp "
                                    + String.format("%,.0f", hasil.getTotalAnggaran()));
                    txtIdTrx.setText(generateIdTrx());
                    txtJumlah.setText("");
                    muatSemuaData();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(
                            MainFrame.this,
                            ambilPesanError(ex),
                            "Validasi Gagal",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    // Dibantu oleh AI Gemini untuk proses ekspor berkas CSV di background thread
    private void aksiEksporTrx() {
        btnEkspor.setEnabled(false);
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                List<TransaksiDistribusi> data = controller.muatRiwayatTransaksi();
                controller.eksporKeCsv(data, "Laporan_Distribusi_SIMBAR.csv");
                return null;
            }

            @Override
            protected void done() {
                btnEkspor.setEnabled(true);
                try {
                    get();
                    JOptionPane.showMessageDialog(
                            MainFrame.this, "Laporan berhasil diekspor ke Laporan_Distribusi_SIMBAR.csv!");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(
                            MainFrame.this,
                            "Gagal ekspor: " + ambilPesanError(ex),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private String ambilPesanError(Exception ex) {
        Throwable cause = ex.getCause();
        if (cause != null && cause.getMessage() != null && !cause.getMessage().isEmpty()) {
            return cause.getMessage();
        }
        if (ex.getMessage() != null && !ex.getMessage().isEmpty()) {
            return ex.getMessage();
        }
        return ex.toString();
    }

    private String generateIdTrx() {
        return "TRX-" + (1000 + (int) (Math.random() * 9000));
    }

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}