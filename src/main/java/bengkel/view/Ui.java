package bengkel.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.Image;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

/** Pembantu tampilan: dialog, komponen bergaya (kartu, header, tombol, tabel), dan penyusun form. */
final class Ui {

    private static final Set<String> KOLOM_KANAN = new HashSet<>(Arrays.asList(
            "Harga", "Stok", "Subtotal", "Jumlah", "Diskon", "Total", "Total Biaya", "Jumlah Servis", "Jumlah Item"));
    private static final Set<String> KOLOM_LENCANA = new HashSet<>(Arrays.asList("Status", "Jenis"));

    private Ui() {
    }

    // ---------- Dialog ----------

    static void info(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Untuk input salah atau aturan bisnis yang dilanggar. */
    static void peringatan(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    /** Untuk kegagalan sistem seperti MySQL tidak terhubung. */
    static void galat(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Terjadi Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    static boolean konfirmasi(Component induk, String pesan) {
        return JOptionPane.showConfirmDialog(induk, pesan, "Konfirmasi", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    static DefaultTableModel modelTabel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int baris, int kolomKe) {
                return false;
            }
        };
    }

    // ---------- Jendela ----------

    /** Ikon aplikasi (bilah judul dan taskbar). */
    static java.util.List<Image> ikonAplikasi() {
        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = Tema.halus(img.getGraphics());
        g2.setColor(Tema.AKSEN);
        g2.fill(new RoundRectangle2D.Float(2, 2, 60, 60, 16, 16));
        Tema.gambar(g2, Tema.Ikon.ITEM, 10, 10, 44, Color.WHITE);
        g2.dispose();
        return Arrays.asList((Image) img);
    }

    /** Mengatur ukuran jendela, dikecilkan bila layar tidak cukup. */
    static void ukuran(JFrame jendela, int lebar, int tinggi) {
        java.awt.Rectangle area = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        jendela.setSize(Math.min(lebar, area.width), Math.min(tinggi, area.height));
    }

    /** Menyiapkan jendela: ikon, latar, dan panel akar berpadding. Mengembalikan panel akar. */
    static JPanel akar(JFrame jendela) {
        jendela.setIconImages(ikonAplikasi());
        JPanel akar = new JPanel(new BorderLayout());
        akar.setBackground(Tema.LATAR);
        akar.setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));
        jendela.setContentPane(akar);
        return akar;
    }

    // ---------- Komponen bergaya ----------

    enum Gaya {
        UTAMA("utama"), SEKUNDER("sekunder"), BAHAYA("bahaya"), HANTU("hantu");

        private final String kode;

        Gaya(String kode) {
            this.kode = kode;
        }
    }

    static JButton tombol(String teks, Gaya gaya) {
        JButton b = new JButton(teks);
        b.putClientProperty("gaya", gaya.kode);
        return b;
    }

    static JLabel label(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(Tema.font(Font.BOLD, 12f));
        l.setForeground(Tema.TEKS_REDUP);
        return l;
    }

    static JLabel judulBagian(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(Tema.font(Font.BOLD, 15f));
        l.setForeground(Tema.TEKS);
        return l;
    }

    /** Panel kartu putih membulat dengan bayangan halus. */
    static final class Kartu extends JPanel {
        private static final long serialVersionUID = 1L;

        Kartu(LayoutManager tata, int padding) {
            super(tata);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(padding + 3, padding + 3, padding + 5, padding + 3));
        }

        private RoundRectangle2D.Float bentuk(float inset) {
            return new RoundRectangle2D.Float(3 + inset, 3 + inset, getWidth() - 6 - 2 * inset,
                    getHeight() - 8 - 2 * inset, Tema.RADIUS + 4, Tema.RADIUS + 4);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.halus(g);
            g2.setColor(new Color(15, 23, 42, 9));
            g2.fill(new RoundRectangle2D.Float(1, 3, getWidth() - 2, getHeight() - 4, Tema.RADIUS + 8, Tema.RADIUS + 8));
            g2.setColor(new Color(15, 23, 42, 14));
            g2.fill(new RoundRectangle2D.Float(2, 3, getWidth() - 4, getHeight() - 6, Tema.RADIUS + 6, Tema.RADIUS + 6));
            g2.setColor(Tema.KARTU);
            g2.fill(bentuk(0));
            g2.setColor(Tema.GARIS);
            g2.draw(bentuk(0.5f));
            g2.dispose();
        }

