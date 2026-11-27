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
        if (tx.getIdTransaksi() == null || tx.getIdTransaksi().isBlank()
                || transaksiRepo.cariById(tx.getIdTransaksi()) != null) {
            System.out.println("[GAGAL] ID Transaksi kosong atau sudah digunakan!");
            return false;
        }
        
        if (tx.getItems().isEmpty()) {
            System.out.println("[GAGAL] Item peminjaman belum ditambahkan!");
            return false;
        }

        // Cek apakah transaksi mengandung barang yang wajib dikembalikan (non-konsumabel)
        boolean adaBarangWajibKembali = tx.getItems().stream()
                .anyMatch(item -> item.getBarang().perluDikembalikan());

        // Validasi kuota maksimal (3 item) dan durasi maksimal (7 hari) Mahasiswa
        if (tx.getPeminjam() instanceof Mahasiswa mhs) {
            if (tx.totalItem() > mhs.batasItem()) {
                System.out.println("[GAGAL] Mahasiswa maksimal meminjam " + mhs.batasItem() + " item!");
                return false;
            }
            if (adaBarangWajibKembali) {
                long durasi = ChronoUnit.DAYS.between(tx.getTanggalPinjam(), tx.getBatasKembali());
                if (durasi < 1 || durasi > mhs.batasHari()) {
                    System.out.println("[GAGAL] Barang non-konsumabel mahasiswa maksimal " + mhs.batasHari() + " hari!");
                    return false;
                }
            }
        }

        // Validasi durasi maksimal Dosen (30 hari) khusus barang non-konsumabel
        if (tx.getPeminjam() instanceof Dosen dosen && adaBarangWajibKembali) {
            long durasi = ChronoUnit.DAYS.between(tx.getTanggalPinjam(), tx.getBatasKembali());
            if (durasi < 1 || durasi > dosen.batasHari()) {
                System.out.println("[GAGAL] Barang non-konsumabel dosen maksimal " + dosen.batasHari() + " hari!");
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

            // Jika seluruh item konsumabel (habis pakai), status langsung SELESAI tanpa wajib pengembalian
            boolean semuaKonsumabel = tx.getItems().stream()
                    .noneMatch(item -> item.getBarang().perluDikembalikan());

            if (semuaKonsumabel) {
                tx.setStatus(TransaksiPeminjaman.Status.SELESAI);
                transaksiRepo.update(tx);
                notif.kirimPesan(tx.getPeminjam().getEmail(),
                        "Pengambilan barang konsumabel " + idTx + " DISETUJUI & SELESAI (menjadi milik peminjam).");
            } else {
                tx.setStatus(TransaksiPeminjaman.Status.DISETUJUI);
                transaksiRepo.update(tx);
                notif.kirimPesan(tx.getPeminjam().getEmail(),
                        "Peminjaman " + idTx + " telah DISETUJUI oleh Admin Lab.");
            }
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