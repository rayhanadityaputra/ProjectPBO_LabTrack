package id.ac.untidar.labtrack.model;

public abstract class BarangLab {
    private final String kodeBarang;
    private final String namaBarang;
    private int stok;
    private String lokasi;
    private double hargaEstimasi;

    protected BarangLab(String kodeBarang, String namaBarang, int stok, String lokasi, double hargaEstimasi) {
        if (stok < 0) throw new IllegalArgumentException("Stok tidak boleh negatif!");
        if (hargaEstimasi < 0) throw new IllegalArgumentException("Harga estimasi tidak boleh negatif!");
        this.kodeBarang = kodeBarang;
        this.namaBarang = namaBarang;
        this.stok = stok;
        this.lokasi = lokasi;
        this.hargaEstimasi = hargaEstimasi;
    }

    public String getKodeBarang() { return kodeBarang; }
    public String getNamaBarang() { return namaBarang; }
    public int getStok() { return stok; }
    public String getLokasi() { return lokasi; }
    public double getHargaEstimasi() { return hargaEstimasi; }

    public void setLokasi(String lokasi) { this.lokasi = lokasi; }
    public void setHargaEstimasi(double hargaEstimasi) {
        if (hargaEstimasi < 0) throw new IllegalArgumentException("Harga tidak valid!");
        this.hargaEstimasi = hargaEstimasi;
    }

    public void tambahStok(int qty) {
        if (qty <= 0) throw new IllegalArgumentException("Jumlah penambahan stok harus positif!");
        this.stok += qty;
    }

    public void kurangiStok(int qty) {
        if (qty <= 0 || qty > this.stok) {
            throw new IllegalStateException("Stok barang '" + namaBarang + "' tidak mencukupi!");
        }
        this.stok -= qty;
    }
    public boolean perluDikembalikan() { return true; }
    public abstract String getKategori();
}