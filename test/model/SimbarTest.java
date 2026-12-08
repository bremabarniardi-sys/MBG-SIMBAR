package model;

import exception.KuotaMelebihiBatasException;
import exception.StokTidakCukupException;
import java.time.LocalDate;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/*
 * Dibantu AI: Pengujian unit untuk logika domain SIMBAR (polimorfisme biaya paket,
 * nilai batas stok/kuota, dan eksepsi kustom).
 */
public class SimbarTest {

    private SekolahPenerima sekolahSd;
    private PaketReguler paketRegulerSusu;
    private PaketKhusus paketKhususAlergi;

    @Before
    public void setUp() {
        sekolahSd = new SekolahPenerima("10210001", "SD Negeri 01 Medan", "Jl. Sudirman No. 12", 180);
        // Harga dasar 12000 + bonus susu 3000 = 15000 per porsi, stok awal 180
        paketRegulerSusu = new PaketReguler("PKT-01", "Paket Sehat SD", "Nasi, Ayam, Sayur", 180, 12000.0, "SD", true);
        // Harga dasar 14000 + kemasan steril 2500 = 16500 per porsi, stok awal 50
        paketKhususAlergi = new PaketKhusus("PKT-02", "Paket Bebas Alergi", "Nasi, Daging, Sup", 50, 14000.0, "Bebas Alergi", 2500.0);
    }

    // Kasus Uji 1 (Normal & Polimorfisme): Perhitungan biaya paket reguler dengan bonus susu
    @Test
    public void testHitungBiayaPaketRegulerDenganSusu() {
        double biaya = paketRegulerSusu.hitungBiayaProduksi(10);
        assertEquals(150000.0, biaya, 0.001);
    }

    // Kasus Uji 2 (Normal & Polimorfisme): Perhitungan biaya paket khusus dengan kemasan steril
    @Test
    public void testHitungBiayaPaketKhususKemasanSteril() {
        double biaya = paketKhususAlergi.hitungBiayaProduksi(10);
        assertEquals(165000.0, biaya, 0.001);
    }

    // Kasus Uji 3 (Nilai Batas 1): Mengambil tepat seluruh stok yang tersedia (batas atas stok = 50 -> sisa 0)
    @Test
    public void testBatasStokTepatHabis() throws StokTidakCukupException, KuotaMelebihiBatasException {
        SekolahPenerima sekolahKecil = new SekolahPenerima("10210099", "SD Percobaan", "Jl. Contoh No. 1", 50);
        TransaksiDistribusi trx = new TransaksiDistribusi("TRX-01", LocalDate.now(), sekolahKecil, paketKhususAlergi, 50);

        assertEquals(50, trx.getJumlahPorsi());
        assertEquals(0, paketKhususAlergi.getStokPorsi());
        assertEquals(825000.0, trx.getTotalAnggaran(), 0.001);
    }

    // Kasus Uji 4 (Nilai Batas 2): Mengirim tepat sama dengan batas kuota siswa sekolah (batas atas kuota = 180)
    @Test
    public void testBatasKuotaSiswaTepat() throws StokTidakCukupException, KuotaMelebihiBatasException {
        TransaksiDistribusi trx = new TransaksiDistribusi("TRX-02", LocalDate.now(), sekolahSd, paketRegulerSusu, 180);

        assertEquals(180, trx.getJumlahPorsi());
        assertEquals(0, paketRegulerSusu.getStokPorsi());
    }

    // Kasus Uji 5 (Kondisi Gagal): Melempar StokTidakCukupException saat porsi melebihi stok dapur
    @Test(expected = StokTidakCukupException.class)
    public void testGagalStokTidakCukup() throws StokTidakCukupException, KuotaMelebihiBatasException {
        SekolahPenerima sekolahBesar = new SekolahPenerima("10210002", "SMP Negeri 03", "Jl. Gatot Subroto", 300);

        try {
            new TransaksiDistribusi("TRX-FAIL-1", LocalDate.now(), sekolahBesar, paketKhususAlergi, 51);
        } finally {
            // Pastikan stok tidak berubah ketika transaksi gagal
            assertEquals(50, paketKhususAlergi.getStokPorsi());
        }
    }

    // Kasus Uji 6 (Kondisi Gagal): Melempar KuotaMelebihiBatasException saat porsi melebihi kuota sekolah
    @Test(expected = KuotaMelebihiBatasException.class)
    public void testGagalKuotaMelebihiBatas() throws StokTidakCukupException, KuotaMelebihiBatasException {
        new TransaksiDistribusi("TRX-FAIL-2", LocalDate.now(), sekolahSd, paketRegulerSusu, 181);
    }
}