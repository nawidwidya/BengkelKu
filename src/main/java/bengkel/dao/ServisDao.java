package bengkel.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import bengkel.model.DetailServis;
import bengkel.model.ItemServis;
import bengkel.model.Petugas;
import bengkel.model.Servis;
import bengkel.util.Koneksi;

/**
 * Akses tabel servis dan detail_servis. Method yang menerima Connection dipakai
 * ServisService agar beberapa operasi berada dalam satu transaksi JDBC.
 */
public class ServisDao {

    private static final String SELECT_HEADER =
            "SELECT s.no_servis, s.tanggal, s.tgl_selesai, s.no_polisi, s.keluhan, s.status,"
            + " p.id_pelanggan, p.nama, p.no_hp, p.jenis, p.no_member,"
            + " pt.id_petugas, pt.username, pt.nama AS nama_petugas"
            + " FROM servis s"
            + " JOIN pelanggan p ON p.id_pelanggan = s.id_pelanggan"
            + " JOIN petugas pt ON pt.id_petugas = s.id_petugas";

    /** Membuat nomor servis berikutnya, format SRV-yyyyMMdd-nnn. */
    public String nomorBerikut(Connection c, LocalDate tanggal) throws SQLException {
        String awalan = "SRV-" + tanggal.toString().replace("-", "") + "-";
        String sql = "SELECT MAX(no_servis) FROM servis WHERE no_servis LIKE ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, awalan + "%");
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                String terakhir = rs.getString(1);
                int urut = terakhir == null ? 1 : Integer.parseInt(terakhir.substring(awalan.length())) + 1;
                return String.format("%s%03d", awalan, urut);
            }
        }
    }

    /** Menyimpan header dan semua detail pada koneksi (transaksi) yang diberikan. */
    public void simpan(Connection c, Servis s) throws SQLException {
        String sqlHeader = "INSERT INTO servis (no_servis, tanggal, id_pelanggan, id_petugas, no_polisi,"
                + " keluhan, status, diskon, total_bayar) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sqlHeader)) {
            ps.setString(1, s.getNo());
            ps.setObject(2, s.getTanggal());
            ps.setInt(3, s.getPelanggan().getId());
            ps.setInt(4, s.getPetugas().getId());
            ps.setString(5, s.getNoPolisi());
            ps.setString(6, s.getKeluhan());
            ps.setString(7, s.getStatus().name());
            ps.setLong(8, s.getDiskon());
            ps.setLong(9, s.getTotalBayar());
            ps.executeUpdate();
        }
        String sqlDetail = "INSERT INTO detail_servis (no_servis, id_item, jumlah, harga_satuan, subtotal)"
                + " VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sqlDetail)) {
            for (DetailServis d : s.getDetails()) {
                ps.setString(1, s.getNo());
                ps.setInt(2, d.getItem().getId());
                ps.setInt(3, d.getJumlah());
                ps.setLong(4, d.getHargaSatuan());
                ps.setLong(5, d.getSubtotal());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    /** Memperbarui status, tanggal selesai, diskon, dan total pada transaksi berjalan. */
    public void ubahStatus(Connection c, Servis s) throws SQLException {
        String sql = "UPDATE servis SET status = ?, tgl_selesai = ?, diskon = ?, total_bayar = ? WHERE no_servis = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, s.getStatus().name());
            ps.setObject(2, s.getTglSelesai());
            ps.setLong(3, s.getDiskon());
            ps.setLong(4, s.getTotalBayar());
            ps.setString(5, s.getNo());
            ps.executeUpdate();
        }
    }

    /** Overloading 1: ambil satu servis lengkap pada koneksi yang diberikan. */
    public Servis cariByNo(Connection c, String no) throws SQLException {
        List<Servis> hasil = baca(c, SELECT_HEADER + " WHERE s.no_servis = ?", no);
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    /** Overloading 2: ambil satu servis lengkap dengan koneksi sendiri. */
    public Servis cariByNo(String no) throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            return cariByNo(c, no);
        }
    }

    /** Daftar servis dengan filter gabungan status dan rentang tanggal (null = tanpa batas). */
    public List<Servis> cari(String status, LocalDate dari, LocalDate sampai) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_HEADER).append(" WHERE 1 = 1");
        List<Object> parameter = new ArrayList<>();
        if (status != null && !status.isBlank() && !"SEMUA".equals(status)) {
            sql.append(" AND s.status = ?");
            parameter.add(status);
        }
        if (dari != null) {
            sql.append(" AND s.tanggal >= ?");
            parameter.add(dari);
        }
        if (sampai != null) {
            sql.append(" AND s.tanggal <= ?");
            parameter.add(sampai);
        }
        sql.append(" ORDER BY s.tanggal DESC, s.no_servis DESC");
        try (Connection c = Koneksi.getConnection()) {
            return baca(c, sql.toString(), parameter.toArray());
        }
    }

    private List<Servis> baca(Connection c, String sql, Object... parameter) throws SQLException {
        List<Servis> hasil = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < parameter.length; i++) {
                ps.setObject(i + 1, parameter[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Servis s = new Servis();
                    s.setNo(rs.getString("no_servis"));
                    s.setTanggal(rs.getObject("tanggal", LocalDate.class));
                    s.setTglSelesai(rs.getObject("tgl_selesai", LocalDate.class));
                    s.setNoPolisi(rs.getString("no_polisi"));
                    s.setKeluhan(rs.getString("keluhan"));
                    s.setStatus(Servis.Status.valueOf(rs.getString("status")));
                    s.setPelanggan(PelangganDao.map(rs));
                    s.setPetugas(new Petugas(rs.getInt("id_petugas"), rs.getString("username"), null,
                            rs.getString("nama_petugas")));
                    hasil.add(s);
                }
            }
        }
        for (Servis s : hasil) {
            isiDetail(c, s);
        }
        return hasil;
    }

    private void isiDetail(Connection c, Servis s) throws SQLException {
        String sql = "SELECT d.id_detail, d.jumlah, d.harga_satuan, i.id_item, i.kode, i.nama, i.harga, i.stok, i.jenis"
                + " FROM detail_servis d JOIN item_servis i ON i.id_item = d.id_item"
                + " WHERE d.no_servis = ? ORDER BY d.id_detail";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, s.getNo());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ItemServis item = ItemServisDao.map(rs);
                    // Pakai harga saat transaksi, bukan harga master terbaru.
                    item.setHarga(rs.getLong("harga_satuan"));
                    s.tambahDetail(new DetailServis(rs.getInt("id_detail"), item, rs.getInt("jumlah")));
                }
            }
        }
    }
}
