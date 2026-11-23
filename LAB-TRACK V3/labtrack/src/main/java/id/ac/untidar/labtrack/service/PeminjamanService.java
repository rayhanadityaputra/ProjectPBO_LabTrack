package id.ac.untidar.labtrack.service;

import id.ac.untidar.labtrack.model.*;
import id.ac.untidar.labtrack.notification.Notifikasi;
import id.ac.untidar.labtrack.repository.BarangRepository;
import id.ac.untidar.labtrack.repository.TransaksiRepository;
import java.time.temporal.ChronoUnit;

public class PeminjamanService {
    private final TransaksiRepository transaksiRepo;
    private final BarangRepository barangRepo;
    private final Notifikasi notif;

    public PeminjamanService(TransaksiRepository transaksiRepo, BarangRepository barangRepo, Notifikasi notif) {
        this.transaksiRepo = transaksiRepo;
        this.barangRepo = barangRepo;
        this.notif = notif;
    }

    public boolean ajukanPeminjaman(TransaksiPeminjaman tx) {
        if (tx.getItems().isEmpty()) {
            System.out.println("[GAGAL] Item peminjaman belum ditambahkan!");
            return false;
        }

        // Validasi kuota maksimal Mahasiswa (3 item)
        if (tx.getPeminjam() instanceof Mahasiswa mhs) {
            if (tx.totalItem() > mhs.batasItem()) {
                System.out.println("[GAGAL] Mahasiswa maksimal meminjam " + mhs.batasItem() + " item!");
                return false;
            }
        }

        // Validasi durasi maksimal Dosen (30 hari)
        if (tx.getPeminjam() instanceof Dosen dosen) {
            long durasi = ChronoUnit.DAYS.between(tx.getTanggalPinjam(), tx.getBatasKembali());
            if (durasi > dosen.batasHari()) {
                System.out.println("[GAGAL] Dosen maksimal meminjam selama " + dosen.batasHari() + " hari!");
                return false;
            }
        }

        // Validasi ketersediaan stok
        for (ItemPeminjaman item : tx.getItems()) {
            BarangLab b = barangRepo.cariByKode(item.getBarang().getKodeBarang());
            if (b == null || b.getStok() < item.getJumlah()) {
                System.out.println("[GAGAL] Stok barang " + item.getBarang().getNamaBarang() + " tidak mencukupi!");
                return false;
            }
        }

        transaksiRepo.simpan(tx);
        notif.kirimPesan(tx.getPeminjam().getEmail(), "Pengajuan peminjaman " + tx.getIdTransaksi() + " berhasil dibuat.");
        return true;
    }

    public boolean approvePeminjaman(String idTx) {
        TransaksiPeminjaman tx = transaksiRepo.cariById(idTx);
        if (tx != null && tx.getStatus() == TransaksiPeminjaman.Status.DIAJUKAN) {
            for (ItemPeminjaman item : tx.getItems()) {
                BarangLab b = barangRepo.cariByKode(item.getBarang().getKodeBarang());
                b.kurangiStok(item.getJumlah());
                barangRepo.update(b);
            }
            tx.setStatus(TransaksiPeminjaman.Status.DISETUJUI);
            transaksiRepo.update(tx);
            notif.kirimPesan(tx.getPeminjam().getEmail(), "Peminjaman " + idTx + " telah DISETUJUI oleh Admin Lab.");
            return true;
        }
        return false;
    }

    public boolean rejectPeminjaman(String idTx) {
        TransaksiPeminjaman tx = transaksiRepo.cariById(idTx);
        if (tx != null && tx.getStatus() == TransaksiPeminjaman.Status.DIAJUKAN) {
            tx.setStatus(TransaksiPeminjaman.Status.DITOLAK);
            transaksiRepo.update(tx);
            notif.kirimPesan(tx.getPeminjam().getEmail(), "Peminjaman " + idTx + " DITOLAK oleh Admin Lab.");
            return true;
        }
        return false;
    }

    public boolean batalkanPeminjaman(String idTx) {
        TransaksiPeminjaman tx = transaksiRepo.cariById(idTx);
        if (tx != null && tx.getStatus() == TransaksiPeminjaman.Status.DIAJUKAN) {
            tx.setStatus(TransaksiPeminjaman.Status.DIBATALKAN);
            transaksiRepo.update(tx);
            notif.kirimPesan(tx.getPeminjam().getEmail(), "Peminjaman " + idTx + " telah DIBATALKAN.");
            return true;
        }
        return false;
    }
}