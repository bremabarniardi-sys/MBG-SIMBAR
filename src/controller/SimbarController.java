package controller;

import dao.SimbarDAO;
import exception.DataTidakValidException;
import exception.MbgException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.DapatDiekspor;
import model.PaketMakanan;
import model.SekolahPenerima;
import model.TransaksiDistribusi;

// Dibantu AI: Penyusunan alur validasi bisnis, pengelolaan koleksi, dan ekspor CSV pada SimbarController.
public class SimbarController {

    private final SimbarDAO dao = new SimbarDAO();

    /**
     * Memuat seluruh daftar paket makanan dan mengurutkannya berdasarkan stok terbanyak.
     *
     * @return daftar paket makanan terurut menggunakan Comparator lambda
     * @throws SQLException jika terjadi kesalahan koneksi atau kueri basis data
     */
    public List<PaketMakanan> muatDaftarPaket() throws SQLException {
        List<PaketMakanan> daftar = dao.getAllPaket();
        daftar.sort(Comparator.comparingInt(PaketMakanan::getStokPorsi).reversed());
        return daftar;
    }

    public List<SekolahPenerima> muatDaftarSekolah() throws SQLException {
        return new ArrayList<>(dao.getMapSekolah().values());
    }

    public List<TransaksiDistribusi> muatRiwayatTransaksi() throws SQLException {
        Map<String, SekolahPenerima> mapSekolah = dao.getMapSekolah();
        Map<String, PaketMakanan> mapPaket = new HashMap<>();
        for (PaketMakanan p : dao.getAllPaket()) {
            mapPaket.put(p.getKodePaket(), p);
        }
        return dao.getAllTransaksi(mapSekolah, mapPaket);
    }

    public void simpanSekolahBaru(String npsn, String nama, String alamat, int kuota)
            throws DataTidakValidException, SQLException {
        if (npsn == null || npsn.trim().isEmpty() || nama == null || nama.trim().isEmpty()) {
            throw new DataTidakValidException("NPSN dan Nama Sekolah tidak boleh kosong!");
        }
        if (kuota <= 0) {
            throw new DataTidakValidException("Kuota siswa harus lebih dari 0!");
        }
        String alamatBersih = alamat == null ? "" : alamat.trim();
        dao.tambahSekolah(new SekolahPenerima(npsn.trim(), nama.trim(), alamatBersih, kuota));
    }

    public void perbaruiSekolah(String npsn, String nama, String alamat, int kuota)
            throws DataTidakValidException, SQLException {
        if (npsn == null || npsn.trim().isEmpty()) {
            throw new DataTidakValidException("NPSN sekolah tidak boleh kosong!");
        }
        if (nama == null || nama.trim().isEmpty() || kuota <= 0) {
            throw new DataTidakValidException("Nama sekolah wajib diisi dan kuota harus > 0!");
        }
        String alamatBersih = alamat == null ? "" : alamat.trim();
        dao.updateSekolah(new SekolahPenerima(npsn.trim(), nama.trim(), alamatBersih, kuota));
    }

    public void hapusSekolah(String npsn) throws SQLException {
        dao.hapusSekolah(npsn);
    }

    public void simpanPaketBaru(PaketMakanan paket) throws DataTidakValidException, SQLException {
        if (paket == null) {
            throw new DataTidakValidException("Data paket tidak boleh kosong!");
        }
        if (paket.getKodePaket().trim().isEmpty() || paket.getNamaPaket().trim().isEmpty()) {
            throw new DataTidakValidException("Kode dan Nama Paket wajib diisi!");
        }
        if (paket.getStokPorsi() < 0 || paket.getHargaDasar() <= 0) {
            throw new DataTidakValidException("Stok tidak boleh negatif dan harga dasar harus > 0!");
        }
        dao.tambahPaket(paket);
    }

    public void tambahStokDapur(PaketMakanan paket, int tambahanPorsi)
            throws DataTidakValidException, SQLException {
        if (paket == null) {
            throw new DataTidakValidException("Pilih paket makanan terlebih dahulu!");
        }
        paket.tambahStok(tambahanPorsi);
        dao.updateStokPaket(paket.getKodePaket(), paket.getStokPorsi());
    }

    public void hapusPaket(String kodePaket) throws SQLException {
        dao.hapusPaket(kodePaket);
    }

    /**
     * Memvalidasi dan mencatat transaksi distribusi paket makanan ke sekolah penerima.
     *
     * @param idTrx kode unik transaksi
     * @param sekolah objek sekolah tujuan distribusi
     * @param paket objek paket makanan yang dikirim
     * @param jumlahPorsi banyaknya porsi yang dialokasikan
     * @return objek TransaksiDistribusi yang berhasil disimpan
     * @throws MbgException jika melanggar aturan kuota, stok, atau input kosong
     * @throws SQLException jika gagal menyimpan transaksi ke MySQL
     */
    public TransaksiDistribusi prosesDistribusi(
            String idTrx, SekolahPenerima sekolah, PaketMakanan paket, int jumlahPorsi)
            throws MbgException, SQLException {
        if (idTrx == null || idTrx.trim().isEmpty()) {
            throw new MbgException("ID Transaksi wajib diisi!");
        }
        if (sekolah == null || paket == null) {
            throw new MbgException("Pilih Sekolah Penerima dan Paket Makanan terlebih dahulu!");
        }
        TransaksiDistribusi trx = new TransaksiDistribusi(
                idTrx.trim(), LocalDate.now(), sekolah, paket, jumlahPorsi);
        dao.simpanTransaksiDanUpdateStok(trx);
        return trx;
    }

    public void eksporKeCsv(List<? extends DapatDiekspor> dataList, String namaFile)
            throws IOException, MbgException {
        if (dataList == null || dataList.isEmpty()) {
            throw new MbgException("Tidak ada data untuk diekspor!");
        }
        try (PrintWriter pw = new PrintWriter(new FileWriter(namaFile))) {
            pw.println(dataList.get(0).getHeaderCsv());
            for (DapatDiekspor item : dataList) {
                pw.println(item.formatKeBarisCsv());
            }
        }
    }
}