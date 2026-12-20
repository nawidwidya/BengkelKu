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
import javax.swing.JScrollPane;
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
    private final JLabel lblTotal = new JLabel("Total: Rp0");

    public FormLaporan() {
        setTitle("Laporan Rekap Servis per Periode");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(760, 480);
        setLocationRelativeTo(null);

        txtAwal.setText(LocalDate.now().withDayOfMonth(1).toString());
        txtAkhir.setText(LocalDate.now().toString());

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnTampil = new JButton("Tampilkan");
        JButton btnPreview = new JButton("Preview");
        JButton btnPdf = new JButton("Ekspor PDF");
        JButton btnCetak = new JButton("Cetak");
        filter.add(new JLabel("Tanggal awal (yyyy-MM-dd):"));
        filter.add(txtAwal);
        filter.add(new JLabel("Tanggal akhir:"));
        filter.add(txtAkhir);
        filter.add(btnTampil);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT));
        aksi.add(btnPreview);
        aksi.add(btnPdf);
        aksi.add(btnCetak);
        aksi.add(lblTotal);

        JPanel isi = new JPanel(new BorderLayout());
        isi.setBorder(BorderFactory.createTitledBorder("Rekap Servis Selesai per Pelanggan"));
        isi.add(new JScrollPane(tabel), BorderLayout.CENTER);
        isi.add(aksi, BorderLayout.SOUTH);

        add(filter, BorderLayout.NORTH);
        add(isi, BorderLayout.CENTER);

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
            lblTotal.setText("   Total: " + Format.rupiah(total.longValue()));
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
