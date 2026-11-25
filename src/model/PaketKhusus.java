package model;

public class PaketKhusus extends PaketMakanan {
    private String jenisKebutuhan;
    private double biayaKemasanSteril;

    public PaketKhusus(String kodePaket, String namaPaket, String menuUtama, int stokPorsi, 
                       double hargaDasar, String jenisKebutuhan, double biayaKemasanSteril) {
        super(kodePaket, namaPaket, menuUtama, stokPorsi, hargaDasar);
        this.jenisKebutuhan = jenisKebutuhan;
        this.biayaKemasanSteril = biayaKemasanSteril;
    }

    @Override
    public double hitungBiayaProduksi(int jumlahPorsi) {
        return (hargaDasar + biayaKemasanSteril) * jumlahPorsi;
    }

    @Override
    public String getKategoriPaket() {
        return "Khusus - " + jenisKebutuhan;
    }

    public String getJenisKebutuhan() { return jenisKebutuhan; }
    public double getBiayaKemasanSteril() { return biayaKemasanSteril; }
}