        @Override
        protected void paintChildren(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.clip(bentuk(1));
            super.paintChildren(g2);
            g2.dispose();
        }
    }

    static Kartu kartu(LayoutManager tata, int padding) {
        return new Kartu(tata, padding);
    }

    /** Judul halaman: lencana ikon oranye, judul besar, dan subjudul. */
    static JPanel header(String judul, String sub, Tema.Ikon ikon) {
        JPanel p = new JPanel(new BorderLayout(14, 0));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(0, 2, 18, 0));

        JComponent lencana = new JComponent() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Tema.halus(g);
                g2.setColor(Tema.AKSEN);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 14, 14));
                Tema.gambar(g2, ikon, 10, 10, getWidth() - 20, Color.WHITE);
                g2.dispose();
            }
        };
        lencana.setPreferredSize(new Dimension(48, 48));

        JLabel j = new JLabel(judul);
        j.setFont(Tema.font(Font.BOLD, 22f));
        j.setForeground(Tema.TEKS);
        JLabel s = new JLabel(sub);
        s.setForeground(Tema.TEKS_REDUP);
        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        teks.add(j);
        teks.add(s);

        JPanel kiri = new JPanel(new BorderLayout());
        kiri.setOpaque(false);
        kiri.add(lencana, BorderLayout.NORTH);
        p.add(kiri, BorderLayout.WEST);
        p.add(teks, BorderLayout.CENTER);
        return p;
    }

    /** Baris tombol sejajar (kiri atau kanan). */
    static JPanel deretan(int rata, JComponent... isi) {
        JPanel p = new JPanel(new FlowLayout(rata, 0, 0));
        p.setOpaque(false);
        for (int i = 0; i < isi.length; i++) {
            if (i > 0) {
                p.add(javax.swing.Box.createHorizontalStrut(8));
            }
            p.add(isi[i]);
        }
        return p;
    }

    /** Label kecil di atas sebuah komponen. */
    static JPanel bertumpuk(String teksLabel, JComponent isi) {
        JPanel p = new JPanel(new BorderLayout(0, 5));
        p.setOpaque(false);
        p.add(label(teksLabel), BorderLayout.NORTH);
        p.add(isi, BorderLayout.CENTER);
        return p;
    }

    /** Menyusun komponen mendatar, rata bawah, dengan jarak tetap. */
    static JPanel sejajarBawah(int jarak, Component... isi) {
        JPanel p = new JPanel(new java.awt.GridBagLayout());
        p.setOpaque(false);
        for (int i = 0; i < isi.length; i++) {
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = i;
            c.anchor = GridBagConstraints.SOUTH;
            c.insets = new Insets(0, i == 0 ? 0 : jarak, 0, 0);
            p.add(isi[i], c);
        }
        GridBagConstraints sisa = new GridBagConstraints();
        sisa.gridx = isi.length;
        sisa.weightx = 1;
        p.add(javax.swing.Box.createHorizontalGlue(), sisa);
        return p;
    }

    /** Angka ringkasan: judul kecil di atas nilai besar. */
    static JPanel statistik(String judul, JLabel nilai, boolean sorot) {
        nilai.setFont(Tema.font(Font.BOLD, sorot ? 22f : 17f));
        nilai.setForeground(sorot ? Tema.AKSEN_GELAP : Tema.TEKS);
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(label(judul));
        p.add(nilai);
        return p;
    }

    // ---------- Penyusun form ----------

    /** Menambah pasangan "label di atas, isian di bawah" pada panel ber-GridBagLayout. */
    static void sel(JPanel panel, int kolom, int baris, String label, Component isian, int lebar) {
        GridBagConstraints l = new GridBagConstraints();
        l.gridx = kolom;
        l.gridy = baris * 2;
        l.gridwidth = lebar;
        l.weightx = 1;
        l.anchor = GridBagConstraints.WEST;
        l.fill = GridBagConstraints.HORIZONTAL;
        l.insets = new Insets(baris == 0 ? 0 : 14, kolom == 0 ? 0 : 16, 5, 0);
        panel.add(label(label), l);

        GridBagConstraints f = new GridBagConstraints();
        f.gridx = kolom;
        f.gridy = baris * 2 + 1;
        f.gridwidth = lebar;
        f.weightx = 1;
        f.fill = GridBagConstraints.HORIZONTAL;
        f.insets = new Insets(0, kolom == 0 ? 0 : 16, 0, 0);
        panel.add(isian, f);
    }

    /** Satu kolom: label di atas isian. */
    static void baris(JPanel panel, int nomor, String label, Component isian) {
        sel(panel, 0, nomor, label, isian, 1);
    }

    // ---------- Tabel ----------

    private static String namaKolom(JTable t, int kolom) {
        return t.getColumnName(kolom);
    }

    private static final class SelRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object nilai, boolean dipilih, boolean fokus,
                int baris, int kolom) {
            super.getTableCellRendererComponent(t, nilai, dipilih, false, baris, kolom);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            setForeground(Tema.TEKS);
            setBackground(dipilih ? Tema.AKSEN_MUDA : baris % 2 == 0 ? Tema.KARTU : new Color(0xF8FAFC));
            setHorizontalAlignment(KOLOM_KANAN.contains(namaKolom(t, kolom)) ? SwingConstants.RIGHT : SwingConstants.LEFT);
            return this;
        }
    }

    private static final class LencanaRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object nilai, boolean dipilih, boolean fokus,
                int baris, int kolom) {
            super.getTableCellRendererComponent(t, nilai, dipilih, false, baris, kolom);
            setBackground(dipilih ? Tema.AKSEN_MUDA : baris % 2 == 0 ? Tema.KARTU : new Color(0xF8FAFC));
            return this;
        }

        private static Color[] warna(String teks) {
            switch (teks.toUpperCase()) {
                case "PROSES":
                    return new Color[] {new Color(0xFEF3C7), new Color(0xB45309)};
                case "SELESAI":
                    return new Color[] {new Color(0xDCFCE7), new Color(0x15803D)};
                case "BATAL":
                    return new Color[] {new Color(0xFEE2E2), new Color(0xB91C1C)};
                case "MEMBER":
                    return new Color[] {new Color(0xFED7AA), new Color(0xC2410C)};
                case "JASA":
                    return new Color[] {new Color(0xDBEAFE), new Color(0x1D4ED8)};
                case "SPAREPART":
                    return new Color[] {new Color(0xEDE9FE), new Color(0x6D28D9)};
                default:
                    return new Color[] {new Color(0xE2E8F0), new Color(0x475569)};
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.halus(g);
            g2.setColor(getBackground());
            g2.fillRect(0, 0, getWidth(), getHeight());
            String teks = getText();
            if (teks != null && !teks.isEmpty()) {
                Color[] w = warna(teks);
                g2.setFont(Tema.font(Font.BOLD, 11f));
                FontMetrics fm = g2.getFontMetrics();
                int tinggi = 22;
                int lebar = fm.stringWidth(teks) + 22;
                int y = (getHeight() - tinggi) / 2;
                g2.setColor(w[0]);
                g2.fill(new RoundRectangle2D.Float(12, y, lebar, tinggi, tinggi, tinggi));
                g2.setColor(w[1]);
                g2.drawString(teks, 23, y + (tinggi - fm.getHeight()) / 2 + fm.getAscent());
            }
            g2.dispose();
        }
    }

    private static final class HeaderRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object nilai, boolean dipilih, boolean fokus,
                int baris, int kolom) {
            super.getTableCellRendererComponent(t, nilai == null ? "" : nilai.toString().toUpperCase(), false, false,
                    baris, kolom);
            setOpaque(true);
            setBackground(new Color(0xF8FAFC));
            setForeground(Tema.TEKS_REDUP);
            setFont(Tema.font(Font.BOLD, 11f));
            setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.GARIS),
                    BorderFactory.createEmptyBorder(0, 12, 0, 12)));
            setHorizontalAlignment(KOLOM_KANAN.contains(namaKolom(t, kolom)) ? SwingConstants.RIGHT : SwingConstants.LEFT);
            return this;
        }
    }

    /** Memberi tabel tampilan modern: baris tinggi, tanpa garis kisi, header lembut, dan lencana status. */
    static void gayaTabel(JTable t) {
        t.setRowHeight(38);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFillsViewportHeight(true);
        t.setBackground(Tema.KARTU);
        t.setForeground(Tema.TEKS);
        t.setSelectionBackground(Tema.AKSEN_MUDA);
        t.setSelectionForeground(Tema.TEKS);
        t.setDefaultRenderer(Object.class, new SelRenderer());
        for (int i = 0; i < t.getColumnCount(); i++) {
            if (KOLOM_LENCANA.contains(namaKolom(t, i))) {
                t.getColumnModel().getColumn(i).setCellRenderer(new LencanaRenderer());
            }
        }
        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setDefaultRenderer(new HeaderRenderer());
        h.setPreferredSize(new Dimension(0, 38));
    }

    /** Membungkus tabel dalam scroll pane tanpa bingkai. */
    static JScrollPane gulir(JTable t) {
        gayaTabel(t);
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setViewportBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Tema.KARTU);
        JPanel sudut = new JPanel();
        sudut.setBackground(new Color(0xF8FAFC));
        sp.setCorner(ScrollPaneConstants.UPPER_RIGHT_CORNER, sudut);
        return sp;
    }
}
