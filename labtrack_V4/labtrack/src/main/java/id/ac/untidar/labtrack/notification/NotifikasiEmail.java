package id.ac.untidar.labtrack.notification;

public class NotifikasiEmail implements Notifikasi {
    @Override
    public void kirimPesan(String penerima, String pesan) {
        System.out.println("[SENDING EMAIL -> " + penerima + "]: " + pesan);
    }
}