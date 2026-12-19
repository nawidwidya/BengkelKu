package bengkel.model;

/**
 * Superclass abstract untuk item yang bisa ditagihkan dalam servis (hierarki objek, F3).
 * Cara menghitung biaya ditentukan subclass lewat overriding (F4).
 */
public abstract class ItemServis {

    private int id;
    private String kode;
    private String nama;
    private long harga;
    private int stok;

    protected ItemServis() {
    }

    protected ItemServis(int id, String kode, String nama, long harga, int stok) {
        this.id = id;
        setKode(kode);
        setNama(nama);
        setHarga(harga);
        setStok(stok);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getKode() {
        return kode;
    }

    public void setKode(String kode) {
        if (kode == null || kode.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode item tidak boleh kosong.");
        }
        if (kode.trim().length() > 10) {
            throw new IllegalArgumentException("Kode item maksimal 10 karakter.");
        }
        this.kode = kode.trim().toUpperCase();
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama item tidak boleh kosong.");
        }
        this.nama = nama.trim();
    }

    public long getHarga() {
        return harga;
    }

    public void setHarga(long harga) {
        if (harga <= 0) {
            throw new IllegalArgumentException("Harga harus lebih besar dari 0.");
        }
        this.harga = harga;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif.");
        }
        this.stok = stok;
    }

    /** Memastikan jumlah yang ditagihkan valid; dipakai subclass pada hitungBiaya. */
    protected void periksaJumlah(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih besar dari 0.");
        }
    }

    /** Jenis item sebagaimana disimpan di kolom item_servis.jenis. */
    public abstract String getJenis();

    /** Biaya total untuk sejumlah unit item ini. */
    public abstract long hitungBiaya(int jumlah);

    /** True bila item ini mengurangi stok saat dipakai dalam servis. */
    public abstract boolean isMemakaiStok();

    @Override
    public String toString() {
        return kode + " - " + nama;
    }
}
