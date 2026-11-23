package id.ac.untidar.labtrack.model;

public class DendaTerlambat implements HitungDenda {
    private final double tarifHarian;

    public DendaTerlambat(double tarifHarian) {
        if (tarifHarian < 0) throw new IllegalArgumentException("Tarif tidak valid!");
        this.tarifHarian = tarifHarian;
    }

    @Override
    public double hitungDenda(int hariTerlambat, double nilaiBarang) {
        return Math.max(0, hariTerlambat) * tarifHarian;
    }
}