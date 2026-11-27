package id.ac.untidar.labtrack.ui;

import id.ac.untidar.labtrack.model.*;
import id.ac.untidar.labtrack.notification.*;
import id.ac.untidar.labtrack.repository.*;
import id.ac.untidar.labtrack.repository.memory.*;
import id.ac.untidar.labtrack.service.*;
import java.time.LocalDate;
import java.util.Scanner;

public class App {
    public static void main(String[] args) {
        try (Scanner input = new Scanner(System.in)) {
            BarangRepository barangRepo = new MemoryBarangRepository();
            TransaksiRepository transaksiRepo = new MemoryTransaksiRepository();
            Notifikasi notif = new NotifikasiEmail();
            HitungDenda dendaTelat = new DendaTerlambat(5000.0);
            HitungDenda dendaRusak = new DendaKerusakan(1.0);
            
            PeminjamanService peminjamanService = new PeminjamanService(transaksiRepo, barangRepo, notif);
            PengembalianService pengembalianService = new PengembalianService(transaksiRepo, barangRepo, notif, dendaTelat, dendaRusak);
            InventarisService inventarisService = new InventarisService(barangRepo);
            LaporanService laporanService = new LaporanService(transaksiRepo);
            
            BarangLab router = new BarangElektronik("ELK-001", "Router MikroTik RB750", 5, "Rak A-1", 750000.0, true, "TERKALIBRASI");
            BarangLab oscilloscope = new BarangElektronik("ELK-002", "Oscilloscope Digital 100MHz", 3, "Rak A-2", 4500000.0, true, "TERKALIBRASI");
            BarangLab multimeter = new BarangElektronik("ELK-003", "Multimeter Digital Fluke", 6, "Rak A-3", 1200000.0, true, "TERKALIBRASI");
            BarangLab arduino = new BarangElektronik("ELK-004", "Arduino Uno R3 Starter Kit", 10, "Rak A-4", 350000.0, false, "BAIK");
            
            BarangLab kabel = new BarangKonsumabel("KNS-001", "Kabel UTP Cat6 (Meter)", 20, "Rak B-1", 35000.0, "2028-12-31");
            BarangLab konektor = new BarangKonsumabel("KNS-002", "Konektor RJ45 Pack (50 pcs)", 15, "Rak B-2", 45000.0, "2029-06-30");
            BarangLab timah = new BarangKonsumabel("KNS-003", "Timah Solder Roll 0.8mm", 8, "Rak B-3", 65000.0, "2027-10-15");

            inventarisService.tambahBarang(router);
            inventarisService.tambahBarang(oscilloscope);
            inventarisService.tambahBarang(multimeter);
            inventarisService.tambahBarang(arduino);
            inventarisService.tambahBarang(kabel);
            inventarisService.tambahBarang(konektor);
            inventarisService.tambahBarang(timah);
            
            KatalogInventaris katalogJaringan = new KatalogInventaris("Katalog Lab Jaringan & Elektronika");
            katalogJaringan.tambahBarang(router);
            katalogJaringan.tambahBarang(oscilloscope);
            katalogJaringan.tambahBarang(multimeter);
            katalogJaringan.tambahBarang(arduino);
            katalogJaringan.tambahBarang(kabel);
            katalogJaringan.tambahBarang(konektor);
            katalogJaringan.tambahBarang(timah);
            
            Mahasiswa mhs1 = new Mahasiswa("USR-MHS1", "Rayhan Aditya Putra", "rayhan@student.untidar.ac.id", "pass123", "2505060005", "Teknologi Informasi");
            Mahasiswa mhs2 = new Mahasiswa("USR-MHS2", "Nabila Putri Maharani", "nabila@student.untidar.ac.id", "pass123", "2505060012", "Teknologi Informasi");
            Dosen dsn1 = new Dosen("USR-DSN1", "Dr. Budi Santoso, M.Kom.", "budi@untidar.ac.id", "dosen123", "0612088501", "Teknik Elektro");
            AdminLab adm1 = new AdminLab("USR-ADM1", "Siti Aminah, S.T.", "admin@untidar.ac.id", "admin123", "199004122019032001", "Kepala Laboratorium");

            TransaksiPeminjaman txDummy1 = new TransaksiPeminjaman("TRX-001", mhs2, LocalDate.now(), LocalDate.now().plusDays(7));
            txDummy1.tambahItem(oscilloscope, 1);
            peminjamanService.ajukanPeminjaman(txDummy1);

            TransaksiPeminjaman txDummy2 = new TransaksiPeminjaman("TRX-002", dsn1, LocalDate.now().minusDays(2), LocalDate.now().plusDays(12));
            txDummy2.tambahItem(multimeter, 2);
            peminjamanService.ajukanPeminjaman(txDummy2);
            peminjamanService.approvePeminjaman("TRX-002");

            System.out.println("\n[INFO] Data dummy berhasil dimuat! Login aktif: " + mhs1.getNama() + " | Admin: " + adm1.getNama());
            
            double akumulasiDenda = 0.0;
            int pilihan;
            
            do {
                System.out.println("\n=== MENU LAB-TRACK ===");
                System.out.println("1. Lihat Katalog Barang");
                System.out.println("2. Ajukan Peminjaman");
                System.out.println("3. Approve Peminjaman (Admin)");
                System.out.println("4. Proses Pengembalian (Admin)");
                System.out.println("5. Batalkan Peminjaman");
                System.out.println("6. Cetak Laporan Bulanan");
                System.out.println("7. Kurangi Stok Barang (Admin)");
                System.out.println("8. Hapus Barang dari Katalog (Admin)");
                System.out.println("0. Keluar");
                System.out.print("Pilih menu: ");
                pilihan = input.nextInt();
                input.nextLine();
                
                switch (pilihan) {
                    case 1 -> inventarisService.tampilkanKatalog();
                        
                    case 2 -> {
                        System.out.print("Masukkan ID Transaksi (misal TRX-003): ");
                        String idTx = input.nextLine();
                        System.out.print("Masukkan Kode Barang (misal ELK-001): ");
                        String kode = input.nextLine();
                        System.out.print("Jumlah pinjam: ");
                        int qty = input.nextInt();
                        input.nextLine();
                        
                        BarangLab barangDipilih = barangRepo.cariByKode(kode);
                        if (barangDipilih != null) {
                            TransaksiPeminjaman tx = new TransaksiPeminjaman(idTx, mhs1, LocalDate.now(), LocalDate.now().plusDays(7));
                            tx.tambahItem(barangDipilih, qty);
                            peminjamanService.ajukanPeminjaman(tx);
                        } else {
                            System.out.println("[GAGAL] Kode barang tidak ditemukan!");
                        }
                    }
                        
                    case 3 -> {
                        System.out.print("Masukkan ID Transaksi yang di-approve (contoh TRX-001): ");
                        String idApprove = input.nextLine();
                        if (!peminjamanService.approvePeminjaman(idApprove)) {
                            System.out.println("[GAGAL] ID Transaksi tidak ditemukan atau bukan DIAJUKAN.");
                        }
                    }
                        
                    case 4 -> {
                        System.out.print("Masukkan ID Transaksi yang dikembalikan (contoh TRX-002): ");
                        String idKembali = input.nextLine();
                        System.out.print("Jumlah hari terlambat (0 jika tepat waktu): ");
                        int telat = input.nextInt();
                        input.nextLine();
                        System.out.print("Kondisi barang (BAIK / RUSAK_RINGAN / RUSAK_BERAT / HILANG): ");
                        String kondisiInput = input.nextLine().toUpperCase();
                        
                        try {
                            PengembalianLab.Kondisi kondisi = PengembalianLab.Kondisi.valueOf(kondisiInput);
                            LocalDate tglAktual = LocalDate.now().plusDays(7 + telat);
                            akumulasiDenda += pengembalianService.prosesPengembalian(idKembali, tglAktual, kondisi);
                        } catch (IllegalArgumentException e) {
                            System.out.println("[GAGAL] Kondisi barang tidak valid!");
                        }
                    }
                        
                    case 5 -> {
                        System.out.print("Masukkan ID Transaksi yang dibatalkan (contoh TRX-001): ");
                        String idBatal = input.nextLine();
                        if (!peminjamanService.batalkanPeminjaman(idBatal)) {
                            System.out.println("[GAGAL] Transaksi tidak dapat dibatalkan.");
                        }
                    }
                        
                    case 6 -> laporanService.cetakLaporanBulanan("November 2026", akumulasiDenda);

                    case 7 -> {
                        System.out.print("Masukkan Kode Barang (misal KNS-001): ");
                        String kodeKurang = input.nextLine();
                        System.out.print("Jumlah stok yang dikurangi: ");
                        int qtyKurang = input.nextInt();
                        input.nextLine();
                        try {
                            inventarisService.kurangiStokBarang(kodeKurang, qtyKurang);
                        } catch (Exception e) {
                            System.out.println("[GAGAL] " + e.getMessage());
                        }
                    }

                    case 8 -> {
                        System.out.print("Masukkan Kode Barang yang akan dihapus: ");
                        String kodeHapus = input.nextLine();
                        BarangLab target = barangRepo.cariByKode(kodeHapus);
                        if (target != null) {
                            katalogJaringan.hapusBarang(target);
                        }
                        if (!inventarisService.hapusBarang(kodeHapus)) {
                            System.out.println("[GAGAL] Kode barang tidak ditemukan!");
                        }
                    }
                        
                    case 0 -> System.out.println("Keluar dari sistem...");
                        
                    default -> System.out.println("Menu tidak valid!");
                }
            } while (pilihan != 0);
        }
    }
}