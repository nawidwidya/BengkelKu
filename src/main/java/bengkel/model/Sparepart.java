package bengkel.model;

/** Sparepart: biaya = (harga + ongkos pasang Rp2.000) x jumlah, mengurangi stok. */
public class Sparepart extends ItemServis {

    public static final String JENIS = "SPAREPART";
    public static final long ONGKOS_PASANG = 2000;

    public Sparepart() {
        super();
    }

    public Sparepart(int id, String kode, String nama, long harga, int stok) {
        super(id, kode, nama, harga, stok);
    }

    @Override
    public String getJenis() {
        return JENIS;
    }

    @Override
    public long hitungBiaya(int jumlah) {
        periksaJumlah(jumlah);
        return (getHarga() + ONGKOS_PASANG) * jumlah;
    }

    @Override
    public boolean isMemakaiStok() {
        return true;
    }
}
