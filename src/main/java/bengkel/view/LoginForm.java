package bengkel.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RadialGradientPaint;
import java.awt.geom.Ellipse2D;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import bengkel.dao.PetugasDao;
import bengkel.model.Petugas;

/** Form login petugas. */
public class LoginForm extends JFrame {

    private static final long serialVersionUID = 1L;

    private final PetugasDao dao = new PetugasDao();
    private final JTextField txtUsername = new JTextField(15);
    private final JPasswordField txtPassword = new JPasswordField(15);

    public LoginForm() {
        setTitle("Login - BengkelKu");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setIconImages(Ui.ikonAplikasi());
        setResizable(false);

        txtUsername.putClientProperty("placeholder", "Masukkan username");
        txtPassword.putClientProperty("placeholder", "Masukkan password");

        JButton btnMasuk = Ui.tombol("Masuk", Ui.Gaya.UTAMA);
        btnMasuk.setFont(Tema.font(Font.BOLD, 14f));
        btnMasuk.setPreferredSize(new Dimension(100, 44));
        btnMasuk.addActionListener(e -> masuk());

        JPanel isian = new JPanel(new GridBagLayout());
        isian.setOpaque(false);
        Ui.baris(isian, 0, "USERNAME", txtUsername);
        Ui.baris(isian, 1, "PASSWORD", txtPassword);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 4;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(24, 0, 0, 0);
        isian.add(btnMasuk, c);

        JLabel sapa = new JLabel("Selamat datang kembali");
        sapa.setFont(Tema.font(Font.BOLD, 24f));
        sapa.setForeground(Tema.TEKS);
        JLabel sub = new JLabel("Masuk untuk mengelola servis motor hari ini.");
        sub.setForeground(Tema.TEKS_REDUP);
        sub.setBorder(BorderFactory.createEmptyBorder(4, 0, 28, 0));

        JPanel formKanan = new JPanel();
        formKanan.setBackground(Color.WHITE);
        formKanan.setLayout(new BoxLayout(formKanan, BoxLayout.Y_AXIS));
        formKanan.setBorder(BorderFactory.createEmptyBorder(0, 48, 0, 48));
        JPanel pusat = new JPanel(new BorderLayout());
        pusat.setOpaque(false);
        JPanel atas = new JPanel(new GridLayout(2, 1));
        atas.setOpaque(false);
        atas.add(sapa);
        atas.add(sub);
        pusat.add(atas, BorderLayout.NORTH);
        pusat.add(isian, BorderLayout.CENTER);
        pusat.setAlignmentX(0f);
        pusat.setMaximumSize(new Dimension(Integer.MAX_VALUE, pusat.getPreferredSize().height));
        formKanan.add(javax.swing.Box.createVerticalGlue());
        formKanan.add(pusat);
        formKanan.add(javax.swing.Box.createVerticalGlue());

        JPanel akar = new JPanel(new BorderLayout());
        akar.add(panelMerek(), BorderLayout.WEST);
        akar.add(formKanan, BorderLayout.CENTER);
        setContentPane(akar);
        getRootPane().setDefaultButton(btnMasuk);
        Ui.ukuran(this, 900, 540);
        setLocationRelativeTo(null);
    }

    /** Panel kiri bergradasi gelap dengan ilustrasi motor. */
    private JComponent panelMerek() {
        JComponent p = new JComponent() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Tema.halus(g);
                int w = getWidth();
                int h = getHeight();
                g2.setPaint(new GradientPaint(0, 0, Tema.NAVY, w, h, new Color(0x1E293B)));
                g2.fillRect(0, 0, w, h);
                g2.setPaint(new RadialGradientPaint(w * 0.85f, h * 0.9f, w * 0.75f, new float[] {0f, 1f},
                        new Color[] {Tema.transparan(Tema.AKSEN, 90), Tema.transparan(Tema.AKSEN, 0)}));
                g2.fillRect(0, 0, w, h);
                g2.setColor(Tema.transparan(Color.WHITE, 10));
                g2.fill(new Ellipse2D.Float(-90, -90, 260, 260));
                g2.fill(new Ellipse2D.Float(w - 120, h - 330, 300, 300));

                g2.setColor(Tema.AKSEN);
                g2.fill(new java.awt.geom.RoundRectangle2D.Float(40, 40, 44, 44, 12, 12));
                Tema.gambar(g2, Tema.Ikon.ITEM, 48, 48, 28, Color.WHITE);
                g2.setColor(Color.WHITE);
                g2.setFont(Tema.font(Font.BOLD, 20f));
                g2.drawString("BengkelKu", 96, 70);

                g2.setFont(Tema.font(Font.BOLD, 30f));
                g2.drawString("Servis motor", 40, 170);
                g2.drawString("lebih rapi dan cepat.", 40, 208);
                g2.setFont(Tema.font(Font.PLAIN, 14f));
                g2.setColor(new Color(0xCBD5E1));
                g2.drawString("Pelanggan, stok sparepart, transaksi,", 40, 244);
                g2.drawString("dan laporan dalam satu aplikasi.", 40, 264);

                Tema.gambarMotor(g2, 52, h - 230, w - 104, new Color(0xE2E8F0), Tema.AKSEN);
                g2.dispose();
            }
        };
        p.setPreferredSize(new Dimension(420, 0));
        return p;
    }

    private void masuk() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            Ui.peringatan(this, "Username dan password wajib diisi.");
            return;
        }
        try {
            Petugas petugas = dao.login(username, password);
            if (petugas == null) {
                Ui.peringatan(this, "Username atau password salah.");
                return;
            }
            new MenuUtama(petugas).setVisible(true);
            dispose();
        } catch (SQLException e) {
            Ui.galat(this, e.getMessage());
        }
    }
}
