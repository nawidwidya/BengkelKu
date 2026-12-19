package bengkel.model;

/** Pelanggan member: diskon 10%, maksimal 10 baris item per servis. */
public class Member extends Pelanggan {

    public static final String JENIS = "MEMBER";

    private String noMember;

    public Member() {
        super();
    }

    public Member(int id, String nama, String noHp, String noMember) {
        super(id, nama, noHp);
        setNoMember(noMember);
    }

    /** Overloading constructor: pelanggan baru yang belum punya id. */
    public Member(String nama, String noHp, String noMember) {
        this(0, nama, noHp, noMember);
    }

    @Override
    public String getNoMember() {
        return noMember;
    }

    public void setNoMember(String noMember) {
        if (noMember == null || noMember.trim().isEmpty()) {
            throw new IllegalArgumentException("No member wajib diisi untuk pelanggan Member.");
        }
        this.noMember = noMember.trim().toUpperCase();
    }

    @Override
    public String getJenis() {
        return JENIS;
    }

    @Override
    public int getDiskonPersen() {
        return 10;
    }

    @Override
    public int getMaksItem() {
        return 10;
    }
}
