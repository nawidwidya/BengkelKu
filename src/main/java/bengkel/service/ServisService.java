package bengkel.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;

import bengkel.dao.ItemServisDao;
import bengkel.dao.ServisDao;
import bengkel.model.DetailServis;
import bengkel.model.Servis;
import bengkel.util.Koneksi;

/**
 * Aturan bisnis dan transaksi servis. Setiap operasi berjalan dalam satu transaksi JDBC
 * (setAutoCommit(false), commit, rollback bila gagal).
 */
public class ServisService {

    private final ServisDao servisDao = new ServisDao();
    private final ItemServisDao itemDao = new ItemServisDao();

    /** Membuat servis baru: cek aturan, kurangi stok sparepart, simpan header dan detail. */
    public Servis buatServis(Servis servis) throws BisnisException {
        validasi(servis);
        try (Connection c = Koneksi.getConnection()) {
            c.setAutoCommit(false);
            try {
                servis.setTanggal(LocalDate.now());
                servis.setNo(servisDao.nomorBerikut(c, servis.getTanggal()));
                for (DetailServis d : servis.getDetails()) {
                    // Polimorfis: hanya item yang memakai stok (sparepart) yang dikurangi.
                    if (d.getItem().isMemakaiStok()
                            && !itemDao.kurangiStok(c, d.getItem().getId(), d.getJumlah())) {
                        throw new BisnisException("Stok " + d.getItem().getNama() + " tidak cukup.");
                    }
                }
                servisDao.simpan(c, servis);
                c.commit();
                return servis;
            } catch (SQLException | BisnisException | RuntimeException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new BisnisException("Gagal menyimpan servis: " + e.getMessage(), e);
        }
    }

    /** Menyelesaikan servis: status SELESAI, total dan diskon dihitung ulang dan disimpan. */
    public Servis selesaikan(String noServis) throws BisnisException {
        try (Connection c = Koneksi.getConnection()) {
            c.setAutoCommit(false);
            try {
                Servis s = ambilProses(c, noServis);
                s.selesai(LocalDate.now());
                servisDao.ubahStatus(c, s);
                c.commit();
                return s;
            } catch (SQLException | BisnisException | RuntimeException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new BisnisException("Gagal menyelesaikan servis: " + e.getMessage(), e);
        }
    }

    /** Membatalkan servis: stok sparepart dikembalikan dan status menjadi BATAL. */
    public Servis batalkan(String noServis) throws BisnisException {
        try (Connection c = Koneksi.getConnection()) {
            c.setAutoCommit(false);
            try {
                Servis s = ambilProses(c, noServis);
                for (DetailServis d : s.getDetails()) {
                    if (d.getItem().isMemakaiStok()) {
                        itemDao.tambahStok(c, d.getItem().getId(), d.getJumlah());
                    }
                }
                s.batal();
                servisDao.ubahStatus(c, s);
                c.commit();
                return s;
            } catch (SQLException | BisnisException | RuntimeException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new BisnisException("Gagal membatalkan servis: " + e.getMessage(), e);
        }
    }

    private Servis ambilProses(Connection c, String noServis) throws SQLException, BisnisException {
        Servis s = servisDao.cariByNo(c, noServis);
        if (s == null) {
            throw new BisnisException("Servis " + noServis + " tidak ditemukan.");
        }
        if (s.getStatus() != Servis.Status.PROSES) {
            throw new BisnisException("Servis " + noServis + " sudah berstatus " + s.getStatus()
                    + " dan tidak dapat diubah lagi.");
        }
        return s;
    }

    private void validasi(Servis s) throws BisnisException {
        if (s.getPelanggan() == null) {
            throw new BisnisException("Pelanggan wajib dipilih.");
        }
        if (s.getPetugas() == null) {
            throw new BisnisException("Petugas belum login.");
        }
        if (s.getNoPolisi() == null) {
            throw new BisnisException("Plat nomor wajib diisi.");
        }
        if (s.getDetails().isEmpty()) {
            throw new BisnisException("Tambahkan minimal satu item servis.");
        }
        int batas = s.getPelanggan().getMaksItem();
        if (s.getDetails().size() > batas) {
            throw new BisnisException("Pelanggan " + s.getPelanggan().getJenis() + " maksimal " + batas
                    + " jenis item per servis.");
        }
        for (DetailServis d : s.getDetails()) {
            if (d.getItem().isMemakaiStok() && d.getJumlah() > d.getItem().getStok()) {
                throw new BisnisException("Stok " + d.getItem().getNama() + " hanya tersisa "
                        + d.getItem().getStok() + ".");
            }
        }
    }
}
