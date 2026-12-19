package bengkel.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperPrintManager;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;

/** Pembantu JasperReports: kompilasi template .jrxml, isi data dari MySQL, preview, cetak, ekspor PDF. */
public final class LaporanUtil {

    private LaporanUtil() {
    }

    private static JasperPrint isi(String template, Map<String, Object> parameter) throws JRException, SQLException {
        try (InputStream in = LaporanUtil.class.getResourceAsStream(template)) {
            if (in == null) {
                throw new JRException("Template laporan tidak ditemukan: " + template);
            }
            JasperReport laporan = JasperCompileManager.compileReport(in);
            try (Connection c = Koneksi.getConnection()) {
                return JasperFillManager.fillReport(laporan, parameter, c);
            }
        } catch (IOException e) {
            throw new JRException("Gagal membaca template laporan.", e);
        }
    }

    public static void preview(String template, Map<String, Object> parameter) throws JRException, SQLException {
        JasperViewer.viewReport(isi(template, parameter), false);
    }

    public static void cetak(String template, Map<String, Object> parameter) throws JRException, SQLException {
        JasperPrintManager.printReport(isi(template, parameter), true);
    }

    public static void eksporPdf(String template, Map<String, Object> parameter, String berkas)
            throws JRException, SQLException {
        JasperExportManager.exportReportToPdfFile(isi(template, parameter), berkas);
    }
}
