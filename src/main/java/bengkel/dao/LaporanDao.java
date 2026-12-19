package bengkel.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import bengkel.util.Koneksi;

/** Query informasi untuk laporan (L2) yang juga ditampilkan di tabel form laporan. */
public class LaporanDao {

    /** Satu baris rekap: jumlah servis, jumlah item, dan total biaya per pelanggan. */
    public static class BarisRekap {
        public final String pelanggan;
        public final String jenis;
        public final long jumlahServis;
        public final long jumlahItem;
        public final BigDecimal totalBiaya;

        BarisRekap(String pelanggan, String jenis, long jumlahServis, long jumlahItem, BigDecimal totalBiaya) {
            this.pelanggan = pelanggan;
            this.jenis = jenis;
            this.jumlahServis = jumlahServis;
            this.jumlahItem = jumlahItem;
            this.totalBiaya = totalBiaya;
        }
    }

    /** JOIN servis, pelanggan, dan detail_servis dengan COUNT, SUM, dan GROUP BY. */
    public List<BarisRekap> rekapPerPelanggan(LocalDate awal, LocalDate akhir) throws SQLException {
        String sql = "SELECT p.nama, p.jenis, COUNT(DISTINCT s.no_servis) AS jumlah_servis,"
                + " SUM(d.jumlah) AS jumlah_item, SUM(d.subtotal) AS total_biaya"
                + " FROM servis s"
                + " JOIN pelanggan p ON p.id_pelanggan = s.id_pelanggan"
                + " JOIN detail_servis d ON d.no_servis = s.no_servis"
                + " WHERE s.status = 'SELESAI' AND s.tanggal BETWEEN ? AND ?"
                + " GROUP BY p.id_pelanggan, p.nama, p.jenis"
                + " ORDER BY total_biaya DESC";
        List<BarisRekap> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setObject(1, awal);
            ps.setObject(2, akhir);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new BarisRekap(rs.getString("nama"), rs.getString("jenis"),
                            rs.getLong("jumlah_servis"), rs.getLong("jumlah_item"),
                            rs.getBigDecimal("total_biaya")));
                }
            }
        }
        return hasil;
    }
}
