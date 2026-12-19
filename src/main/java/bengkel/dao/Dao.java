package bengkel.dao;

import java.sql.SQLException;
import java.util.List;

/** Kontrak umum akses data (F5). Diimplementasikan PelangganDao dan ItemServisDao. */
public interface Dao<T> {

    void simpan(T entitas) throws SQLException;

    void ubah(T entitas) throws SQLException;

    void hapus(T entitas) throws SQLException;

    List<T> cariSemua() throws SQLException;
}
