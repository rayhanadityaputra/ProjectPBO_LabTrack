package id.ac.untidar.labtrack.model;

import java.time.LocalDate;

public class LaporanPeminjaman {
    private final String idLaporan;
    private final LocalDate tglCetak;
    private final String periode;

    public LaporanPeminjaman(String idLaporan, String periode) {
        this.idLaporan = idLaporan;
        this.periode = periode;
        this.tglCetak = LocalDate.now();
    }

    public String generateRekap(int totalTransaksi, double totalDenda) {
        return "=== LAPORAN PEMINJAMAN LAB-TRACK [" + periode + "] ===\n" +
               "ID Laporan      : " + idLaporan + "\n" +
               "Tanggal Cetak   : " + tglCetak + "\n" +
               "Total Transaksi : " + totalTransaksi + "\n" +
               "Total Denda     : Rp " + String.format("%,.2f", totalDenda) + "\n" +
               "===================================================";
    }
}