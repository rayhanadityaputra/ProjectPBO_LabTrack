package id.ac.untidar.labtrack.repository.memory;

import id.ac.untidar.labtrack.model.TransaksiPeminjaman;
import id.ac.untidar.labtrack.repository.TransaksiRepository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MemoryTransaksiRepository implements TransaksiRepository {
    private final Map<String, TransaksiPeminjaman> dbTransaksi = new HashMap<>();

    @Override
    public void simpan(TransaksiPeminjaman transaksi) { dbTransaksi.put(transaksi.getIdTransaksi(), transaksi); }

    @Override
    public TransaksiPeminjaman cariById(String id) { return dbTransaksi.get(id); }

    @Override
    public List<TransaksiPeminjaman> cariSemua() { return new ArrayList<>(dbTransaksi.values()); }

    @Override
    public void update(TransaksiPeminjaman transaksi) { dbTransaksi.put(transaksi.getIdTransaksi(), transaksi); }
}