package bengkel.model;

/** Pelanggan reguler: tanpa diskon, maksimal 5 baris item per servis. */
public class Reguler extends Pelanggan {

    public static final String JENIS = "REGULER";

    public Reguler() {
        super();
    }

    public Reguler(int id, String nama, String noHp) {
        super(id, nama, noHp);
    }

    @Override
    public String getJenis() {
        return JENIS;
    }

    @Override
    public int getDiskonPersen() {
        return 0;
    }

    @Override
    public int getMaksItem() {
        return 5;
    }
}
