package bengkel.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import bengkel.model.ItemFactory;
import bengkel.model.ItemServis;
import bengkel.util.Koneksi;

/** Akses tabel item_servis (jasa dan sparepart). */
public class ItemServisDao implements Dao<ItemServis> {

    private static final String SELECT =
            "SELECT id_item, kode, nama, harga, stok, jenis FROM item_servis";

    /** Membaca satu baris dengan kolom id_item, kode, nama, harga, stok, jenis. */
    static ItemServis map(ResultSet rs) throws SQLException {
        return ItemFactory.buat(rs.getString("jenis"), rs.getInt("id_item"), rs.getString("kode"),
                rs.getString("nama"), rs.getLong("harga"), rs.getInt("stok"));
    }

    @Override
    public void simpan(ItemServis item) throws SQLException {
        String sql = "INSERT INTO item_servis (kode, nama, harga, stok, jenis) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, item.getKode());
            ps.setString(2, item.getNama());
            ps.setLong(3, item.getHarga());
            ps.setInt(4, item.getStok());
            ps.setString(5, item.getJenis());
            ps.executeUpdate();
        }
    }

    @Override
    public void ubah(ItemServis item) throws SQLException {
        String sql = "UPDATE item_servis SET kode = ?, nama = ?, harga = ?, stok = ?, jenis = ? WHERE id_item = ?";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, item.getKode());
            ps.setString(2, item.getNama());
            ps.setLong(3, item.getHarga());
            ps.setInt(4, item.getStok());
            ps.setString(5, item.getJenis());
            ps.setInt(6, item.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(ItemServis item) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM item_servis WHERE id_item = ?")) {
            ps.setInt(1, item.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public List<ItemServis> cariSemua() throws SQLException {
        return jalankan(SELECT + " ORDER BY kode");
    }

    /** Overloading 1: cari berdasarkan kode atau nama. */
    public List<ItemServis> cari(String kataKunci) throws SQLException {
        String pola = "%" + kataKunci.trim() + "%";
        return jalankan(SELECT + " WHERE kode LIKE ? OR nama LIKE ? ORDER BY kode", pola, pola);
    }

    /** Overloading 2: cari dengan tambahan filter jenis (kosong atau SEMUA = tanpa filter). */
    public List<ItemServis> cari(String kataKunci, String jenis) throws SQLException {
        if (jenis == null || jenis.isBlank() || "SEMUA".equals(jenis)) {
            return cari(kataKunci);
        }
        String pola = "%" + kataKunci.trim() + "%";
        return jalankan(SELECT + " WHERE (kode LIKE ? OR nama LIKE ?) AND jenis = ? ORDER BY kode",
                pola, pola, jenis);
    }

    /** Cek duplikat kode, mengabaikan item dengan id tertentu (saat ubah). */
    public boolean kodeAda(String kode, int kecualiId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM item_servis WHERE kode = ? AND id_item <> ?";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kode);
            ps.setInt(2, kecualiId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    /** Mengurangi stok dalam transaksi berjalan. False bila stok tidak cukup. */
    public boolean kurangiStok(Connection c, int idItem, int jumlah) throws SQLException {
        String sql = "UPDATE item_servis SET stok = stok - ? WHERE id_item = ? AND stok >= ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, jumlah);
            ps.setInt(2, idItem);
            ps.setInt(3, jumlah);
            return ps.executeUpdate() == 1;
        }
    }

    /** Mengembalikan stok dalam transaksi berjalan. */
    public void tambahStok(Connection c, int idItem, int jumlah) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE item_servis SET stok = stok + ? WHERE id_item = ?")) {
            ps.setInt(1, jumlah);
            ps.setInt(2, idItem);
            ps.executeUpdate();
        }
    }

    private List<ItemServis> jalankan(String sql, String... parameter) throws SQLException {
        List<ItemServis> hasil = new ArrayList<>();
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
