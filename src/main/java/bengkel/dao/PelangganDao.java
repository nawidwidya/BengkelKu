package bengkel.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import bengkel.model.Pelanggan;
import bengkel.model.PelangganFactory;
import bengkel.util.Koneksi;

/** Akses tabel pelanggan. */
public class PelangganDao implements Dao<Pelanggan> {

    private static final String SELECT =
            "SELECT id_pelanggan, nama, no_hp, jenis, no_member FROM pelanggan";

    /** Membaca satu baris dengan kolom id_pelanggan, nama, no_hp, jenis, no_member. */
    static Pelanggan map(ResultSet rs) throws SQLException {
        return PelangganFactory.buat(rs.getString("jenis"), rs.getInt("id_pelanggan"),
                rs.getString("nama"), rs.getString("no_hp"), rs.getString("no_member"));
    }

    @Override
    public void simpan(Pelanggan p) throws SQLException {
        String sql = "INSERT INTO pelanggan (nama, no_hp, jenis, no_member) VALUES (?, ?, ?, ?)";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getNoHp());
            ps.setString(3, p.getJenis());
            ps.setString(4, p.getNoMember());
            ps.executeUpdate();
        }
    }

    @Override
    public void ubah(Pelanggan p) throws SQLException {
        String sql = "UPDATE pelanggan SET nama = ?, no_hp = ?, jenis = ?, no_member = ? WHERE id_pelanggan = ?";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getNoHp());
            ps.setString(3, p.getJenis());
            ps.setString(4, p.getNoMember());
            ps.setInt(5, p.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(Pelanggan p) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM pelanggan WHERE id_pelanggan = ?")) {
            ps.setInt(1, p.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Pelanggan> cariSemua() throws SQLException {
        return jalankan(SELECT + " ORDER BY nama");
    }

    /** Overloading 1: cari berdasarkan nama, no HP, atau no member. */
    public List<Pelanggan> cari(String kataKunci) throws SQLException {
        String pola = "%" + kataKunci.trim() + "%";
        return jalankan(SELECT + " WHERE nama LIKE ? OR no_hp LIKE ? OR no_member LIKE ? ORDER BY nama",
                pola, pola, pola);
    }

    /** Overloading 2: cari dengan tambahan filter jenis (kosong atau SEMUA = tanpa filter). */
    public List<Pelanggan> cari(String kataKunci, String jenis) throws SQLException {
        if (jenis == null || jenis.isBlank() || "SEMUA".equals(jenis)) {
            return cari(kataKunci);
        }
        String pola = "%" + kataKunci.trim() + "%";
        return jalankan(SELECT + " WHERE (nama LIKE ? OR no_hp LIKE ? OR no_member LIKE ?) AND jenis = ?"
                + " ORDER BY nama", pola, pola, pola, jenis);
    }

    /** Cek duplikat no member, mengabaikan pelanggan dengan id tertentu (saat ubah). */
    public boolean noMemberAda(String noMember, int kecualiId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM pelanggan WHERE no_member = ? AND id_pelanggan <> ?";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, noMember);
            ps.setInt(2, kecualiId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    private List<Pelanggan> jalankan(String sql, String... parameter) throws SQLException {
        List<Pelanggan> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < parameter.length; i++) {
                ps.setString(i + 1, parameter[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(map(rs));
                }
            }
        }
        return hasil;
    }
}
