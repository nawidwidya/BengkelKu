package bengkel.view;

import java.awt.AWTEvent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GraphicsEnvironment;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.FocusEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Arrays;
import java.util.Collections;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.JRootPane;
import javax.swing.JSpinner;
import javax.swing.UIManager;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.plaf.BorderUIResource;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxRenderer;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.BasicPasswordFieldUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicSpinnerUI;
import javax.swing.plaf.basic.BasicTextFieldUI;
import javax.swing.plaf.basic.ComboPopup;
import javax.swing.text.JTextComponent;

/**
 * Tema tampilan modern untuk seluruh aplikasi (Swing murni, tanpa library tambahan).
 * Panggil {@link #pasang()} sekali di awal program; semua tombol, kolom isian, combo box,
 * spinner, scrollbar, dan dialog otomatis memakai gaya ini.
 */
public final class Tema {

    // ---------- Palet warna ----------
    public static final Color LATAR = new Color(0xF1F5F9);
    public static final Color KARTU = Color.WHITE;
    public static final Color GARIS = new Color(0xE2E8F0);
    public static final Color GARIS_ISIAN = new Color(0xCBD5E1);
    public static final Color TEKS = new Color(0x0F172A);
    public static final Color TEKS_REDUP = new Color(0x64748B);
    public static final Color TEKS_PUDAR = new Color(0x94A3B8);
    public static final Color NAVY = new Color(0x0F172A);
    public static final Color NAVY_2 = new Color(0x1E293B);
    public static final Color NAVY_3 = new Color(0x334155);
    public static final Color AKSEN = new Color(0xF97316);
    public static final Color AKSEN_GELAP = new Color(0xEA580C);
    public static final Color AKSEN_MUDA = new Color(0xFFEDD5);
    public static final Color HIJAU = new Color(0x16A34A);
    public static final Color MERAH = new Color(0xDC2626);
    public static final Color KUNING = new Color(0xD97706);
    public static final Color BIRU = new Color(0x2563EB);

    static final int RADIUS = 12;

    private static final String KELUARGA = pilihKeluarga();

    private Tema() {
    }

    private static String pilihKeluarga() {
        String[] kandidat = {"Segoe UI", "Inter", "SF Pro Text", "Helvetica Neue", "Noto Sans", "Ubuntu", "DejaVu Sans"};
        String[] ada = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (String k : kandidat) {
            if (Arrays.asList(ada).contains(k)) {
                return k;
            }
        }
        return Font.SANS_SERIF;
    }

    public static Font font(int gaya, float ukuran) {
        return new Font(KELUARGA, gaya, 1).deriveFont(gaya, ukuran);
    }

