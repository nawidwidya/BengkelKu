package bengkel.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RadialGradientPaint;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

import bengkel.model.Petugas;

/** Menu utama aplikasi: sidebar navigasi, banner sambutan, dan kartu pintasan. */
public class MenuUtama extends JFrame {

    private static final long serialVersionUID = 1L;

    private final Petugas petugas;

    public MenuUtama(Petugas petugas) {
        this.petugas = petugas;
        setTitle("BengkelKu - Menu Utama");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setIconImages(Ui.ikonAplikasi());

        JPanel akar = new JPanel(new BorderLayout());
        akar.add(buatSidebar(), BorderLayout.WEST);
        akar.add(buatKonten(), BorderLayout.CENTER);
        setContentPane(akar);
        Ui.ukuran(this, 1120, 700);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
    }

    // ---------- Aksi ----------

    private void bukaPelanggan() {
        new FormPelanggan().setVisible(true);
    }

    private void bukaItem() {
        new FormItemServis().setVisible(true);
    }

    private void bukaServis() {
        new FormServis(petugas).setVisible(true);
    }

    private void bukaLaporan() {
        new FormLaporan().setVisible(true);
    }

    private void keluar() {
        new LoginForm().setVisible(true);
        dispose();
    }

    // ---------- Sidebar ----------

    private JPanel buatSidebar() {
        JPanel sisi = new JPanel();
        sisi.setBackground(Tema.NAVY);
        sisi.setLayout(new BoxLayout(sisi, BoxLayout.Y_AXIS));
        sisi.setBorder(BorderFactory.createEmptyBorder(26, 20, 22, 20));
        sisi.setPreferredSize(new Dimension(262, 0));

        sisi.add(logo());
        sisi.add(Box.createVerticalStrut(34));
        JLabel menu = new JLabel("MENU");
        menu.setFont(Tema.font(Font.BOLD, 11f));
        menu.setForeground(Tema.TEKS_REDUP);
        menu.setBorder(BorderFactory.createEmptyBorder(0, 14, 8, 0));
        menu.setAlignmentX(0f);
        sisi.add(menu);
        sisi.add(nav("Beranda", Tema.Ikon.BERANDA, true, () -> { }));
        sisi.add(Box.createVerticalStrut(4));
        sisi.add(nav("Data Pelanggan", Tema.Ikon.PELANGGAN, false, this::bukaPelanggan));
        sisi.add(Box.createVerticalStrut(4));
        sisi.add(nav("Data Item Servis", Tema.Ikon.ITEM, false, this::bukaItem));
        sisi.add(Box.createVerticalStrut(4));
        sisi.add(nav("Transaksi Servis", Tema.Ikon.SERVIS, false, this::bukaServis));
        sisi.add(Box.createVerticalStrut(4));
        sisi.add(nav("Laporan Rekap", Tema.Ikon.LAPORAN, false, this::bukaLaporan));
        sisi.add(Box.createVerticalGlue());
        sisi.add(kartuPetugas());
        sisi.add(Box.createVerticalStrut(10));
        sisi.add(nav("Keluar", Tema.Ikon.KELUAR, false, this::keluar));
        return sisi;
    }

