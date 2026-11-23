package id.ac.untidar.labtrack.repository.memory;

import id.ac.untidar.labtrack.model.BarangLab;
import id.ac.untidar.labtrack.repository.BarangRepository;
import id.ac.untidar.labtrack.repository.BarangRepository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MemoryBarangRepository implements BarangRepository {
    private final Map<String, BarangLab> dbBarang = new HashMap<>();

    @Override
    public void simpan(BarangLab barang) { dbBarang.put(barang.getKodeBarang(), barang); }

    @Override
    public BarangLab cariByKode(String kode) { return dbBarang.get(kode); }

    @Override
    public List<BarangLab> cariSemua() { return new ArrayList<>(dbBarang.values()); }

    @Override
    public void update(BarangLab barang) { dbBarang.put(barang.getKodeBarang(), barang); }

    @Override
    public boolean hapus(String kode) { return dbBarang.remove(kode) != null; }
}