    static Color transparan(Color c, int alfa) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), alfa);
    }

    static Graphics2D halus(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g2;
    }

    // ---------- Pemasangan tema ----------

    public static void pasang() {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        UIManager.put("swing.boldMetal", Boolean.FALSE);
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // Tampilan bawaan tetap dipakai bila look and feel tidak tersedia.
        }

        Font dasar = font(Font.PLAIN, 13f);
        for (Object kunci : Collections.list(UIManager.getDefaults().keys())) {
            if (kunci instanceof String && ((String) kunci).endsWith(".font")) {
                UIManager.put(kunci, new FontUIResource(dasar));
            }
        }

        UIManager.put("control", LATAR);
        UIManager.put("Panel.background", LATAR);
        UIManager.put("Label.foreground", TEKS);
        UIManager.put("OptionPane.background", KARTU);
        UIManager.put("OptionPane.messageForeground", TEKS);
        UIManager.put("OptionPane.messageFont", font(Font.PLAIN, 14f));
        UIManager.put("OptionPane.buttonAreaBorder", BorderFactory.createEmptyBorder(8, 12, 14, 12));
        UIManager.put("OptionPane.border", BorderFactory.createEmptyBorder(18, 18, 4, 18));
        UIManager.put("OptionPane.yesButtonText", "Ya");
        UIManager.put("OptionPane.noButtonText", "Tidak");
        UIManager.put("OptionPane.okButtonText", "OK");
        UIManager.put("OptionPane.cancelButtonText", "Batal");
        UIManager.put("OptionPane.informationIcon", new IkonPesan('i', BIRU));
        UIManager.put("OptionPane.warningIcon", new IkonPesan('!', KUNING));
        UIManager.put("OptionPane.errorIcon", new IkonPesan('x', MERAH));
        UIManager.put("OptionPane.questionIcon", new IkonPesan('?', BIRU));

        UIManager.put("TextField.foreground", TEKS);
        UIManager.put("TextField.background", Color.WHITE);
        UIManager.put("TextField.inactiveForeground", TEKS_PUDAR);
        UIManager.put("TextField.selectionBackground", AKSEN);
        UIManager.put("TextField.selectionForeground", Color.WHITE);
        UIManager.put("TextField.caretForeground", TEKS);
        UIManager.put("PasswordField.foreground", TEKS);
        UIManager.put("PasswordField.background", Color.WHITE);
        UIManager.put("PasswordField.selectionBackground", AKSEN);
        UIManager.put("PasswordField.selectionForeground", Color.WHITE);
        UIManager.put("PasswordField.caretForeground", TEKS);
        UIManager.put("FormattedTextField.foreground", TEKS);
        UIManager.put("FormattedTextField.selectionBackground", AKSEN);
        UIManager.put("FormattedTextField.selectionForeground", Color.WHITE);
        UIManager.put("Spinner.background", Color.WHITE);
        UIManager.put("Spinner.foreground", TEKS);
        UIManager.put("FormattedTextField.background", Color.WHITE);
        UIManager.put("FormattedTextField.inactiveBackground", Color.WHITE);
        UIManager.put("OptionPane.messageAreaBorder", BorderFactory.createEmptyBorder(6, 6, 6, 20));
        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("ComboBox.foreground", TEKS);
        UIManager.put("ComboBox.selectionBackground", AKSEN_MUDA);
        UIManager.put("ComboBox.selectionForeground", TEKS);
        UIManager.put("ComboBox.disabledForeground", TEKS_PUDAR);
        UIManager.put("List.selectionBackground", AKSEN_MUDA);
        UIManager.put("List.selectionForeground", TEKS);
        UIManager.put("ScrollPane.border", BorderFactory.createEmptyBorder());
        UIManager.put("Viewport.background", KARTU);
        UIManager.put("SplitPane.border", BorderFactory.createEmptyBorder());
        UIManager.put("SplitPaneDivider.border", BorderFactory.createEmptyBorder());
        UIManager.put("ToolTip.background", NAVY);
        UIManager.put("ToolTip.foreground", Color.WHITE);
        UIManager.put("ToolTip.border", BorderFactory.createEmptyBorder(5, 8, 5, 8));

        UIManager.put("TextField.border", new BorderUIResource(new IsianBorder(8, 12, 8, 12)));
        UIManager.put("PasswordField.border", new BorderUIResource(new IsianBorder(8, 12, 8, 12)));
        UIManager.put("Spinner.border", new BorderUIResource(new IsianBorder(2, 8, 2, 4)));

        UIManager.put("ButtonUI", TombolUI.class.getName());
        UIManager.put("TextFieldUI", IsianUI.class.getName());
        UIManager.put("PasswordFieldUI", SandiUI.class.getName());
        UIManager.put("ComboBoxUI", KomboUI.class.getName());
        UIManager.put("SpinnerUI", PutarUI.class.getName());
        UIManager.put("ScrollBarUI", GulirUI.class.getName());

        // Bingkai fokus ikut digambar ulang saat fokus berpindah.
        Toolkit.getDefaultToolkit().addAWTEventListener(ev -> {
            if (ev instanceof FocusEvent) {
                for (Component x = ((FocusEvent) ev).getComponent(); x != null && !(x instanceof JRootPane);
                        x = x.getParent()) {
                    if (x instanceof JTextComponent || x instanceof JSpinner || x instanceof JComboBox) {
                        x.repaint();
                    }
                }
            }
        }, AWTEvent.FOCUS_EVENT_MASK);
    }

    // ---------- Latar bulat dan petunjuk isian ----------

    static void latarBulat(Graphics g, JComponent c) {
        Graphics2D g2 = halus(g);
        boolean aktif = c.isEnabled() && (!(c instanceof JTextComponent) || ((JTextComponent) c).isEditable());
        g2.setColor(aktif ? Color.WHITE : new Color(0xF1F5F9));
        g2.fill(new RoundRectangle2D.Float(0, 0, c.getWidth(), c.getHeight(), RADIUS, RADIUS));
        g2.dispose();
    }

    static void petunjuk(Graphics g, JTextComponent c) {
        Object p = c.getClientProperty("placeholder");
        if (p instanceof String && c.getText().isEmpty()) {
            Graphics2D g2 = halus(g);
            g2.setFont(c.getFont());
            g2.setColor(TEKS_PUDAR);
            FontMetrics fm = g2.getFontMetrics();
            Insets in = c.getInsets();
            g2.drawString((String) p, in.left, (c.getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    // ---------- Border kolom isian ----------

    /** Bingkai membulat; berubah menjadi oranye saat komponen sedang difokus. */
    public static class IsianBorder extends AbstractBorder {
        private static final long serialVersionUID = 1L;
        private final Insets sisi;

        public IsianBorder(int atas, int kiri, int bawah, int kanan) {
            sisi = new Insets(atas, kiri, bawah, kanan);
        }

        private static boolean fokus(Component c) {
            if (c instanceof JSpinner) {
                JComponent e = ((JSpinner) c).getEditor();
                return e instanceof JSpinner.DefaultEditor && ((JSpinner.DefaultEditor) e).getTextField().hasFocus();
            }
            if (c instanceof JComboBox) {
                return c.hasFocus() || ((JComboBox<?>) c).isPopupVisible();
            }
            return c.hasFocus();
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = halus(g);
            boolean f = fokus(c);
            float tebal = f ? 2f : 1f;
            g2.setStroke(new BasicStroke(tebal));
            g2.setColor(f ? AKSEN : (c.isEnabled() ? GARIS_ISIAN : GARIS));
            float o = tebal / 2f;
            g2.draw(new RoundRectangle2D.Float(x + o, y + o, w - tebal, h - tebal, RADIUS, RADIUS));
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(sisi.top, sisi.left, sisi.bottom, sisi.right);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets i) {
            i.set(sisi.top, sisi.left, sisi.bottom, sisi.right);
            return i;
        }
    }

    // ---------- Tombol ----------

    /** Tombol datar membulat. Gaya dibaca dari client property "gaya": utama, bahaya, hantu, atau sekunder. */
    public static class TombolUI extends BasicButtonUI {
        public static ComponentUI createUI(JComponent c) {
            return new TombolUI();
        }

        @Override
        protected void installDefaults(AbstractButton b) {
            super.installDefaults(b);
            b.setOpaque(false);
            b.setFocusPainted(false);
            b.setRolloverEnabled(true);
            b.setContentAreaFilled(false);
            b.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
            b.setFont(font(Font.BOLD, 13f));
            b.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        }

        private static String gaya(AbstractButton b) {
            Object p = b.getClientProperty("gaya");
            if (p instanceof String) {
                return (String) p;
            }
            JRootPane akar = b.getRootPane();
            return akar != null && akar.getDefaultButton() == b ? "utama" : "sekunder";
        }

        @Override
        public void paint(Graphics g, JComponent c) {
            AbstractButton b = (AbstractButton) c;
            ButtonModel m = b.getModel();
            String gaya = gaya(b);
            Color latar;
            Color huruf;
            Color garis = null;
            switch (gaya) {
                case "utama":
                    latar = m.isPressed() ? new Color(0xC2410C) : m.isRollover() ? AKSEN_GELAP : AKSEN;
                    huruf = Color.WHITE;
                    break;
                case "bahaya":
                    latar = m.isPressed() ? new Color(0xFECACA) : m.isRollover() ? new Color(0xFEE2E2) : Color.WHITE;
                    huruf = MERAH;
                    garis = new Color(0xFCA5A5);
                    break;
                case "hantu":
                    latar = m.isPressed() ? new Color(0xE2E8F0) : m.isRollover() ? new Color(0xF1F5F9)
                            : transparan(Color.WHITE, 0);
                    huruf = TEKS_REDUP;
                    break;
                default:
                    latar = m.isPressed() ? new Color(0xE2E8F0) : m.isRollover() ? new Color(0xF8FAFC) : Color.WHITE;
                    huruf = TEKS;
                    garis = GARIS_ISIAN;
                    break;
            }
            if (!b.isEnabled()) {
                latar = new Color(0xE2E8F0);
                huruf = TEKS_PUDAR;
                garis = null;
            }
            Graphics2D g2 = halus(g);
            int w = c.getWidth();
            int h = c.getHeight();
            g2.setColor(latar);
            g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 10, 10));
            if (garis != null) {
                g2.setColor(garis);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1, h - 1, 10, 10));
            }
            g2.setFont(b.getFont());
            FontMetrics fm = g2.getFontMetrics();
            String teks = b.getText() == null ? "" : b.getText();
            Icon ikon = b.getIcon();
            int lebarIkon = ikon == null ? 0 : ikon.getIconWidth() + (teks.isEmpty() ? 0 : 8);
            int lebarTeks = fm.stringWidth(teks);
            int x = (w - lebarIkon - lebarTeks) / 2;
            if (ikon != null) {
                ikon.paintIcon(b, g2, x, (h - ikon.getIconHeight()) / 2);
                x += lebarIkon;
            }
            g2.setColor(huruf);
            g2.drawString(teks, x, (h - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }

        @Override
        public Dimension getPreferredSize(JComponent c) {
            Dimension d = super.getPreferredSize(c);
            return new Dimension(Math.max(d.width, 44), Math.max(d.height, 36));
        }
    }

    // ---------- Kolom isian ----------

    /** Kolom teks dengan latar membulat dan teks petunjuk (client property "placeholder"). */
    public static class IsianUI extends BasicTextFieldUI {
        public static ComponentUI createUI(JComponent c) {
            return new IsianUI();
        }

        @Override
        protected void installDefaults() {
            super.installDefaults();
            getComponent().setOpaque(false);
        }

        @Override
        protected void paintSafely(Graphics g) {
            latarBulat(g, getComponent());
            super.paintSafely(g);
            petunjuk(g, getComponent());
        }
    }

    /** Kolom password dengan latar membulat. */
    public static class SandiUI extends BasicPasswordFieldUI {
        public static ComponentUI createUI(JComponent c) {
            return new SandiUI();
        }

        @Override
        protected void installDefaults() {
            super.installDefaults();
            getComponent().setOpaque(false);
        }

        @Override
        protected void paintSafely(Graphics g) {
            latarBulat(g, getComponent());
            super.paintSafely(g);
            petunjuk(g, getComponent());
        }
    }

    // ---------- Combo box ----------

    /** Combo box datar dengan panah chevron dan daftar pilihan berpadding. */
    public static class KomboUI extends BasicComboBoxUI {
        public static ComponentUI createUI(JComponent c) {
            return new KomboUI();
        }

        @Override
        protected void installDefaults() {
            super.installDefaults();
            comboBox.setOpaque(false);
            comboBox.setBorder(new IsianBorder(8, 12, 8, 2));
        }

        @Override
        public void paint(Graphics g, JComponent c) {
            latarBulat(g, c);
            super.paint(g, c);
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, java.awt.Rectangle bounds, boolean hasFocus) {
            // Latar sudah digambar oleh paint().
        }

        @Override
        public void paintCurrentValue(Graphics g, java.awt.Rectangle bounds, boolean hasFocus) {
            javax.swing.ListCellRenderer<Object> r = comboBox.getRenderer();
            Component c = r.getListCellRendererComponent(listBox, comboBox.getSelectedItem(), -1, false, false);
            c.setFont(comboBox.getFont());
            c.setForeground(comboBox.isEnabled() ? TEKS : TEKS_PUDAR);
            if (c instanceof JComponent) {
                ((JComponent) c).setOpaque(false);
            }
            currentValuePane.paintComponent(g, c, comboBox, bounds.x, bounds.y, bounds.width, bounds.height,
                    c instanceof javax.swing.JPanel);
        }

        @Override
        protected JButton createArrowButton() {
            JButton b = new JButton() {
                private static final long serialVersionUID = 1L;

                @Override
                public void paint(Graphics g) {
                    Graphics2D g2 = halus(g);
                    g2.setColor(TEKS_REDUP);
                    g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    int cx = getWidth() / 2;
                    int cy = getHeight() / 2;
                    g2.drawPolyline(new int[] {cx - 4, cx, cx + 4}, new int[] {cy - 2, cy + 2, cy - 2}, 3);
                    g2.dispose();
                }
            };
            b.setBorder(BorderFactory.createEmptyBorder());
            b.setFocusable(false);
            b.setContentAreaFilled(false);
            b.setPreferredSize(new Dimension(28, 28));
            return b;
        }

        @Override
        protected ComboPopup createPopup() {
            return new BasicComboPopup(comboBox) {
                private static final long serialVersionUID = 1L;

                @Override
                protected void configurePopup() {
                    super.configurePopup();
                    setBorder(BorderFactory.createLineBorder(GARIS_ISIAN));
                }
            };
        }

        @Override
        protected javax.swing.ListCellRenderer<Object> createRenderer() {
            return new BasicComboBoxRenderer.UIResource() {
                private static final long serialVersionUID = 1L;

                @Override
                public Component getListCellRendererComponent(JList<?> list, Object nilai, int indeks,
                        boolean dipilih, boolean fokus) {
                    super.getListCellRendererComponent(list, nilai, indeks, dipilih, fokus);
                    if (indeks < 0) {
                        setBorder(BorderFactory.createEmptyBorder());
                    } else {
                        setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 12));
                        setBackground(dipilih ? AKSEN_MUDA : Color.WHITE);
                        setForeground(TEKS);
                    }
                    return this;
                }
            };
        }
    }

    // ---------- Spinner ----------

    /** Spinner dengan latar membulat. */
    public static class PutarUI extends BasicSpinnerUI {
        public static ComponentUI createUI(JComponent c) {
            return new PutarUI();
        }

        @Override
        protected void installDefaults() {
            super.installDefaults();
            spinner.setOpaque(false);
            JComponent e = spinner.getEditor();
            e.setOpaque(false);
            if (e instanceof JSpinner.DefaultEditor) {
                javax.swing.JFormattedTextField tf = ((JSpinner.DefaultEditor) e).getTextField();
                tf.setBorder(BorderFactory.createEmptyBorder(6, 4, 6, 4));
                tf.setOpaque(false);
                tf.setBackground(Color.WHITE);
            }
        }

        @Override
        public void update(Graphics g, JComponent c) {
            latarBulat(g, c);
            paint(g, c);
        }

        private static Component datar(Component tombol) {
            if (tombol instanceof JComponent) {
                ((JComponent) tombol).setBorder(BorderFactory.createEmptyBorder());
                tombol.setBackground(Color.WHITE);
            }
            return tombol;
        }

        @Override
        protected Component createNextButton() {
            return datar(super.createNextButton());
        }

        @Override
        protected Component createPreviousButton() {
            return datar(super.createPreviousButton());
        }
    }

    // ---------- Scrollbar ----------

    /** Scrollbar tipis tanpa tombol panah. */
    public static class GulirUI extends BasicScrollBarUI {
        public static ComponentUI createUI(JComponent c) {
            return new GulirUI();
        }

        private static JButton nol() {
            JButton b = new JButton();
            Dimension d = new Dimension(0, 0);
            b.setPreferredSize(d);
            b.setMinimumSize(d);
            b.setMaximumSize(d);
            return b;
        }

        @Override
        protected JButton createDecreaseButton(int orientasi) {
            return nol();
        }

        @Override
        protected JButton createIncreaseButton(int orientasi) {
            return nol();
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, java.awt.Rectangle r) {
            // Trek dibiarkan transparan.
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, java.awt.Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            Graphics2D g2 = halus(g);
            g2.setColor(isDragging ? TEKS_PUDAR : isThumbRollover() ? new Color(0xA8B3C4) : GARIS_ISIAN);
            g2.fill(new RoundRectangle2D.Float(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8));
            g2.dispose();
        }

        @Override
        public Dimension getPreferredSize(JComponent c) {
            return new Dimension(12, 12);
        }
    }

    // ---------- Ikon dialog ----------

    private static final class IkonPesan implements Icon {
        private final char simbol;
        private final Color warna;

        IkonPesan(char simbol, Color warna) {
            this.simbol = simbol;
            this.warna = warna;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = halus(g);
            g2.setColor(transparan(warna, 30));
            g2.fill(new Ellipse2D.Float(x, y, 44, 44));
            g2.setColor(warna);
            g2.fill(new Ellipse2D.Float(x + 6, y + 6, 32, 32));
            g2.setColor(Color.WHITE);
            if (simbol == 'x') {
                g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Line2D.Float(x + 16, y + 16, x + 28, y + 28));
                g2.draw(new Line2D.Float(x + 28, y + 16, x + 16, y + 28));
            } else {
                g2.setFont(font(Font.BOLD, 20f));
                FontMetrics fm = g2.getFontMetrics();
                String s = String.valueOf(simbol);
                g2.drawString(s, x + 22 - fm.stringWidth(s) / 2, y + 22 + (fm.getAscent() - fm.getDescent()) / 2);
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 44;
        }

        @Override
        public int getIconHeight() {
            return 44;
        }
    }

    // ---------- Ikon vektor ----------

    /** Ikon garis yang digambar dengan Java2D. */
    public enum Ikon {
        BERANDA, PELANGGAN, ITEM, SERVIS, LAPORAN, KELUAR
    }

    static void gambar(Graphics2D g2, Ikon ikon, float x, float y, float s, Color warna) {
        g2.setColor(warna);
        g2.setStroke(new BasicStroke(Math.max(1.6f, s / 12f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (ikon) {
            case BERANDA: {
                Path2D atap = new Path2D.Float();
                atap.moveTo(x + 0.12f * s, y + 0.48f * s);
                atap.lineTo(x + 0.5f * s, y + 0.14f * s);
                atap.lineTo(x + 0.88f * s, y + 0.48f * s);
                g2.draw(atap);
                Path2D badan = new Path2D.Float();
                badan.moveTo(x + 0.22f * s, y + 0.42f * s);
                badan.lineTo(x + 0.22f * s, y + 0.84f * s);
                badan.lineTo(x + 0.78f * s, y + 0.84f * s);
                badan.lineTo(x + 0.78f * s, y + 0.42f * s);
                g2.draw(badan);
                g2.draw(new Line2D.Float(x + 0.43f * s, y + 0.84f * s, x + 0.43f * s, y + 0.6f * s));
                g2.draw(new Line2D.Float(x + 0.57f * s, y + 0.84f * s, x + 0.57f * s, y + 0.6f * s));
                g2.draw(new Line2D.Float(x + 0.43f * s, y + 0.6f * s, x + 0.57f * s, y + 0.6f * s));
                break;
            }
            case PELANGGAN:
                g2.draw(new Ellipse2D.Float(x + 0.34f * s, y + 0.14f * s, 0.32f * s, 0.32f * s));
                g2.draw(new Arc2D.Float(x + 0.16f * s, y + 0.56f * s, 0.68f * s, 0.7f * s, 0, 180, Arc2D.OPEN));
                break;
            case ITEM: {
                float cx = x + 0.5f * s;
                float cy = y + 0.5f * s;
                g2.draw(new Ellipse2D.Float(cx - 0.27f * s, cy - 0.27f * s, 0.54f * s, 0.54f * s));
                g2.draw(new Ellipse2D.Float(cx - 0.1f * s, cy - 0.1f * s, 0.2f * s, 0.2f * s));
                for (int i = 0; i < 8; i++) {
                    double a = Math.PI / 4 * i;
                    float dx = (float) Math.cos(a);
                    float dy = (float) Math.sin(a);
                    g2.draw(new Line2D.Float(cx + dx * 0.3f * s, cy + dy * 0.3f * s,
                            cx + dx * 0.42f * s, cy + dy * 0.42f * s));
                }
                break;
            }
            case SERVIS:
                g2.draw(new RoundRectangle2D.Float(x + 0.22f * s, y + 0.16f * s, 0.56f * s, 0.72f * s,
                        0.1f * s, 0.1f * s));
                g2.draw(new RoundRectangle2D.Float(x + 0.38f * s, y + 0.08f * s, 0.24f * s, 0.14f * s,
                        0.05f * s, 0.05f * s));
                g2.draw(new Line2D.Float(x + 0.34f * s, y + 0.44f * s, x + 0.66f * s, y + 0.44f * s));
                g2.draw(new Line2D.Float(x + 0.34f * s, y + 0.58f * s, x + 0.66f * s, y + 0.58f * s));
                g2.draw(new Line2D.Float(x + 0.34f * s, y + 0.72f * s, x + 0.54f * s, y + 0.72f * s));
                break;
            case LAPORAN:
                g2.draw(new Line2D.Float(x + 0.16f * s, y + 0.14f * s, x + 0.16f * s, y + 0.84f * s));
                g2.draw(new Line2D.Float(x + 0.16f * s, y + 0.84f * s, x + 0.88f * s, y + 0.84f * s));
                g2.draw(new RoundRectangle2D.Float(x + 0.3f * s, y + 0.52f * s, 0.12f * s, 0.24f * s, 3, 3));
                g2.draw(new RoundRectangle2D.Float(x + 0.5f * s, y + 0.34f * s, 0.12f * s, 0.42f * s, 3, 3));
                g2.draw(new RoundRectangle2D.Float(x + 0.7f * s, y + 0.2f * s, 0.12f * s, 0.56f * s, 3, 3));
                break;
            default: {
                Path2D pintu = new Path2D.Float();
                pintu.moveTo(x + 0.46f * s, y + 0.18f * s);
                pintu.lineTo(x + 0.22f * s, y + 0.18f * s);
                pintu.lineTo(x + 0.22f * s, y + 0.82f * s);
                pintu.lineTo(x + 0.46f * s, y + 0.82f * s);
                g2.draw(pintu);
                g2.draw(new Line2D.Float(x + 0.4f * s, y + 0.5f * s, x + 0.82f * s, y + 0.5f * s));
                Path2D panah = new Path2D.Float();
                panah.moveTo(x + 0.68f * s, y + 0.36f * s);
                panah.lineTo(x + 0.82f * s, y + 0.5f * s);
                panah.lineTo(x + 0.68f * s, y + 0.64f * s);
                g2.draw(panah);
                break;
            }
        }
    }

    /** Ikon Swing dari {@link Ikon}. */
    public static Icon ikon(Ikon ikon, int ukuran, Color warna) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = halus(g);
                gambar(g2, ikon, x, y, ukuran, warna);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return ukuran;
            }

            @Override
            public int getIconHeight() {
                return ukuran;
            }
        };
    }

    /** Gambar sepeda motor bergaya sport pada kotak lebar w (tinggi proporsional 0,58 w). */
    static void gambarMotor(Graphics2D g2, float x, float y, float w, Color garis, Color aksen) {
        float k = w / 300f;
        g2.translate(x, y);
        g2.scale(k, k);
        BasicStroke bulat4 = new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
        // Roda belakang dan depan
        for (float cx : new float[] {60f, 240f}) {
            g2.setColor(garis);
            g2.setStroke(new BasicStroke(11f));
            g2.draw(new Ellipse2D.Float(cx - 36, 84, 72, 72));
            g2.setStroke(new BasicStroke(2f));
            g2.draw(new Ellipse2D.Float(cx - 20, 100, 40, 40));
            for (int i = 0; i < 3; i++) {
                double a = Math.PI / 3 * i;
                float dx = (float) (Math.cos(a) * 20);
                float dy = (float) (Math.sin(a) * 20);
                g2.draw(new Line2D.Float(cx - dx, 120 - dy, cx + dx, 120 + dy));
            }
            g2.fill(new Ellipse2D.Float(cx - 5, 115, 10, 10));
        }
        // Lengan ayun dan knalpot
        g2.setStroke(new BasicStroke(7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Line2D.Float(60, 120, 128, 114));
        g2.setStroke(new BasicStroke(9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Line2D.Float(132, 130, 102, 135));
        // Mesin
        g2.setColor(transparan(garis, 60));
        g2.fill(new RoundRectangle2D.Float(120, 88, 58, 42, 10, 10));
        g2.setColor(garis);
        g2.setStroke(bulat4);
        g2.draw(new RoundRectangle2D.Float(120, 88, 58, 42, 10, 10));
        g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < 3; i++) {
            g2.draw(new Line2D.Float(134 + i * 14, 97, 134 + i * 14, 119));
        }
        // Jok, peredam belakang, pijakan
        g2.setStroke(new BasicStroke(12f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Line2D.Float(64, 82, 124, 80));
        g2.setStroke(bulat4);
        g2.draw(new Line2D.Float(80, 88, 96, 112));
        g2.draw(new Line2D.Float(150, 134, 164, 134));
        // Garpu, spakbor, dan stang
        g2.setStroke(new BasicStroke(7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Line2D.Float(240, 120, 210, 54));
        g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Arc2D.Float(194, 74, 92, 92, 38, 52, Arc2D.OPEN));
        Path2D stang = new Path2D.Float();
        stang.moveTo(214, 50);
        stang.lineTo(198, 45);
        stang.lineTo(184, 49);
        g2.draw(stang);
        // Tangki dan lampu depan
        g2.setColor(aksen);
        Path2D tangki = new Path2D.Float();
        tangki.moveTo(124, 84);
        tangki.curveTo(134, 54, 184, 50, 204, 66);
        tangki.lineTo(186, 86);
        tangki.closePath();
        g2.fill(tangki);
        g2.fill(new Ellipse2D.Float(212, 54, 18, 18));
        g2.scale(1 / k, 1 / k);
        g2.translate(-x, -y);
    }
}
