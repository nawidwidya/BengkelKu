package bengkel.service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import bengkel.model.Servis;
import bengkel.util.Format;

/** Menyiapkan parameter template laporan (L1 bukti servis, L2 rekap periode). */
public class LaporanService {

    public static final String TEMPLATE_BUKTI = "/laporan/BuktiServis.jrxml";
    public static final String TEMPLATE_REKAP = "/laporan/RekapServis.jrxml";

    public Map<String, Object> parameterBukti(Servis s) {
        Map<String, Object> p = new HashMap<>();
        p.put("noServis", s.getNo());
        p.put("tanggal", Format.tanggal(s.getTanggal()));
        p.put("pelanggan", s.getPelanggan().getNama());
        p.put("jenisPelanggan", s.getPelanggan().getJenis());
        p.put("noPolisi", s.getNoPolisi());
        p.put("keluhan", s.getKeluhan().isEmpty() ? "-" : s.getKeluhan());
        p.put("petugas", s.getPetugas().getNama());
        p.put("status", s.getStatus().name());
        p.put("subtotal", Format.rupiah(s.getSubtotal()));
        p.put("labelDiskon", "Diskon " + s.getPelanggan().getDiskonPersen() + "%");
        p.put("diskon", Format.rupiah(s.getDiskon()));
        p.put("totalBayar", Format.rupiah(s.getTotalBayar()));
        p.put("tanggalCetak", Format.tanggal(LocalDate.now()));
        return p;
    }

    public Map<String, Object> parameterRekap(LocalDate awal, LocalDate akhir) {
        Map<String, Object> p = new HashMap<>();
        p.put("tglAwal", java.sql.Date.valueOf(awal));
        p.put("tglAkhir", java.sql.Date.valueOf(akhir));
        p.put("labelPeriode", Format.tanggal(awal) + " s.d. " + Format.tanggal(akhir));
        p.put("tanggalCetak", Format.tanggal(LocalDate.now()));
        return p;
    }
}
