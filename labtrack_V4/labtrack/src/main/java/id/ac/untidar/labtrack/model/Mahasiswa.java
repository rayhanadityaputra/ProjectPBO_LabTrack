package id.ac.untidar.labtrack.model;

public class Mahasiswa extends Pengguna implements AksiPeminjam {
    private final String nim;
    private final String programStudi;

    public Mahasiswa(String idUser, String nama, String email, String passwordHash, String nim, String programStudi) {
        super(idUser, nama, email, passwordHash);
        this.nim = nim;
        this.programStudi = programStudi;
    }

    public String getNim() { return nim; }
    public String getProgramStudi() { return programStudi; }
    public int batasItem() { return 3; }
    public int batasHari() { return 7; }

    @Override
    public String getRole() { return "MAHASISWA"; }

    @Override
    public void lihatKatalog() {
        System.out.println("Mahasiswa " + getNama() + " melihat katalog alat lab.");
    }

    @Override
    public void ajukanPeminjaman() {
        System.out.println("Mahasiswa " + getNama() + " mengajukan peminjaman alat lab.");
    }
}