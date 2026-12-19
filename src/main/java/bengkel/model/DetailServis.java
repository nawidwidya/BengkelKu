package bengkel.model;

/** Satu baris item dalam servis. Bagian dari Servis (composition). */
public class DetailServis {

    private int id;
    private ItemServis item;
    private int jumlah;

    public DetailServis() {
    }

    public DetailServis(ItemServis item, int jumlah) {
        this(0, item, jumlah);
    }

    public DetailServis(int id, ItemServis item, int jumlah) {
        this.id = id;
        setItem(item);
        setJumlah(jumlah);
    }

    public int getId() {
        return id;
    }

    public ItemServis getItem() {
        return item;
    }

    public void setItem(ItemServis item) {
        if (item == null) {
            throw new IllegalArgumentException("Item servis wajib dipilih.");
        }
        this.item = item;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih besar dari 0.");
        }
        this.jumlah = jumlah;
    }

    public long getHargaSatuan() {
        return item.getHarga();
    }

    /** Polymorphic call: Jasa dan Sparepart menghitung dengan cara masing-masing. */
    public long getSubtotal() {
        return item.hitungBiaya(jumlah);
    }
}
