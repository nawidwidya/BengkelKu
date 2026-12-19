package bengkel.model;

/**
 * Superclass abstract untuk pelanggan bengkel (hierarki aktor, F3).
 * Aturan bisnis (diskon dan batas item per servis) ditentukan subclass lewat overriding (F4).
 */
public abstract class Pelanggan {

    private int id;
    private String nama;
    private String noHp;

    /** Constructor kosong. */
    protected Pelanggan() {
    }

    /** Constructor berparameter. */
    protected Pelanggan(int id, String nama, String noHp) {
        this.id = id;
        setNama(nama);
        setNoHp(noHp);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama pelanggan tidak boleh kosong.");
        }
        this.nama = nama.trim();
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        if (noHp == null || !noHp.trim().matches("\\d{8,15}")) {
            throw new IllegalArgumentException("No HP harus berupa angka 8 sampai 15 digit.");
        }
        this.noHp = noHp.trim();
    }

    /** Nomor member; hanya dimiliki Member, default null. */
    public String getNoMember() {
        return null;
    }

    /** Jenis pelanggan sebagaimana disimpan di kolom pelanggan.jenis. */
    public abstract String getJenis();

    /** Persentase diskon dari total servis. */
    public abstract int getDiskonPersen();

    /** Batas jumlah baris item dalam satu servis. */
    public abstract int getMaksItem();

    @Override
    public String toString() {
        return nama + " (" + getJenis() + ")";
    }
}
