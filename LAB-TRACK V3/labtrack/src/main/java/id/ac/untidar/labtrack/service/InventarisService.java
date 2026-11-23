package id.ac.untidar.labtrack.service;

import id.ac.untidar.labtrack.model.BarangLab;
import id.ac.untidar.labtrack.repository.BarangRepository;

public class InventarisService {
    private final BarangRepository barangRepo;

    public InventarisService(BarangRepository barangRepo) {
        this.barangRepo = barangRepo;
    }

    public void tambahBarang(BarangLab b) {
        barangRepo.simpan(b);
        System.out.println("[INVENTARIS] Barang baru berhasil ditambahkan: " + b.getNamaBarang());
    }

    public void tampilkanKatalog() {
        System.out.println("\n---------------- KATALOG INVENTARIS ALAT LAB ----------------");
        for (BarangLab b : barangRepo.cariSemua()) {
            System.out.printf("[%s] %-22s | Kategori: %-10s | Stok: %-3d | Lokasi: %s\n",
                    b.getKodeBarang(), b.getNamaBarang(), b.getKategori(), b.getStok(), b.getLokasi());
        }
        System.out.println("-------------------------------------------------------------");
    }
}