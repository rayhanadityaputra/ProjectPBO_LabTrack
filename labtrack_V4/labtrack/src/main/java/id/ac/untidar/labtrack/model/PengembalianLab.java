package id.ac.untidar.labtrack.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class PengembalianLab {
    public enum Kondisi { BAIK, RUSAK_RINGAN, RUSAK_BERAT, HILANG }

    private final String idPengembalian;
    private final TransaksiPeminjaman transaksi;
    private final LocalDate tanggalAktual;
    private final Kondisi kondisi;
    private double totalDenda;

    public PengembalianLab(String idPengembalian, TransaksiPeminjaman transaksi, LocalDate tanggalAktual, Kondisi kondisi) {
        this.idPengembalian = idPengembalian;
        this.transaksi = transaksi;
        this.tanggalAktual = tanggalAktual;
        this.kondisi = kondisi;
    }

    public int hitungHariTerlambat() {
        return (int) Math.max(0, ChronoUnit.DAYS.between(transaksi.getBatasKembali(), tanggalAktual));
    }

    public String getIdPengembalian() { return idPengembalian; }
    public TransaksiPeminjaman getTransaksi() { return transaksi; }
    public LocalDate getTanggalAktual() { return tanggalAktual; }
    public Kondisi getKondisi() { return kondisi; }

    public double getTotalDenda() { return totalDenda; }
    public void setTotalDenda(double totalDenda) { this.totalDenda = totalDenda; }
}