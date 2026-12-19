package bengkel.model;

/** Membuat objek Pelanggan sesuai jenis (dipakai DAO dan form agar tidak mengulang percabangan). */
public final class PelangganFactory {

    private PelangganFactory() {
    }

    public static Pelanggan buat(String jenis, int id, String nama, String noHp, String noMember) {
        if (Member.JENIS.equals(jenis)) {
            return new Member(id, nama, noHp, noMember);
        }
        return new Reguler(id, nama, noHp);
    }
}
