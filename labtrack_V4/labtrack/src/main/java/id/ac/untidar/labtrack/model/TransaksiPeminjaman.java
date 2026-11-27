package id.ac.untidar.labtrack.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class TransaksiPeminjaman {
    public enum Status { DIAJUKAN, DISETUJUI, DITOLAK, DIPINJAM, SELESAI, DIBATALKAN, HILANG }

    private final String idTransaksi;
    private final LocalDate tanggalPinjam;
    private final LocalDate batasKembali;
    private final Pengguna peminjam;
    private final List<ItemPeminjaman> items = new ArrayList<>();
    private Status status;
    private PengembalianLab pengembalian;

    public TransaksiPeminjaman(String idTransaksi, Pengguna peminjam, LocalDate tanggalPinjam, LocalDate batasKembali) {
        if (idTransaksi == null || peminjam == null || tanggalPinjam == null || batasKembali == null || batasKembali.isBefore(tanggalPinjam)) {
            throw new IllegalArgumentException("Data transaksi tidak valid!");
        }
        this.idTransaksi = idTransaksi;
        this.peminjam = peminjam;
        this.tanggalPinjam = tanggalPinjam;
        this.batasKembali = batasKembali;
        this.status = Status.DIAJUKAN;
    }

    public void tambahItem(BarangLab barang, int jumlah) {
        if (status != Status.DIAJUKAN) {
            throw new IllegalStateException("Transaksi tidak dapat diubah karena status bukan DIAJUKAN!");
        }
        items.add(new ItemPeminjaman(barang, jumlah));
    }

    public String getIdTransaksi() { return idTransaksi; }
    public LocalDate getTanggalPinjam() { return tanggalPinjam; }
    public LocalDate getBatasKembali() { return batasKembali; }
    public Pengguna getPeminjam() { return peminjam; }
    public List<ItemPeminjaman> getItems() { return Collections.unmodifiableList(items); }
    public Status getStatus() { return status; }
    public PengembalianLab getPengembalian() { return pengembalian; }

    public void setStatus(Status status) { this.status = Objects.requireNonNull(status); }
    public void setPengembalian(PengembalianLab pengembalian) { this.pengembalian = pengembalian; }

    public int totalItem() {
        return items.stream().mapToInt(ItemPeminjaman::getJumlah).sum();
    }
}