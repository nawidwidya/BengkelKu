package bengkel.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import bengkel.dao.LaporanDao;
import bengkel.dao.LaporanDao.BarisRekap;
import bengkel.service.LaporanService;
import bengkel.util.Format;

/** Form laporan rekap servis per periode (L2): filter tanggal, tabel, preview, cetak, ekspor PDF. */
public class FormLaporan extends JFrame {

    private static final long serialVersionUID = 1L;

    private final LaporanDao dao = new LaporanDao();
    private final LaporanService laporanService = new LaporanService();
    private final JTextField txtAwal = new JTextField(10);
    private final JTextField txtAkhir = new JTextField(10);
    private final DefaultTableModel model =
            Ui.modelTabel("Pelanggan", "Jenis", "Jumlah Servis", "Jumlah Item", "Total Biaya");
    private final JTable tabel = new JTable(model);
    private final JLabel lblTotal = new JLabel("Rp0");

    public FormLaporan() {
        setTitle("Laporan Rekap Servis - BengkelKu");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        Ui.ukuran(this, 980, 680);
        setMinimumSize(new java.awt.Dimension(760, 520));
        setLocationRelativeTo(null);
        JPanel akar = Ui.akar(this);

        txtAwal.setText(LocalDate.now().withDayOfMonth(1).toString());
        txtAkhir.setText(LocalDate.now().toString());
        txtAwal.putClientProperty("placeholder", "yyyy-MM-dd");
        txtAkhir.putClientProperty("placeholder", "yyyy-MM-dd");
        txtAwal.setPreferredSize(new java.awt.Dimension(170, txtAwal.getPreferredSize().height));
        txtAkhir.setPreferredSize(new java.awt.Dimension(170, txtAkhir.getPreferredSize().height));

        JButton btnTampil = Ui.tombol("Tampilkan", Ui.Gaya.UTAMA);
        JButton btnPreview = Ui.tombol("Preview", Ui.Gaya.SEKUNDER);
        JButton btnPdf = Ui.tombol("Ekspor PDF", Ui.Gaya.SEKUNDER);
        JButton btnCetak = Ui.tombol("Cetak", Ui.Gaya.SEKUNDER);

        Ui.Kartu filter = Ui.kartu(new BorderLayout(), 16);
        filter.add(Ui.sejajarBawah(14, Ui.bertumpuk("Tanggal awal (yyyy-MM-dd)", txtAwal),
                Ui.bertumpuk("Tanggal akhir", txtAkhir), btnTampil), BorderLayout.CENTER);

        JLabel judulTabel = Ui.judulBagian("Rekap Servis Selesai per Pelanggan");
        judulTabel.setBorder(BorderFactory.createEmptyBorder(18, 20, 14, 20));

        lblTotal.setText("Rp0");
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);
        bawah.setBorder(BorderFactory.createEmptyBorder(14, 20, 16, 20));
        bawah.add(Ui.deretan(FlowLayout.LEFT, btnPreview, btnPdf, btnCetak), BorderLayout.WEST);
        bawah.add(Ui.statistik("TOTAL PENDAPATAN", lblTotal, true), BorderLayout.EAST);

        Ui.Kartu isi = Ui.kartu(new BorderLayout(), 0);
        isi.add(judulTabel, BorderLayout.NORTH);
        isi.add(Ui.gulir(tabel), BorderLayout.CENTER);
        isi.add(bawah, BorderLayout.SOUTH);

        JPanel tengah = new JPanel(new BorderLayout(0, 16));
        tengah.setOpaque(false);
        tengah.add(filter, BorderLayout.NORTH);
        tengah.add(isi, BorderLayout.CENTER);

        akar.add(Ui.header("Laporan Rekap Servis", "Ringkasan servis selesai per pelanggan pada periode tertentu.",
                Tema.Ikon.LAPORAN), BorderLayout.NORTH);
        akar.add(tengah, BorderLayout.CENTER);

        btnTampil.addActionListener(e -> tampilkan());
        btnPreview.addActionListener(e -> jalankan(0));
        btnPdf.addActionListener(e -> jalankan(1));
        btnCetak.addActionListener(e -> jalankan(2));

        tampilkan();
    }

    private LocalDate[] periode() {
        LocalDate awal = Format.parseTanggal(txtAwal.getText(), "Tanggal awal");
        LocalDate akhir = Format.parseTanggal(txtAkhir.getText(), "Tanggal akhir");
        if (awal.isAfter(akhir)) {
            throw new IllegalArgumentException("Tanggal awal tidak boleh setelah tanggal akhir.");
        }
        return new LocalDate[] {awal, akhir};
    }

    private void tampilkan() {
        try {
            LocalDate[] p = periode();
            List<BarisRekap> data = dao.rekapPerPelanggan(p[0], p[1]);
            model.setRowCount(0);
            BigDecimal total = BigDecimal.ZERO;
            for (BarisRekap b : data) {
                model.addRow(new Object[] {b.pelanggan, b.jenis, b.jumlahServis, b.jumlahItem,
                    Format.rupiah(b.totalBiaya.longValue())});
                total = total.add(b.totalBiaya);
            }
            lblTotal.setText(Format.rupiah(total.longValue()));
        } catch (IllegalArgumentException e) {
            Ui.peringatan(this, e.getMessage());
        } catch (SQLException e) {
            Ui.galat(this, e.getMessage());
        }
    }

    /** Mode 0 = preview, 1 = ekspor PDF, 2 = cetak. */
    private void jalankan(int mode) {
        try {
            LocalDate[] p = periode();
            Map<String, Object> parameter = laporanService.parameterRekap(p[0], p[1]);
            switch (mode) {
                case 0:
                    LaporanAksi.preview(this, LaporanService.TEMPLATE_REKAP, parameter);
                    break;
                case 1:
                    LaporanAksi.pdf(this, LaporanService.TEMPLATE_REKAP, parameter, "Rekap-Servis.pdf");
                    break;
                default:
                    LaporanAksi.cetak(this, LaporanService.TEMPLATE_REKAP, parameter);
                    break;
            }
        } catch (IllegalArgumentException e) {
            Ui.peringatan(this, e.getMessage());
        }
    }
}
