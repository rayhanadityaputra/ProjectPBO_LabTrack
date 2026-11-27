package id.ac.untidar.labtrack.notification;

public class NotifikasiKonsol implements Notifikasi {
    @Override
    public void kirimPesan(String penerima, String pesan) {
        System.out.println("[NOTIFIKASI KONSOL -> " + penerima + "]: " + pesan);
    }
}