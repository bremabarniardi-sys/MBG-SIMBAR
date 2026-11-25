
package model;

import exception.StokTidakCukupException;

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

    public void kurangiStok(int jumlah) throws StokTidakCukupException {
        if (jumlah <= 0) {
            throw new StokTidakCukupException("Jumlah porsi harus lebih dari 0.");
        }
        if (jumlah > this.stokPorsi) {
            throw new StokTidakCukupException("Stok dapur tidak mencukupi! Sisa stok: " + this.stokPorsi);
        }
        this.stokPorsi -= jumlah;
    }

    public abstract double hitungBiayaProduksi(int jumlahPorsi);
    public abstract String getKategoriPaket();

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