package id.ac.untidar.labtrack.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class KatalogInventaris {
    private final String namaKatalog;
    private final List<BarangLab> daftarBarang;

    public KatalogInventaris(String namaKatalog) {
        this.namaKatalog = namaKatalog;
        this.daftarBarang = new ArrayList<>();
    }

    public void tambahBarang(BarangLab barang) {
        if (barang != null && !daftarBarang.contains(barang)) {
            daftarBarang.add(barang);
        }
    }

    public void hapusBarang(BarangLab barang) {
        daftarBarang.remove(barang);
    }

    public String getNamaKatalog() { return namaKatalog; }
    public List<BarangLab> getDaftarBarang() { return Collections.unmodifiableList(daftarBarang); }
}