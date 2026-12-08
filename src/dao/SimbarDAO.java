package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.PaketFactory;
import model.PaketMakanan;
import model.SekolahPenerima;
import model.TransaksiDistribusi;

// Dibantu AI: Penyusunan operasi JDBC/DAO dan pengelolaan transaksi distribusi pada SimbarDAO.
public class SimbarDAO {

    public List<PaketMakanan> getAllPaket() throws SQLException {
        List<PaketMakanan> list = new ArrayList<>();
        String sql = "SELECT * FROM paket_makanan ORDER BY kode_paket ASC";

        try (Connection conn = KoneksiDatabase.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String tipe = rs.getString("tipe_paket");
                String detail = "REGULER".equalsIgnoreCase(tipe)
                        ? rs.getString("jenjang_pendidikan")
                        : rs.getString("jenis_kebutuhan");

                list.add(PaketFactory.buatPaket(
                        tipe,
                        rs.getString("kode_paket"),
                        rs.getString("nama_paket"),
                        rs.getString("menu_utama"),
                        rs.getInt("stok_porsi"),
                        rs.getDouble("harga_dasar"),
                        detail,
                        rs.getBoolean("bonus_susu"),
                        rs.getDouble("biaya_kemasan_steril")
                ));
            }
        }
        return list;
    }

    public void tambahPaket(PaketMakanan paket) throws SQLException {
        String sql = "INSERT INTO paket_makanan ("
                + "kode_paket, nama_paket, menu_utama, stok_porsi, harga_dasar, "
                + "tipe_paket, jenjang_pendidikan, bonus_susu, jenis_kebutuhan, biaya_kemasan_steril"
                + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, paket.getKodePaket());
            ps.setString(2, paket.getNamaPaket());
            ps.setString(3, paket.getMenuUtama());
            ps.setInt(4, paket.getStokPorsi());
            ps.setDouble(5, paket.getHargaDasar());
            ps.setString(6, paket.getTipePaket());

            if ("REGULER".equalsIgnoreCase(paket.getTipePaket())) {
                ps.setString(7, paket.getDetailSpesifik());
                ps.setBoolean(8, paket.isBonusSusu());
                ps.setNull(9, Types.VARCHAR);
                ps.setDouble(10, 0.0);
            } else {
                ps.setNull(7, Types.VARCHAR);
                ps.setBoolean(8, false);
                ps.setString(9, paket.getDetailSpesifik());
                ps.setDouble(10, paket.getBiayaTambahan());
            }

            ps.executeUpdate();
        }
    }

    public void updateStokPaket(String kodePaket, int stokBaru) throws SQLException {
        String sql = "UPDATE paket_makanan SET stok_porsi = ? WHERE kode_paket = ?";

        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, stokBaru);
            ps.setString(2, kodePaket);
            ps.executeUpdate();
        }
    }

    public void hapusPaket(String kodePaket) throws SQLException {
        String sql = "DELETE FROM paket_makanan WHERE kode_paket = ?";

        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, kodePaket);
            ps.executeUpdate();
        }
    }

    public Map<String, SekolahPenerima> getMapSekolah() throws SQLException {
        Map<String, SekolahPenerima> map = new LinkedHashMap<>();
        String sql = "SELECT * FROM sekolah_penerima ORDER BY nama_sekolah ASC";

        try (Connection conn = KoneksiDatabase.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                SekolahPenerima s = new SekolahPenerima(
                        rs.getString("npsn"),
                        rs.getString("nama_sekolah"),
                        rs.getString("alamat"),
                        rs.getInt("kuota_siswa")
                );
                map.put(s.getNpsn(), s);
            }
        }
        return map;
    }

    public void tambahSekolah(SekolahPenerima s) throws SQLException {
        String sql = "INSERT INTO sekolah_penerima (npsn, nama_sekolah, alamat, kuota_siswa) VALUES (?, ?, ?, ?)";

        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, s.getNpsn());
            ps.setString(2, s.getNamaSekolah());
            ps.setString(3, s.getAlamat());
            ps.setInt(4, s.getKuotaSiswa());
            ps.executeUpdate();
        }
    }

    public void updateSekolah(SekolahPenerima s) throws SQLException {
        String sql = "UPDATE sekolah_penerima SET nama_sekolah = ?, alamat = ?, kuota_siswa = ? WHERE npsn = ?";

        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, s.getNamaSekolah());
            ps.setString(2, s.getAlamat());
            ps.setInt(3, s.getKuotaSiswa());
            ps.setString(4, s.getNpsn());
            ps.executeUpdate();
        }
    }

    public void hapusSekolah(String npsn) throws SQLException {
        String sql = "DELETE FROM sekolah_penerima WHERE npsn = ?";

        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, npsn);
            ps.executeUpdate();
        }
    }

    public void simpanTransaksiDanUpdateStok(TransaksiDistribusi trx) throws SQLException {
        String sqlInsert = "INSERT INTO transaksi_distribusi ("
                + "id_transaksi, tanggal_kirim, npsn, kode_paket, jumlah_porsi, total_anggaran, status_pengiriman"
                + ") VALUES (?, ?, ?, ?, ?, ?, ?)";
        String sqlUpdateStok = "UPDATE paket_makanan SET stok_porsi = ? WHERE kode_paket = ?";

        try (Connection conn = KoneksiDatabase.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psIns = conn.prepareStatement(sqlInsert);
                 PreparedStatement psUpd = conn.prepareStatement(sqlUpdateStok)) {

                psIns.setString(1, trx.getIdTransaksi());
                psIns.setDate(2, java.sql.Date.valueOf(trx.getTanggalKirim()));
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
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public List<TransaksiDistribusi> getAllTransaksi(
            Map<String, SekolahPenerima> mapSekolah,
            Map<String, PaketMakanan> mapPaket) throws SQLException {

        List<TransaksiDistribusi> list = new ArrayList<>();
        String sql = "SELECT * FROM transaksi_distribusi ORDER BY tanggal_kirim DESC, id_transaksi DESC";

        try (Connection conn = KoneksiDatabase.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                SekolahPenerima s = mapSekolah.get(rs.getString("npsn"));
                PaketMakanan p = mapPaket.get(rs.getString("kode_paket"));
                if (s != null && p != null) {
                    list.add(new TransaksiDistribusi(
                            rs.getString("id_transaksi"),
                            rs.getDate("tanggal_kirim").toLocalDate(),
                            s,
                            p,
                            rs.getInt("jumlah_porsi"),
                            rs.getDouble("total_anggaran"),
                            rs.getString("status_pengiriman")
                    ));
                }
            }
        }
        return list;
    }
}