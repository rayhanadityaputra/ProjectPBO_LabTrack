package id.ac.untidar.labtrack.model;

public class DendaKerusakan implements HitungDenda {
    private final double persentase;

    public DendaKerusakan(double persentase) {
        if (persentase < 0 || persentase > 1) throw new IllegalArgumentException("Persentase harus 0..1!");
        this.persentase = persentase;
    }

    @Override
    public double hitungDenda(int hariTerlambat, double nilaiBarang) {
        return nilaiBarang * persentase;
    }
}