package bengkel.view;

import java.awt.BorderLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import bengkel.model.Petugas;

/** Menu utama aplikasi. */
public class MenuUtama extends JFrame {

    private static final long serialVersionUID = 1L;

    public MenuUtama(Petugas petugas) {
        setTitle("Menu Utama - Bengkel Servis Motor");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel sapaan = new JLabel("Selamat datang, " + petugas.getNama(), SwingConstants.CENTER);
        sapaan.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));

        JPanel tombol = new JPanel(new GridLayout(0, 1, 8, 8));
        tombol.setBorder(BorderFactory.createEmptyBorder(8, 30, 20, 30));
        tombol.add(buat("Data Pelanggan", () -> new FormPelanggan().setVisible(true)));
        tombol.add(buat("Data Item Servis", () -> new FormItemServis().setVisible(true)));
        tombol.add(buat("Transaksi Servis", () -> new FormServis(petugas).setVisible(true)));
        tombol.add(buat("Laporan Rekap Servis", () -> new FormLaporan().setVisible(true)));
        tombol.add(buat("Keluar", () -> {
            new LoginForm().setVisible(true);
            dispose();
        }));

        add(sapaan, BorderLayout.NORTH);
        add(tombol, BorderLayout.CENTER);
        pack();
        setSize(Math.max(getWidth(), 340), getHeight());
        setLocationRelativeTo(null);
    }

    private JButton buat(String teks, Runnable aksi) {
        JButton b = new JButton(teks);
        b.addActionListener(e -> aksi.run());
        return b;
    }
}
