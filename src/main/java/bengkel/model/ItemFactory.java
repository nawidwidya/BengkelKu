package bengkel.model;

/** Membuat objek ItemServis sesuai jenis (dipakai DAO dan form). */
public final class ItemFactory {

    private ItemFactory() {
    }

    public static ItemServis buat(String jenis, int id, String kode, String nama, long harga, int stok) {
        if (Sparepart.JENIS.equals(jenis)) {
            return new Sparepart(id, kode, nama, harga, stok);
        }
        return new Jasa(id, kode, nama, harga);
    }
}
