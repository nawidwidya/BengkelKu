package bengkel.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Header transaksi servis. Pelanggan dan Petugas berupa aggregation/association,
 * sedangkan DetailServis adalah composition (dibuat dan dimiliki oleh Servis).
 */
public class Servis {

    public enum Status { PROSES, SELESAI, BATAL }

    private String no;
    private LocalDate tanggal;
    private LocalDate tglSelesai;
    private Pelanggan pelanggan;
    private Petugas petugas;
    private String noPolisi;
    private String keluhan;
    private Status status = Status.PROSES;
    private final List<DetailServis> details = new ArrayList<>();

    public Servis() {
    }

    public String getNo() {
        return no;
    }

    public void setNo(String no) {
        this.no = no;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        this.tanggal = tanggal;
    }

    public LocalDate getTglSelesai() {
        return tglSelesai;
    }

    public void setTglSelesai(LocalDate tglSelesai) {
        this.tglSelesai = tglSelesai;
    }

    public Pelanggan getPelanggan() {
        return pelanggan;
    }

    public void setPelanggan(Pelanggan pelanggan) {
        if (pelanggan == null) {
            throw new IllegalArgumentException("Pelanggan wajib dipilih.");
        }
        this.pelanggan = pelanggan;
    }

    public Petugas getPetugas() {
        return petugas;
    }

    public void setPetugas(Petugas petugas) {
        this.petugas = petugas;
    }

    public String getNoPolisi() {
        return noPolisi;
    }

    public void setNoPolisi(String noPolisi) {
        String nilai = noPolisi == null ? "" : noPolisi.trim().toUpperCase().replaceAll("\\s+", " ");
        if (!nilai.matches("[A-Z]{1,2} ?\\d{1,4} ?[A-Z]{0,3}")) {
            throw new IllegalArgumentException("Format plat nomor tidak valid (contoh: K 1234 AB).");
        }
        this.noPolisi = nilai;
    }

    public String getKeluhan() {
        return keluhan;
    }

    public void setKeluhan(String keluhan) {
        this.keluhan = keluhan == null ? "" : keluhan.trim();
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public List<DetailServis> getDetails() {
        return Collections.unmodifiableList(details);
    }

    /** Menambah baris; bila item yang sama sudah ada, jumlahnya digabung. */
    public void tambahDetail(DetailServis baru) {
        for (DetailServis d : details) {
            if (d.getItem().getKode().equals(baru.getItem().getKode())) {
                d.setJumlah(d.getJumlah() + baru.getJumlah());
                return;
            }
        }
        details.add(baru);
    }

    public void hapusDetail(int indeks) {
        details.remove(indeks);
    }

    /** Menandai servis selesai dibayar. */
    public void selesai(LocalDate tanggalSelesai) {
        this.status = Status.SELESAI;
        this.tglSelesai = tanggalSelesai;
    }

    public void batal() {
        this.status = Status.BATAL;
    }

    /** Total semua baris. Setiap baris menghitung biayanya sendiri secara polimorfis. */
    public long getSubtotal() {
        long total = 0;
        for (DetailServis d : details) {
            total += d.getSubtotal();
        }
        return total;
    }

    /** Diskon rupiah sesuai jenis pelanggan; servis batal tidak ditagih. */
    public long getDiskon() {
        if (status == Status.BATAL || pelanggan == null) {
            return 0;
        }
        return getSubtotal() * pelanggan.getDiskonPersen() / 100;
    }

    public long getTotalBayar() {
        if (status == Status.BATAL) {
            return 0;
        }
        return getSubtotal() - getDiskon();
    }
}