    private JComponent logo() {
        JComponent l = new JComponent() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Tema.halus(g);
                g2.setColor(Tema.AKSEN);
                g2.fill(new RoundRectangle2D.Float(0, 0, 42, 42, 12, 12));
                Tema.gambar(g2, Tema.Ikon.ITEM, 7, 7, 28, Color.WHITE);
                g2.setColor(Color.WHITE);
                g2.setFont(Tema.font(Font.BOLD, 18f));
                g2.drawString("BengkelKu", 54, 19);
                g2.setColor(Tema.TEKS_PUDAR);
                g2.setFont(Tema.font(Font.PLAIN, 12f));
                g2.drawString("Sistem Servis Motor", 54, 37);
                g2.dispose();
            }
        };
        l.setPreferredSize(new Dimension(220, 44));
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        l.setAlignmentX(0f);
        return l;
    }

    private JComponent kartuPetugas() {
        String nama = petugas.getNama() == null ? "Petugas" : petugas.getNama();
        String inisial = nama.isEmpty() ? "?" : nama.substring(0, 1).toUpperCase();
        JComponent k = new JComponent() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Tema.halus(g);
                g2.setColor(Tema.NAVY_2);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 14, 14));
                g2.setColor(Tema.AKSEN);
                g2.fill(new Ellipse2D.Float(12, 12, 40, 40));
                g2.setColor(Color.WHITE);
                g2.setFont(Tema.font(Font.BOLD, 17f));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(inisial, 32 - fm.stringWidth(inisial) / 2, 32 + (fm.getAscent() - fm.getDescent()) / 2);
                g2.setFont(Tema.font(Font.BOLD, 13f));
                g2.drawString(potong(nama, g2.getFontMetrics(), getWidth() - 74), 64, 29);
                g2.setColor(Tema.TEKS_PUDAR);
                g2.setFont(Tema.font(Font.PLAIN, 12f));
                g2.drawString("Petugas aktif", 64, 46);
                g2.dispose();
            }
        };
        k.setPreferredSize(new Dimension(220, 64));
        k.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        k.setAlignmentX(0f);
        return k;
    }

    private static String potong(String teks, FontMetrics fm, int lebar) {
        if (fm.stringWidth(teks) <= lebar) {
            return teks;
        }
        String s = teks;
        while (s.length() > 1 && fm.stringWidth(s + "...") > lebar) {
            s = s.substring(0, s.length() - 1);
        }
        return s + "...";
    }

    /** Satu item navigasi sidebar. */
    private static final class ItemNav extends JComponent {
        private static final long serialVersionUID = 1L;
        private final String teks;
        private final Tema.Ikon ikon;
        private final boolean aktif;
        private boolean sorot;

        ItemNav(String teks, Tema.Ikon ikon, boolean aktif, Runnable aksi) {
            this.teks = teks;
            this.ikon = ikon;
            this.aktif = aktif;
            setPreferredSize(new Dimension(220, 44));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            setAlignmentX(0f);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    sorot = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    sorot = false;
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    aksi.run();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.halus(g);
            if (aktif) {
                g2.setColor(Tema.transparan(Tema.AKSEN, 40));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
                g2.setColor(Tema.AKSEN);
                g2.fill(new RoundRectangle2D.Float(0, 10, 4, getHeight() - 20, 4, 4));
            } else if (sorot) {
                g2.setColor(Tema.NAVY_2);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
            }
            Tema.gambar(g2, ikon, 14, 11, 22, aktif ? Tema.AKSEN : new Color(0xCBD5E1));
            g2.setFont(Tema.font(aktif ? Font.BOLD : Font.PLAIN, 14f));
            g2.setColor(aktif || sorot ? Color.WHITE : new Color(0xCBD5E1));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(teks, 48, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    private static JComponent nav(String teks, Tema.Ikon ikon, boolean aktif, Runnable aksi) {
        return new ItemNav(teks, ikon, aktif, aksi);
    }

    // ---------- Konten ----------

    private JPanel buatKonten() {
        JPanel konten = new JPanel(new BorderLayout(0, 20));
        konten.setBackground(Tema.LATAR);
        konten.setBorder(BorderFactory.createEmptyBorder(30, 34, 30, 34));

        String tanggal = LocalDate.now()
                .format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.forLanguageTag("id-ID")));
        JLabel sapa = new JLabel("Halo, " + petugas.getNama());
        sapa.setFont(Tema.font(Font.BOLD, 26f));
        sapa.setForeground(Tema.TEKS);
        JLabel hari = new JLabel(tanggal);
        hari.setForeground(Tema.TEKS_REDUP);
        JPanel salam = new JPanel();
        salam.setOpaque(false);
        salam.setLayout(new BoxLayout(salam, BoxLayout.Y_AXIS));
        salam.add(sapa);
        salam.add(hari);

        JPanel tengah = new JPanel(new BorderLayout(0, 22));
        tengah.setOpaque(false);
        tengah.add(banner(), BorderLayout.NORTH);

        JPanel kisi = new JPanel(new GridLayout(2, 2, 20, 20));
        kisi.setOpaque(false);
        kisi.add(new KartuPintas("Data Pelanggan", "Kelola pelanggan reguler dan member.",
                Tema.Ikon.PELANGGAN, this::bukaPelanggan));
        kisi.add(new KartuPintas("Data Item Servis", "Atur jasa servis dan stok sparepart.",
                Tema.Ikon.ITEM, this::bukaItem));
        kisi.add(new KartuPintas("Transaksi Servis", "Buat, selesaikan, dan batalkan servis.",
                Tema.Ikon.SERVIS, this::bukaServis));
        kisi.add(new KartuPintas("Laporan Rekap", "Rekap per periode, cetak, ekspor PDF.",
                Tema.Ikon.LAPORAN, this::bukaLaporan));
        tengah.add(kisi, BorderLayout.CENTER);

        konten.add(salam, BorderLayout.NORTH);
        konten.add(tengah, BorderLayout.CENTER);
        return konten;
    }

    private JComponent banner() {
        JComponent b = new JComponent() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Tema.halus(g);
                int w = getWidth();
                int h = getHeight();
                RoundRectangle2D.Float bentuk = new RoundRectangle2D.Float(0, 0, w, h, 22, 22);
                g2.clip(bentuk);
                g2.setPaint(new GradientPaint(0, 0, Tema.NAVY, w, h, new Color(0x334155)));
                g2.fill(bentuk);
                g2.setPaint(new RadialGradientPaint(w * 0.82f, h * 0.95f, w * 0.5f, new float[] {0f, 1f},
                        new Color[] {Tema.transparan(Tema.AKSEN, 110), Tema.transparan(Tema.AKSEN, 0)}));
                g2.fillRect(0, 0, w, h);
                g2.setColor(Tema.transparan(Color.WHITE, 10));
                g2.fill(new Ellipse2D.Float(w - 330, -120, 280, 280));

                g2.setColor(Tema.AKSEN);
                g2.setFont(Tema.font(Font.BOLD, 12f));
                g2.drawString("SISTEM INFORMASI BENGKEL", 32, 44);
                g2.setColor(Color.WHITE);
                g2.setFont(Tema.font(Font.BOLD, 26f));
                g2.drawString("Servis lebih cepat,", 32, 84);
                g2.drawString("laporan lebih rapi.", 32, 118);
                g2.setColor(new Color(0xCBD5E1));
                g2.setFont(Tema.font(Font.PLAIN, 13f));
                g2.drawString("Pilih menu di samping atau kartu di bawah untuk mulai bekerja.", 32, 148);

                float lebar = Math.min(300, w * 0.34f);
                Tema.gambarMotor(g2, w - lebar - 36, (h - lebar * 0.58f) / 2f, lebar, new Color(0xE2E8F0), Tema.AKSEN);
                g2.dispose();
            }
        };
        b.setPreferredSize(new Dimension(0, 176));
        return b;
    }

    /** Kartu pintasan ke salah satu form. */
    private static final class KartuPintas extends JComponent {
        private static final long serialVersionUID = 1L;
        private final String judul;
        private final String deskripsi;
        private final Tema.Ikon ikon;
        private boolean sorot;

        KartuPintas(String judul, String deskripsi, Tema.Ikon ikon, Runnable aksi) {
            this.judul = judul;
            this.deskripsi = deskripsi;
            this.ikon = ikon;
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    sorot = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    sorot = false;
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    aksi.run();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.halus(g);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(new Color(15, 23, 42, 10));
            g2.fill(new RoundRectangle2D.Float(1, 3, w - 2, h - 4, 22, 22));
            g2.setColor(Color.WHITE);
            g2.fill(new RoundRectangle2D.Float(2, 2, w - 4, h - 6, 18, 18));
            g2.setColor(sorot ? Tema.AKSEN : Tema.GARIS);
            g2.setStroke(new java.awt.BasicStroke(sorot ? 2f : 1f));
            g2.draw(new RoundRectangle2D.Float(2.5f, 2.5f, w - 5, h - 7, 18, 18));

            g2.setColor(sorot ? Tema.AKSEN : Tema.AKSEN_MUDA);
            g2.fill(new RoundRectangle2D.Float(24, (h - 56) / 2f - 2, 56, 56, 16, 16));
            Tema.gambar(g2, ikon, 36, (h - 56) / 2f + 10, 32, sorot ? Color.WHITE : Tema.AKSEN_GELAP);

            g2.setColor(Tema.TEKS);
            g2.setFont(Tema.font(Font.BOLD, 16f));
            g2.drawString(judul, 98, h / 2f - 4);
            g2.setColor(Tema.TEKS_REDUP);
            g2.setFont(Tema.font(Font.PLAIN, 13f));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(potong(deskripsi, fm, w - 98 - 24), 98, h / 2f + 18);
            g2.dispose();
        }
    }
}
