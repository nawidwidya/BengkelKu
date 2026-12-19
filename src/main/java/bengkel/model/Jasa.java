package bengkel.model;

/** Jasa servis: biaya = tarif x jumlah, tidak memakai stok. */
public class Jasa extends ItemServis {

    public static final String JENIS = "JASA";

    public Jasa() {
        super();
    }

    public Jasa(int id, String kode, String nama, long harga) {
        super(id, kode, nama, harga, 0);
    }

    @Override
    public String getJenis() {
        return JENIS;
    }

    @Override
    public long hitungBiaya(int jumlah) {
        periksaJumlah(jumlah);
        return getHarga() * jumlah;
    }

    @Override
    public boolean isMemakaiStok() {
        return false;
    }
}
