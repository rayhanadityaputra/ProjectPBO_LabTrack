package id.ac.untidar.labtrack.model;

public class BarangElektronik extends BarangLab {
    private final boolean perluKalibrasi;
    private String statusKalibrasi;

    public BarangElektronik(String kodeBarang, String namaBarang, int stok, String lokasi, double hargaEstimasi, boolean perluKalibrasi, String statusKalibrasi) {
        super(kodeBarang, namaBarang, stok, lokasi, hargaEstimasi);
        this.perluKalibrasi = perluKalibrasi;
        this.statusKalibrasi = statusKalibrasi;
    }

    public boolean isPerluKalibrasi() { return perluKalibrasi; }
    public String getStatusKalibrasi() { return statusKalibrasi; }
    public void setStatusKalibrasi(String statusKalibrasi) { this.statusKalibrasi = statusKalibrasi; }

    @Override
    public String getKategori() { return "ELEKTRONIK"; }
}