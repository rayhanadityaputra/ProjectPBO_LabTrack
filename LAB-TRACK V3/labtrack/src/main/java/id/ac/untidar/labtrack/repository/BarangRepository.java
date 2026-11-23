package id.ac.untidar.labtrack.repository;

import id.ac.untidar.labtrack.model.BarangLab;
import java.util.List;

public interface BarangRepository {
    void simpan(BarangLab barang);
    BarangLab cariByKode(String kode);
    List<BarangLab> cariSemua();
    void update(BarangLab barang);
    boolean hapus(String kode);
}