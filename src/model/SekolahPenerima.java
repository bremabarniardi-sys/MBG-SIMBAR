package model;

public class SekolahPenerima implements DapatDiekspor {
    private String npsn;
    private String namaSekolah;
    private String alamat;
    private int kuotaSiswa;

    public SekolahPenerima(String npsn, String namaSekolah, String alamat, int kuotaSiswa) {
        this.npsn = npsn;
        this.namaSekolah = namaSekolah;
        this.alamat = alamat;
        this.kuotaSiswa = kuotaSiswa;
    }

    public String getNpsn() { return npsn; }
    public String getNamaSekolah() { return namaSekolah; }
    public String getAlamat() { return alamat; }
    public int getKuotaSiswa() { return kuotaSiswa; }

    @Override
    public String getHeaderCsv() {
        return "NPSN,Nama Sekolah,Alamat,Kuota Siswa";
    }

    @Override
    public String formatKeBarisCsv() {
        return npsn + "," + namaSekolah + "," + alamat + "," + kuotaSiswa;
    }

    @Override
    public String toString() {
        return npsn + " - " + namaSekolah + " (Kuota: " + kuotaSiswa + ")";
    }
}