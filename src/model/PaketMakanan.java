package model;

import exception.DataTidakValidException;
import exception.StokTidakCukupException;

/**
 * Kelas abstrak induk yang merepresentasikan paket makanan pada program MBG.
 * Menerapkan konsep pewarisan dan polimorfisme untuk variasi jenis paket.
 */
public abstract class PaketMakanan {
    protected String kodePaket;
    protected String namaPaket;
    protected String menuUtama;
    protected int stokPorsi;
    protected double hargaDasar;

    public PaketMakanan(String kodePaket, String namaPaket, String menuUtama, int stokPorsi, double hargaDasar) {
        this.kodePaket = kodePaket;
        this.namaPaket = namaPaket;
        this.menuUtama = menuUtama;
        this.stokPorsi = stokPorsi;
        this.hargaDasar = hargaDasar;
    }

    /**
     * Mengurangi stok porsi dapur saat transaksi distribusi dicatat.
     *
     * @param jumlah jumlah porsi yang akan dikirim ke sekolah
     * @throws StokTidakCukupException jika jumlah <= 0 atau melebihi stok tersedia
     */
    public void kurangiStok(int jumlah) throws StokTidakCukupException {
        if (jumlah <= 0) {
            throw new StokTidakCukupException("Jumlah porsi harus lebih dari 0.");
        }
        if (jumlah > this.stokPorsi) {
            throw new StokTidakCukupException("Stok dapur tidak mencukupi! Sisa stok: " + this.stokPorsi);
        }
        this.stokPorsi -= jumlah;
    }

    /**
     * Menambah stok porsi harian di dapur pusat.
     *
     * @param jumlah jumlah porsi tambahan hasil produksi dapur
     * @throws DataTidakValidException jika jumlah tambahan bernilai <= 0
     */
    public void tambahStok(int jumlah) throws DataTidakValidException {
        if (jumlah <= 0) {
            throw new DataTidakValidException("Jumlah penambahan stok harus lebih dari 0.");
        }
        this.stokPorsi += jumlah;
    }

    /**
     * Menghitung total biaya produksi berdasarkan karakteristik masing-masing turunan paket.
     *
     * @param jumlahPorsi banyaknya porsi yang diproduksi
     * @return total biaya produksi dalam Rupiah
     */
    public abstract double hitungBiayaProduksi(int jumlahPorsi);

    public abstract String getKategoriPaket();
    public abstract String getTipePaket();
    public abstract String getDetailSpesifik();
    public abstract boolean isBonusSusu();
    public abstract double getBiayaTambahan();

    public String getKodePaket() { return kodePaket; }
    public String getNamaPaket() { return namaPaket; }
    public String getMenuUtama() { return menuUtama; }
    public int getStokPorsi() { return stokPorsi; }
    public double getHargaDasar() { return hargaDasar; }

    @Override
    public String toString() {
        return kodePaket + " - " + namaPaket + " (Stok: " + stokPorsi + ")";
    }
}