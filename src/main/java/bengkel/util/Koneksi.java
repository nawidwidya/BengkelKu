package bengkel.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Satu-satunya class yang membuat koneksi JDBC. Konfigurasi dibaca dari db.properties. */
public final class Koneksi {

    private static final Properties KONFIG = new Properties();

    static {
        try (InputStream in = Koneksi.class.getResourceAsStream("/db.properties")) {
            if (in != null) {
                KONFIG.load(in);
            }
        } catch (IOException e) {
            System.err.println("Gagal membaca db.properties: " + e.getMessage());
        }
    }

    private Koneksi() {
    }

    /** Membuka koneksi baru. Pemanggil wajib menutupnya (try-with-resources). */
    public static Connection getConnection() throws SQLException {
        String url = KONFIG.getProperty("db.url");
        if (url == null || url.isBlank()) {
            throw new SQLException("File db.properties tidak ditemukan atau db.url belum diisi.");
        }
        try {
            return DriverManager.getConnection(url, KONFIG.getProperty("db.user", "root"),
                    KONFIG.getProperty("db.password", ""));
        } catch (SQLException e) {
            throw new SQLException("Tidak dapat terhubung ke MySQL. Pastikan MySQL berjalan, "
                    + "database db_bengkel_motor sudah dibuat, dan db.properties benar. ("
                    + e.getMessage() + ")", e);
        }
    }
}
