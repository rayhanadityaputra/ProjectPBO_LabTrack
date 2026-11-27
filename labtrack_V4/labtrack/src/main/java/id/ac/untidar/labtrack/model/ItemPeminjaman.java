package id.ac.untidar.labtrack.model;

public class ItemPeminjaman {
    private final BarangLab barang;
    private final int jumlah;

    public ItemPeminjaman(BarangLab barang, int jumlah) {
        if (barang == null || jumlah <= 0) {
            throw new IllegalArgumentException("Item peminjaman tidak valid!");
        }
        this.barang = barang;
        this.jumlah = jumlah;
    }

    public BarangLab getBarang() { return barang; }
    public int getJumlah() { return jumlah; }
    public int subtotal() { return jumlah; }
}