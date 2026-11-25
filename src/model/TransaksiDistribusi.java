package model;

import exception.KuotaMelebihiBatasException;
import exception.StokTidakCukupException;
import java.time.LocalDate;

public class TransaksiDistribusi implements DapatDiekspor {
    private String idTransaksi;
    private LocalDate tanggalKirim;
    private SekolahPenerima sekolah;
    private PaketMakanan paket;
    private int jumlahPorsi;
    private double totalAnggaran;
    private String statusPengiriman;

    public TransaksiDistribusi(String idTransaksi, LocalDate tanggalKirim, SekolahPenerima sekolah, 
                               PaketMakanan paket, int jumlahPorsi) 
                               throws StokTidakCukupException, KuotaMelebihiBatasException {
        if (jumlahPorsi > sekolah.getKuotaSiswa()) {
            throw new KuotaMelebihiBatasException("Jumlah kirim (" + jumlahPorsi + 
                ") melebihi kuota siswa sekolah (" + sekolah.getKuotaSiswa() + ").");
        }
        // Polimorfisme & pengurangan stok otomatis
        paket.kurangiStok(jumlahPorsi);
        this.totalAnggaran = paket.hitungBiayaProduksi(jumlahPorsi);
        
        this.idTransaksi = idTransaksi;
        this.tanggalKirim = tanggalKirim;
        this.sekolah = sekolah;
        this.paket = paket;
        this.jumlahPorsi = jumlahPorsi;
        this.statusPengiriman = "Terkirim";
    }

    public TransaksiDistribusi(String idTransaksi, LocalDate tanggalKirim, SekolahPenerima sekolah, 
                               PaketMakanan paket, int jumlahPorsi, double totalAnggaran, String status) {
        this.idTransaksi = idTransaksi;
        this.tanggalKirim = tanggalKirim;
        this.sekolah = sekolah;
        this.paket = paket;
        this.jumlahPorsi = jumlahPorsi;
        this.totalAnggaran = totalAnggaran;
        this.statusPengiriman = status;
    }

    public String getIdTransaksi() { return idTransaksi; }
    public LocalDate getTanggalKirim() { return tanggalKirim; }
    public SekolahPenerima getSekolah() { return sekolah; }
    public PaketMakanan getPaket() { return paket; }
    public int getJumlahPorsi() { return jumlahPorsi; }
    public double getTotalAnggaran() { return totalAnggaran; }
    public String getStatusPengiriman() { return statusPengiriman; }

    @Override
    public String getHeaderCsv() {
        return "ID Transaksi,Tanggal,Sekolah,Paket Makanan,Kategori,Jumlah Porsi,Total Anggaran,Status";
    }

    @Override
    public String formatKeBarisCsv() {
        return String.join(",", idTransaksi, tanggalKirim.toString(), sekolah.getNamaSekolah(),
                paket.getNamaPaket(), paket.getKategoriPaket(), String.valueOf(jumlahPorsi),
                String.valueOf(totalAnggaran), statusPengiriman);
    }
}