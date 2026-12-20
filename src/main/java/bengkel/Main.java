package bengkel;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import bengkel.model.DetailServis;
import bengkel.model.Jasa;
import bengkel.model.Member;
import bengkel.model.Reguler;
import bengkel.model.Servis;
import bengkel.model.Sparepart;
import bengkel.util.Format;
import bengkel.view.LoginForm;

/**
 * Titik masuk aplikasi.
 * Tanpa argumen: membuka form login (GUI). Dengan argumen --demo: menjalankan contoh polymorphism di konsol.
 */
public class Main {

    public static void main(String[] args) {
        if (args.length > 0 && "--demo".equals(args[0])) {
            demoPolimorfisme();
            return;
        }
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Tampilan bawaan Swing tetap dipakai bila look and feel sistem tidak tersedia.
        }
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }

    /** Contoh upcasting dan dynamic binding tanpa database. */
    private static void demoPolimorfisme() {
        Servis servis = new Servis();
        servis.setNoPolisi("K 1234 AB");
        servis.setPelanggan(new Member(1, "Dewi Lestari", "081234567804", "MBR-001"));
        servis.tambahDetail(new DetailServis(new Jasa(1, "JS001", "Ganti Oli", 25000), 1));
        servis.tambahDetail(new DetailServis(new Sparepart(2, "SP001", "Oli Mesin 1L", 55000, 40), 2));

        System.out.println("=== Demo polymorphism: servis " + servis.getNoPolisi() + " ===");
        for (DetailServis d : servis.getDetails()) {
            System.out.printf("%-14s x%d = %s%n", d.getItem().getNama(), d.getJumlah(),
                    Format.rupiah(d.getSubtotal()));
        }
        System.out.println("Subtotal : " + Format.rupiah(servis.getSubtotal()));
        System.out.println("Diskon   : " + Format.rupiah(servis.getDiskon())
                + " (" + servis.getPelanggan().getDiskonPersen() + "%)");
        System.out.println("Total    : " + Format.rupiah(servis.getTotalBayar()));

        servis.setPelanggan(new Reguler(2, "Budi Santoso", "081234567801"));
        System.out.println("Pelanggan reguler -> total: " + Format.rupiah(servis.getTotalBayar()));
    }
}
