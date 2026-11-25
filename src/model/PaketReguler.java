package model;

public class PaketReguler extends PaketMakanan {
    private String jenjangPendidikan;
    private boolean bonusSusuKotak;

    public PaketReguler(String kodePaket, String namaPaket, String menuUtama, int stokPorsi, 
                        double hargaDasar, String jenjangPendidikan, boolean bonusSusuKotak) {
        super(kodePaket, namaPaket, menuUtama, stokPorsi, hargaDasar);
        this.jenjangPendidikan = jenjangPendidikan;
        this.bonusSusuKotak = bonusSusuKotak;
    }

    @Override
    public double hitungBiayaProduksi(int jumlahPorsi) {
        double tambahanSusu = bonusSusuKotak ? 3000.0 : 0.0;
        return (hargaDasar + tambahanSusu) * jumlahPorsi;
    }

    @Override
    public String getKategoriPaket() {
        return "Reguler (" + jenjangPendidikan + ")";
    }

    public String getJenjangPendidikan() { return jenjangPendidikan; }
    public boolean isBonusSusuKotak() { return bonusSusuKotak; }
}
