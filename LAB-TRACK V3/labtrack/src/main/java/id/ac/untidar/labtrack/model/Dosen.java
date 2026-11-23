package id.ac.untidar.labtrack.model;

public class Dosen extends Pengguna implements AksiPeminjam {
    private final String nidn;
    private final String departemen;

    public Dosen(String idUser, String nama, String email, String passwordHash, String nidn, String departemen) {
        super(idUser, nama, email, passwordHash);
        this.nidn = nidn;
        this.departemen = departemen;
    }

    public String getNidn() { return nidn; }
    public String getDepartemen() { return departemen; }
    public int batasHari() { return 30; }

    @Override
    public String getRole() { return "DOSEN"; }

    @Override
    public void lihatKatalog() {
        System.out.println("Dosen " + getNama() + " melihat katalog alat riset.");
    }

    @Override
    public void ajukanPeminjaman() {
        System.out.println("Dosen " + getNama() + " mengajukan peminjaman alat riset prioritas.");
    }
}