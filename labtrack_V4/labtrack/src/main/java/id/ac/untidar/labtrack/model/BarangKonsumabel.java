package id.ac.untidar.labtrack.model;

public class BarangKonsumabel extends BarangLab {
    private final String tanggalKedaluwarsa;

    public BarangKonsumabel(String kodeBarang, String namaBarang, int stok, String lokasi, double hargaEstimasi, String tanggalKedaluwarsa) {
        super(kodeBarang, namaBarang, stok, lokasi, hargaEstimasi);
        this.tanggalKedaluwarsa = tanggalKedaluwarsa;
    }

    public String getTanggalKedaluwarsa() { return tanggalKedaluwarsa; }

    @Override
    public boolean perluDikembalikan() { return false; }

    @Override
    public String getKategori() { return "KONSUMABEL"; }
}