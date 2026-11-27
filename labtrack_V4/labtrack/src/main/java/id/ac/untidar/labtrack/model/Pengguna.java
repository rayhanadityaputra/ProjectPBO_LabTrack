package id.ac.untidar.labtrack.model;

public abstract class Pengguna {
    private final String idUser;
    private String nama;
    private String email;
    private String passwordHash;

    protected Pengguna(String idUser, String nama, String email, String passwordHash) {
        this.idUser = idUser;
        this.nama = nama;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public String getIdUser() { return idUser; }
    public String getNama() { return nama; }
    public String getEmail() { return email; }

    public void setNama(String nama) { this.nama = nama; }
    public void setEmail(String email) { this.email = email; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public boolean loginValid(String hashMasuk) {
        return passwordHash != null && passwordHash.equals(hashMasuk);
    }

    public abstract String getRole();
}