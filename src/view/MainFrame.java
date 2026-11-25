package view;

import controller.SimbarController;
import model.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {
    private final SimbarController controller = new SimbarController();
    private JComboBox<SekolahPenerima> cbSekolah;
    private JComboBox<PaketMakanan> cbPaket;
    private JTextField txtIdTrx, txtJumlah;
    private JTable tabelRiwayat;
    private DefaultTableModel tableModel;

    public MainFrame() {
        setTitle("SIMBAR - Sistem Informasi Distribusi Makan Bergizi Gratis");
        setSize(850, 520);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
        muatDataAwal();
    }

    private void initComponents() {
        JPanel panelForm = new JPanel(new GridLayout(5, 2, 10, 10));
        panelForm.setBorder(BorderFactory.createTitledBorder("Input Distribusi Paket MBG"));

        txtIdTrx = new JTextField("TRX-" + System.currentTimeMillis() % 10000);
        cbSekolah = new JComboBox<>();
        cbPaket = new JComboBox<>();
        txtJumlah = new JTextField();

        JButton btnKirim = new JButton("Proses Distribusi");
        JButton btnEkspor = new JButton("Ekspor Laporan CSV");

        panelForm.add(new JLabel("ID Transaksi:"));
        panelForm.add(txtIdTrx);
        panelForm.add(new JLabel("Sekolah Penerima:"));
        panelForm.add(cbSekolah);
        panelForm.add(new JLabel("Paket Makanan:"));
        panelForm.add(cbPaket);
        panelForm.add(new JLabel("Jumlah Porsi:"));
        panelForm.add(txtJumlah);
        panelForm.add(btnEkspor);
        panelForm.add(btnKirim);

        String[] kolom = {"ID Transaksi", "Tanggal", "Sekolah", "Paket", "Kategori", "Porsi", "Total Anggaran", "Status"};
        tableModel = new DefaultTableModel(kolom, 0);
        tabelRiwayat = new JTable(tableModel);

        add(panelForm, BorderLayout.NORTH);
        add(new JScrollPane(tabelRiwayat), BorderLayout.CENTER);

        btnKirim.addActionListener(e -> aksiKirim());
        btnEkspor.addActionListener(e -> aksiEkspor());
    }

    private void muatDataAwal() {
        try {
            cbSekolah.removeAllItems();
            for (SekolahPenerima s : controller.muatDaftarSekolah()) cbSekolah.addItem(s);

            cbPaket.removeAllItems();
            for (PaketMakanan p : controller.muatDaftarPaket()) cbPaket.addItem(p);

            tableModel.setRowCount(0);
            for (TransaksiDistribusi t : controller.muatRiwayatTransaksi()) {
                tableModel.addRow(new Object[]{
                    t.getIdTransaksi(), t.getTanggalKirim(), t.getSekolah().getNamaSekolah(),
                    t.getPaket().getNamaPaket(), t.getPaket().getKategoriPaket(),
                    t.getJumlahPorsi(), String.format("Rp %,.0f", t.getTotalAnggaran()), t.getStatusPengiriman()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data: " + ex.getMessage(), "Error DB", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiKirim() {
        try {
            String id = txtIdTrx.getText();
            SekolahPenerima sekolah = (SekolahPenerima) cbSekolah.getSelectedItem();
            PaketMakanan paket = (PaketMakanan) cbPaket.getSelectedItem();
            int jumlah = Integer.parseInt(txtJumlah.getText().trim());

            TransaksiDistribusi hasil = controller.prosesDistribusi(id, sekolah, paket, jumlah);
            JOptionPane.showMessageDialog(this, "Distribusi berhasil! Total Anggaran: Rp " + String.format("%,.0f", hasil.getTotalAnggaran()));
            
            txtIdTrx.setText("TRX-" + System.currentTimeMillis() % 10000);
            txtJumlah.setText("");
            muatDataAwal();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Jumlah porsi harus berupa angka!", "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiEkspor() {
        try {
            List<TransaksiDistribusi> data = controller.muatRiwayatTransaksi();
            controller.eksporKeCsv(data, "Laporan_Distribusi_SIMBAR.csv");
            JOptionPane.showMessageDialog(this, "Berhasil diekspor ke Laporan_Distribusi_SIMBAR.csv!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal ekspor: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}