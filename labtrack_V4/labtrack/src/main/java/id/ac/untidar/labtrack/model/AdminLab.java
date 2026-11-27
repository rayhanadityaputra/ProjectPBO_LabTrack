package id.ac.untidar.labtrack.model;

public class AdminLab extends Pengguna implements AksiAdmin {
    private final String nip;
    private String jabatan;

    public AdminLab(String idUser, String nama, String email, String passwordHash, String nip, String jabatan) {
        super(idUser, nama, email, passwordHash);
        this.nip = nip;
        this.jabatan = jabatan;
    }

    public String getNip() { return nip; }
    public String getJabatan() { return jabatan; }
    public void setJabatan(String jabatan) { this.jabatan = jabatan; }

    @Override
    public String getRole() { return "ADMIN_LAB"; }

    @Override
    public void kelolaBarang() {
        System.out.println("Admin Lab " + getNama() + " mengelola inventaris barang.");
    }

    @Override
    public void approvePeminjaman() {
        System.out.println("Admin Lab " + getNama() + " memverifikasi pengajuan peminjaman.");
    }

    @Override
    public void prosesPengembalian() {
        System.out.println("Admin Lab " + getNama() + " memproses pengembalian fisik barang.");
    }
}