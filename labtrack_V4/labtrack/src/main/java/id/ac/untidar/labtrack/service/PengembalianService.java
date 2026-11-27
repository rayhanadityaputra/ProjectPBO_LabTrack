package id.ac.untidar.labtrack.service;

import id.ac.untidar.labtrack.model.*;
import id.ac.untidar.labtrack.notification.Notifikasi;
import id.ac.untidar.labtrack.repository.BarangRepository;
import id.ac.untidar.labtrack.repository.TransaksiRepository;
import java.time.LocalDate;

public class PengembalianService {
    private final TransaksiRepository transaksiRepo;
    private final BarangRepository barangRepo;
    private final Notifikasi notif;
    private final HitungDenda dendaTerlambat;
    private final HitungDenda dendaKerusakan;

    // Constructor Injection (DIP) sesuai Rancangan v2
    public PengembalianService(TransaksiRepository transaksiRepo, BarangRepository barangRepo,
                               Notifikasi notif, HitungDenda dendaTerlambat, HitungDenda dendaKerusakan) {
        this.transaksiRepo = transaksiRepo;
        this.barangRepo = barangRepo;
        this.notif = notif;
        this.dendaTerlambat = dendaTerlambat;
        this.dendaKerusakan = dendaKerusakan;
    }

    public double prosesPengembalian(String idTx, LocalDate tglKembaliAktual, PengembalianLab.Kondisi kondisi) {
        TransaksiPeminjaman tx = transaksiRepo.cariById(idTx);
        if (tx == null || tx.getStatus() != TransaksiPeminjaman.Status.DISETUJUI) {
            System.out.println("[GAGAL] Transaksi tidak valid atau belum berstatus DISETUJUI.");
            return 0.0;
        }

        PengembalianLab pengembalian = new PengembalianLab("RET-" + idTx, tx, tglKembaliAktual, kondisi);
        tx.setPengembalian(pengembalian);
        if (kondisi == PengembalianLab.Kondisi.HILANG) {
            tx.setStatus(TransaksiPeminjaman.Status.HILANG);
        } else {
            tx.setStatus(TransaksiPeminjaman.Status.SELESAI);
        }
        
        int hariTerlambat = pengembalian.hitungHariTerlambat();
        double totalDenda = dendaTerlambat.hitungDenda(hariTerlambat, 0);

       for (ItemPeminjaman item : tx.getItems()) {
            BarangLab b = barangRepo.cariByKode(item.getBarang().getKodeBarang());
            if (!b.perluDikembalikan()) continue; // Konsumabel menjadi milik peminjam, stok tidak dikembalikan

            double nilaiItem = b.getHargaEstimasi() * item.getJumlah();
            if (kondisi == PengembalianLab.Kondisi.RUSAK_RINGAN) {
                totalDenda += dendaKerusakan.hitungDenda(0, nilaiItem) * 0.5;
                b.tambahStok(item.getJumlah());
                barangRepo.update(b);
            } else if (kondisi == PengembalianLab.Kondisi.RUSAK_BERAT || kondisi == PengembalianLab.Kondisi.HILANG) {
                totalDenda += dendaKerusakan.hitungDenda(0, nilaiItem);
            } else {
                b.tambahStok(item.getJumlah());
                barangRepo.update(b);
            }
        }
        
        pengembalian.setTotalDenda(totalDenda);
        transaksiRepo.update(tx);
        notif.kirimPesan(tx.getPeminjam().getEmail(),
                "Pengembalian " + idTx + " selesai (Terlambat: " + hariTerlambat + " hari). Total Denda: Rp " + String.format("%,.2f", totalDenda));
        return totalDenda;
    }
}