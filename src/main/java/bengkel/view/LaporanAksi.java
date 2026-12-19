package bengkel.view;

import java.awt.Component;
import java.io.File;
import java.sql.SQLException;
import java.util.Map;

import javax.swing.JFileChooser;

import bengkel.util.LaporanUtil;
import net.sf.jasperreports.engine.JRException;

/** Menjalankan preview, cetak, dan ekspor PDF dengan penanganan kesalahan yang ramah. */
final class LaporanAksi {

    private LaporanAksi() {
    }

    static void preview(Component induk, String template, Map<String, Object> parameter) {
        try {
            LaporanUtil.preview(template, parameter);
        } catch (JRException | SQLException e) {
            Ui.galat(induk, "Gagal menampilkan laporan: " + e.getMessage());
        }
    }

    static void cetak(Component induk, String template, Map<String, Object> parameter) {
        try {
            LaporanUtil.cetak(template, parameter);
        } catch (JRException | SQLException e) {
            Ui.galat(induk, "Gagal mencetak laporan: " + e.getMessage());
        }
    }

    static void pdf(Component induk, String template, Map<String, Object> parameter, String namaAwal) {
        JFileChooser pemilih = new JFileChooser();
        pemilih.setDialogTitle("Simpan laporan PDF");
        pemilih.setSelectedFile(new File(namaAwal));
        if (pemilih.showSaveDialog(induk) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File berkas = pemilih.getSelectedFile();
        if (!berkas.getName().toLowerCase().endsWith(".pdf")) {
            berkas = new File(berkas.getParentFile(), berkas.getName() + ".pdf");
        }
        try {
            LaporanUtil.eksporPdf(template, parameter, berkas.getAbsolutePath());
            Ui.info(induk, "Laporan berhasil disimpan:\n" + berkas.getAbsolutePath());
        } catch (JRException | SQLException e) {
            Ui.galat(induk, "Gagal mengekspor PDF: " + e.getMessage());
        }
    }
}
