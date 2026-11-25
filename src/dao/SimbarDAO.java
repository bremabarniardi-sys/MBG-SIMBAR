package dao;

import model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SimbarDAO {

    public List<PaketMakanan> getAllPaket() throws SQLException {
        List<PaketMakanan> list = new ArrayList<>();
        String sql = "SELECT * FROM paket_makanan";
        try (Connection conn = KoneksiDatabase.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String tipe = rs.getString("tipe_paket");
                if ("REGULER".equalsIgnoreCase(tipe)) {
                    list.add(new PaketReguler(
                        rs.getString("kode_paket"), rs.getString("nama_paket"),
                        rs.getString("menu_utama"), rs.getInt("stok_porsi"),
                        rs.getDouble("harga_dasar"), rs.getString("jenjang_pendidikan"),
                        rs.getBoolean("bonus_susu")
                    ));
                } else {
                    list.add(new PaketKhusus(
                        rs.getString("kode_paket"), rs.getString("nama_paket"),
                        rs.getString("menu_utama"), rs.getInt("stok_porsi"),
                        rs.getDouble("harga_dasar"), rs.getString("jenis_kebutuhan"),
                        rs.getDouble("biaya_kemasan_steril")
                    ));
                }
            }
        }
        return list;
    }

    public List<SekolahPenerima> getAllSekolah() throws SQLException {
        List<SekolahPenerima> list = new ArrayList<>();
        String sql = "SELECT * FROM sekolah_penerima";
        try (Connection conn = KoneksiDatabase.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new SekolahPenerima(
                    rs.getString("npsn"), rs.getString("nama_sekolah"),
                    rs.getString("alamat"), rs.getInt("kuota_siswa")
                ));
            }
        }
        return list;
    }

    public void simpanTransaksiDanUpdateStok(TransaksiDistribusi trx) throws SQLException {
        String sqlInsert = "INSERT INTO transaksi_distribusi VALUES (?, ?, ?, ?, ?, ?, ?)";
        String sqlUpdateStok = "UPDATE paket_makanan SET stok_porsi = ? WHERE kode_paket = ?";
        
        try (Connection conn = KoneksiDatabase.getConnection()) {
            conn.setAutoCommit(false); // Transaksi atomik
            try (PreparedStatement psIns = conn.prepareStatement(sqlInsert);
                 PreparedStatement psUpd = conn.prepareStatement(sqlUpdateStok)) {
                
                psIns.setString(1, trx.getIdTransaksi());
                psIns.setDate(2, Date.valueOf(trx.getTanggalKirim()));
                psIns.setString(3, trx.getSekolah().getNpsn());
                psIns.setString(4, trx.getPaket().getKodePaket());
                psIns.setInt(5, trx.getJumlahPorsi());
                psIns.setDouble(6, trx.getTotalAnggaran());
                psIns.setString(7, trx.getStatusPengiriman());
                psIns.executeUpdate();

                psUpd.setInt(1, trx.getPaket().getStokPorsi());
                psUpd.setString(2, trx.getPaket().getKodePaket());
                psUpd.executeUpdate();

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public List<TransaksiDistribusi> getAllTransaksi(List<SekolahPenerima> daftarSekolah, List<PaketMakanan> daftarPaket) throws SQLException {
        List<TransaksiDistribusi> list = new ArrayList<>();
        String sql = "SELECT * FROM transaksi_distribusi ORDER BY tanggal_kirim DESC";
        try (Connection conn = KoneksiDatabase.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String npsn = rs.getString("npsn");
                String kode = rs.getString("kode_paket");
                SekolahPenerima s = daftarSekolah.stream().filter(x -> x.getNpsn().equals(npsn)).findFirst().orElse(null);
                PaketMakanan p = daftarPaket.stream().filter(x -> x.getKodePaket().equals(kode)).findFirst().orElse(null);
                if (s != null && p != null) {
                    list.add(new TransaksiDistribusi(
                        rs.getString("id_transaksi"), rs.getDate("tanggal_kirim").toLocalDate(),
                        s, p, rs.getInt("jumlah_porsi"), rs.getDouble("total_anggaran"),
                        rs.getString("status_pengiriman")
                    ));
                }
            }
        }
        return list;
    }
}