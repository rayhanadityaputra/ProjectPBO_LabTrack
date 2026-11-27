package id.ac.untidar.labtrack.repository;

import id.ac.untidar.labtrack.model.TransaksiPeminjaman;
import java.util.List;

public interface TransaksiRepository {
    void simpan(TransaksiPeminjaman transaksi);
    TransaksiPeminjaman cariById(String id);
    List<TransaksiPeminjaman> cariSemua();
    void update(TransaksiPeminjaman transaksi);
}