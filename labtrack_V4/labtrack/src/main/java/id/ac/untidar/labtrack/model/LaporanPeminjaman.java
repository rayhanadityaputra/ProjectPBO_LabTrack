package id.ac.untidar.labtrack.model;

import java.time.LocalDate;
import java.util.List;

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

    public String generateRekapLengkap(List<TransaksiPeminjaman> daftarTx, List<BarangLab> daftarBarang, double totalDenda) {
        long jmlDiajukan = daftarTx.stream().filter(t -> t.getStatus() == TransaksiPeminjaman.Status.DIAJUKAN).count();
        long jmlDisetujui = daftarTx.stream().filter(t -> t.getStatus() == TransaksiPeminjaman.Status.DISETUJUI).count();
        long jmlSelesai = daftarTx.stream().filter(t -> t.getStatus() == TransaksiPeminjaman.Status.SELESAI).count();
        long jmlHilang = daftarTx.stream().filter(t -> t.getStatus() == TransaksiPeminjaman.Status.HILANG).count();
        long jmlDitolak = daftarTx.stream().filter(t -> t.getStatus() == TransaksiPeminjaman.Status.DITOLAK).count();
        long jmlBatal = daftarTx.stream().filter(t -> t.getStatus() == TransaksiPeminjaman.Status.DIBATALKAN).count();

        StringBuilder sb = new StringBuilder();
        sb.append("================================================================================\n");
        sb.append("                  LAPORAN PEMINJAMAN & INVENTARIS LAB-TRACK             \n");
        sb.append("================================================================================\n");
        sb.append("ID Laporan      : ").append(idLaporan).append("\n");
        sb.append("Periode         : ").append(periode).append("\n");
        sb.append("Tanggal Cetak   : ").append(tglCetak).append("\n");
        sb.append("Total Transaksi : ").append(daftarTx.size()).append(" Transaksi\n");
        sb.append("Akumulasi Denda : Rp ").append(String.format("%,.2f", totalDenda)).append("\n");
        sb.append("--------------------------------------------------------------------------------\n");
        sb.append(String.format("RINGKASAN STATUS: Diajukan: %d | Dipinjam: %d | Selesai: %d | Hilang: %d | Ditolak/Batal: %d\n",
                jmlDiajukan, jmlDisetujui, jmlSelesai, jmlHilang, (jmlDitolak + jmlBatal)));
        sb.append("================================================================================\n\n");

        sb.append("[A] RINCIAN TRANSAKSI PEMINJAMAN & PENGEMBALIAN\n");
        sb.append("--------------------------------------------------------------------------------\n");
        if (daftarTx.isEmpty()) {
            sb.append("Belum ada data transaksi peminjaman.\n");
        } else {
            for (TransaksiPeminjaman tx : daftarTx) {
                String namaBarang = tx.getItems().isEmpty() ? "-" : tx.getItems().get(0).getBarang().getNamaBarang();
                int qty = tx.totalItem();
                String infoKembali = "-";
                if (tx.getPengembalian() != null) {
                    PengembalianLab ret = tx.getPengembalian();
                    infoKembali = "Kondisi: " + ret.getKondisi() + " | Telat: " + ret.hitungHariTerlambat() + " hari";
                }
                sb.append(String.format("• %-8s | %-20s (%-9s) | %-24s (%d unit)\n",
                        tx.getIdTransaksi(),
                        tx.getPeminjam().getNama(),
                        tx.getPeminjam().getRole(),
                        namaBarang,
                        qty));
                sb.append(String.format("           Tgl Pinjam: %s | Status: %-10s | %s\n",
                        tx.getTanggalPinjam(),
                        tx.getStatus(),
                        infoKembali));
            }
        }

        sb.append("\n[B] KONDISI STOK INVENTARIS TERKINI\n");
        sb.append("--------------------------------------------------------------------------------\n");
        int totalUnit = 0;
        for (BarangLab b : daftarBarang) {
            totalUnit += b.getStok();
            sb.append(String.format("• %-8s | %-28s | %-10s | Stok: %2d unit | Lokasi: %s\n",
                    b.getKodeBarang(), b.getNamaBarang(), b.getKategori(), b.getStok(), b.getLokasi()));
        }
        sb.append("--------------------------------------------------------------------------------\n");
        sb.append("Total Jenis Alat: ").append(daftarBarang.size()).append(" Item | Total Unit Tersedia: ").append(totalUnit).append(" Unit\n");
        sb.append("================================================================================");

        return sb.toString();
    }
}