package controller;

import dao.SimbarDAO;
import exception.MbgException;
import model.*;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class SimbarController {
    private final SimbarDAO dao = new SimbarDAO();

    public List<PaketMakanan> muatDaftarPaket() throws SQLException {
        return dao.getAllPaket();
    }

    public List<SekolahPenerima> muatDaftarSekolah() throws SQLException {
        return dao.getAllSekolah();
    }

    public List<TransaksiDistribusi> muatRiwayatTransaksi() throws SQLException {
        return dao.getAllTransaksi(dao.getAllSekolah(), dao.getAllPaket());
    }

    public TransaksiDistribusi prosesDistribusi(String idTrx, SekolahPenerima sekolah, PaketMakanan paket, int jumlahPorsi) 
            throws MbgException, SQLException {
        if (idTrx == null || idTrx.trim().isEmpty()) {
            throw new MbgException("ID Transaksi wajib diisi!");
        }
        TransaksiDistribusi trx = new TransaksiDistribusi(idTrx.trim(), LocalDate.now(), sekolah, paket, jumlahPorsi);
        dao.simpanTransaksiDanUpdateStok(trx);
        return trx;
    }

    public void eksporKeCsv(List<? extends DapatDiekspor> dataList, String namaFile) throws IOException, MbgException {
        if (dataList == null || dataList.isEmpty()) {
            throw new MbgException("Tidak ada data untuk diekspor!");
        }
        try (PrintWriter pw = new PrintWriter(new FileWriter(namaFile))) {
            pw.println(dataList.get(0).getHeaderCsv());
            for (DapatDiekspor item : dataList) {
                pw.println(item.formatKeBarisCsv());
            }
        }
    }
}