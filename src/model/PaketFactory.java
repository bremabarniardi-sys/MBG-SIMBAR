package model;

/*
 * Pola Factory digunakan untuk memusatkan pembuatan objek PaketReguler dan PaketKhusus
 * berdasarkan tipe paket agar logika instansiasi tidak tersebar di DAO, controller, maupun GUI.
 * Pemisahan ini memudahkan penambahan variasi paket baru di masa depan tanpa mengubah banyak
 * bagian kode yang sudah berjalan serta menjaga validasi parameter awal tetap konsisten.
 *
 * Kemungkinan nyata:
 * 1. Saat memuat data paket dari tabel paket_makanan di database melalui SimbarDAO, factory
 *    menentukan apakah objek yang dibentuk adalah PaketReguler atau PaketKhusus.
 * 2. Jika program MBG menambah kategori paket baru (misalnya paket khusus balita atau diet tertentu),
 *    aturan pembuatan objeknya cukup ditambahkan di factory ini.
 *
 * Dibantu AI: Penyusunan komentar pola desain dan method pembuatan objek paket.
 */
public class PaketFactory {

    private PaketFactory() {
        // Kelas utilitas pabrik; instansiasi langsung tidak diperlukan.
    }

    public static PaketMakanan buatPaket(
            String tipe,
            String kodePaket,
            String namaPaket,
            String menuUtama,
            int stokPorsi,
            double hargaDasar,
            String detail,
            boolean bonusSusu,
            double biayaKemasanSteril) {

        if (tipe == null || tipe.trim().isEmpty()) {
            throw new IllegalArgumentException("Tipe paket tidak boleh kosong.");
        }

        if ("REGULER".equalsIgnoreCase(tipe.trim())) {
            return new PaketReguler(
                    kodePaket,
                    namaPaket,
                    menuUtama,
                    stokPorsi,
                    hargaDasar,
                    detail,
                    bonusSusu
            );
        }

        if ("KHUSUS".equalsIgnoreCase(tipe.trim())) {
            return new PaketKhusus(
                    kodePaket,
                    namaPaket,
                    menuUtama,
                    stokPorsi,
                    hargaDasar,
                    detail,
                    biayaKemasanSteril
            );
        }

        throw new IllegalArgumentException("Tipe paket tidak dikenali: " + tipe);
    }
}