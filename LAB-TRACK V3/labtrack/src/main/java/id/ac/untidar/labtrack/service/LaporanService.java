package id.ac.untidar.labtrack.service;

import id.ac.untidar.labtrack.model.LaporanPeminjaman;
import id.ac.untidar.labtrack.model.TransaksiPeminjaman;
import id.ac.untidar.labtrack.repository.TransaksiRepository;
import java.util.List;

public class LaporanService {
    private final TransaksiRepository transaksiRepo;

    public LaporanService(TransaksiRepository transaksiRepo) {
        this.transaksiRepo = transaksiRepo;
    }

    public void cetakLaporanBulanan(String periode, double totalPendapatanDenda) {
        List<TransaksiPeminjaman> daftar = transaksiRepo.cariSemua();
        LaporanPeminjaman lap = new LaporanPeminjaman("LAP-" + System.currentTimeMillis(), periode);
        System.out.println("\n" + lap.generateRekap(daftar.size(), totalPendapatanDenda));
    }
}