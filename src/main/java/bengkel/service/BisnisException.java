package bengkel.service;

/** Kesalahan aturan bisnis atau kegagalan transaksi, pesannya aman ditampilkan ke pengguna. */
public class BisnisException extends Exception {

    private static final long serialVersionUID = 1L;

    public BisnisException(String pesan) {
        super(pesan);
    }

    public BisnisException(String pesan, Throwable sebab) {
        super(pesan, sebab);
    }
}
