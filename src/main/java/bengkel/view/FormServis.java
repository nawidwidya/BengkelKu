package bengkel.view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

import bengkel.dao.ItemServisDao;
import bengkel.dao.PelangganDao;
import bengkel.dao.ServisDao;
import bengkel.model.DetailServis;
import bengkel.model.ItemServis;
import bengkel.model.Pelanggan;
import bengkel.model.Petugas;
import bengkel.model.Servis;
import bengkel.service.BisnisException;
import bengkel.service.LaporanService;
import bengkel.service.ServisService;
import bengkel.util.Format;

/** Form transaksi servis (master-detail): buat servis, selesaikan, batalkan, dan cetak bukti (L1). */
public class FormServis extends JFrame {

    private static final long serialVersionUID = 1L;

    private final Petugas petugas;
    private final PelangganDao pelangganDao = new PelangganDao();
    private final ItemServisDao itemDao = new ItemServisDao();
    private final ServisDao servisDao = new ServisDao();
    private final ServisService service = new ServisService();
    private final LaporanService laporanService = new LaporanService();

    private final JComboBox<Pelanggan> cmbPelanggan = new JComboBox<>();
    private final JTextField txtPlat = new JTextField();
    private final JTextField txtKeluhan = new JTextField();
    private final JComboBox<ItemServis> cmbItem = new JComboBox<>();
    private final JSpinner spnJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    private final DefaultTableModel modelDetail =
            Ui.modelTabel("Kode", "Item", "Jenis", "Harga", "Jumlah", "Subtotal");
    private final JTable tabelDetail = new JTable(modelDetail);
    private final JLabel lblSubtotal = new JLabel("Rp0");
    private final JLabel lblDiskon = new JLabel("Rp0");
    private final JLabel lblTotal = new JLabel("Rp0");

    private final JComboBox<String> cmbStatus =
            new JComboBox<>(new String[] {"SEMUA", "PROSES", "SELESAI", "BATAL"});
    private final JTextField txtDari = new JTextField(9);
    private final JTextField txtSampai = new JTextField(9);
    private final DefaultTableModel modelDaftar =
            Ui.modelTabel("No Servis", "Tanggal", "Pelanggan", "Plat", "Status", "Subtotal", "Diskon", "Total");
    private final JTable tabelDaftar = new JTable(modelDaftar);
    private List<Servis> daftar = new ArrayList<>();

    private Servis draft = new Servis();

    public FormServis(Petugas petugas) {
        this.petugas = petugas;
        setTitle("Transaksi Servis");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1000, 720);
        setLocationRelativeTo(null);

        cmbItem.setPreferredSize(new java.awt.Dimension(380, 26));
        cmbItem.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> list, Object nilai, int indeks,
                    boolean dipilih, boolean fokus) {
                super.getListCellRendererComponent(list, nilai, indeks, dipilih, fokus);
                if (nilai instanceof ItemServis) {
                    ItemServis i = (ItemServis) nilai;
                    setText(i.getKode() + " - " + i.getNama() + " (" + Format.rupiah(i.getHarga())
                            + (i.isMemakaiStok() ? ", stok " + i.getStok() : "") + ")");
                }
                return this;
            }
        });

        JSplitPane pemisah = new JSplitPane(JSplitPane.VERTICAL_SPLIT, buatPanelBaru(), buatPanelDaftar());
        pemisah.setResizeWeight(0.5);
        add(pemisah, BorderLayout.CENTER);

        cmbPelanggan.addActionListener(e -> {
            Pelanggan p = (Pelanggan) cmbPelanggan.getSelectedItem();
            if (p != null) {
                draft.setPelanggan(p);
                tampilkanTotal();
            }
        });

        txtDari.setText(LocalDate.now().withDayOfMonth(1).toString());
        txtSampai.setText(LocalDate.now().toString());
        muatMaster();
        muatDaftar();
    }

    // ---------- Susunan tampilan ----------

    private JPanel buatPanelBaru() {
        JPanel isian = new JPanel(new java.awt.GridBagLayout());
        Ui.baris(isian, 0, "Pelanggan", cmbPelanggan);
        Ui.baris(isian, 1, "Plat Nomor", txtPlat);
        Ui.baris(isian, 2, "Keluhan", txtKeluhan);

        JPanel tambah = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnTambah = new JButton("Tambah ke Daftar");
        JButton btnHapusBaris = new JButton("Hapus Baris");
        tambah.add(new JLabel("Item:"));
        tambah.add(cmbItem);
        tambah.add(new JLabel("Jumlah:"));
        tambah.add(spnJumlah);
        tambah.add(btnTambah);
        tambah.add(btnHapusBaris);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(isian, BorderLayout.NORTH);
        atas.add(tambah, BorderLayout.SOUTH);

        tabelDetail.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel ringkas = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnSimpan = new JButton("Simpan Servis");
        JButton btnBaru = new JButton("Servis Baru");
        ringkas.add(new JLabel("Subtotal:"));
        ringkas.add(lblSubtotal);
        ringkas.add(new JLabel("  Diskon:"));
        ringkas.add(lblDiskon);
        ringkas.add(new JLabel("  Total:"));
        ringkas.add(lblTotal);
        ringkas.add(btnBaru);
        ringkas.add(btnSimpan);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Servis Baru"));
        panel.add(atas, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabelDetail), BorderLayout.CENTER);
        panel.add(ringkas, BorderLayout.SOUTH);

        btnTambah.addActionListener(e -> tambahBaris());
        btnHapusBaris.addActionListener(e -> hapusBaris());
        btnSimpan.addActionListener(e -> simpanServis());
        btnBaru.addActionListener(e -> servisBaru());
        return panel;
    }

    private JPanel buatPanelDaftar() {
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnFilter = new JButton("Tampilkan");
        filter.add(new JLabel("Status:"));
        filter.add(cmbStatus);
        filter.add(new JLabel("Dari (yyyy-MM-dd):"));
        filter.add(txtDari);
        filter.add(new JLabel("Sampai:"));
        filter.add(txtSampai);
        filter.add(btnFilter);

        tabelDaftar.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnSelesai = new JButton("Selesaikan");
        JButton btnBatal = new JButton("Batalkan");
        JButton btnPreview = new JButton("Preview Bukti");
        JButton btnPdf = new JButton("Ekspor PDF");
        JButton btnCetak = new JButton("Cetak");
        aksi.add(btnSelesai);
        aksi.add(btnBatal);
        aksi.add(btnPreview);
        aksi.add(btnPdf);
        aksi.add(btnCetak);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Daftar Servis"));
        panel.add(filter, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabelDaftar), BorderLayout.CENTER);
        panel.add(aksi, BorderLayout.SOUTH);

        btnFilter.addActionListener(e -> muatDaftar());
        btnSelesai.addActionListener(e -> selesaikan());
        btnBatal.addActionListener(e -> batalkan());
        btnPreview.addActionListener(e -> bukti(0));
        btnPdf.addActionListener(e -> bukti(1));
        btnCetak.addActionListener(e -> bukti(2));
        return panel;
    }

    // ---------- Data ----------

    private void muatMaster() {
        try {
            cmbPelanggan.removeAllItems();
            for (Pelanggan p : pelangganDao.cariSemua()) {
                cmbPelanggan.addItem(p);
            }
            cmbItem.removeAllItems();
            for (ItemServis i : itemDao.cariSemua()) {
                cmbItem.addItem(i);
            }
        } catch (SQLException e) {
            Ui.galat(this, e.getMessage());
        }
    }

    private void muatDaftar() {
        try {
            LocalDate dari = txtDari.getText().isBlank() ? null : Format.parseTanggal(txtDari.getText(), "Tanggal dari");
            LocalDate sampai = txtSampai.getText().isBlank() ? null : Format.parseTanggal(txtSampai.getText(), "Tanggal sampai");
            daftar = servisDao.cari((String) cmbStatus.getSelectedItem(), dari, sampai);
            modelDaftar.setRowCount(0);
            for (Servis s : daftar) {
                modelDaftar.addRow(new Object[] {s.getNo(), Format.tanggal(s.getTanggal()),
                    s.getPelanggan().getNama(), s.getNoPolisi(), s.getStatus(),
                    Format.rupiah(s.getSubtotal()), Format.rupiah(s.getDiskon()), Format.rupiah(s.getTotalBayar())});
            }
        } catch (IllegalArgumentException e) {
            Ui.peringatan(this, e.getMessage());
        } catch (SQLException e) {
            Ui.galat(this, e.getMessage());
        }
    }

    private void tampilkanDetail() {
        modelDetail.setRowCount(0);
        for (DetailServis d : draft.getDetails()) {
            modelDetail.addRow(new Object[] {d.getItem().getKode(), d.getItem().getNama(), d.getItem().getJenis(),
                Format.rupiah(d.getHargaSatuan()), d.getJumlah(), Format.rupiah(d.getSubtotal())});
        }
        tampilkanTotal();
    }

    private void tampilkanTotal() {
        lblSubtotal.setText(Format.rupiah(draft.getSubtotal()));
        lblDiskon.setText(Format.rupiah(draft.getDiskon()));
        lblTotal.setText(Format.rupiah(draft.getTotalBayar()));
    }

    // ---------- Aksi servis baru ----------

    private void tambahBaris() {
        ItemServis item = (ItemServis) cmbItem.getSelectedItem();
        if (item == null) {
            Ui.peringatan(this, "Pilih item terlebih dahulu.");
            return;
        }
        int jumlah = (Integer) spnJumlah.getValue();
        try {
            int sudahAda = 0;
            for (DetailServis d : draft.getDetails()) {
                if (d.getItem().getKode().equals(item.getKode())) {
                    sudahAda = d.getJumlah();
                }
            }
            if (item.isMemakaiStok() && sudahAda + jumlah > item.getStok()) {
                Ui.peringatan(this, "Stok " + item.getNama() + " hanya tersisa " + item.getStok() + ".");
                return;
            }
            draft.tambahDetail(new DetailServis(item, jumlah));
            tampilkanDetail();
        } catch (IllegalArgumentException e) {
            Ui.peringatan(this, e.getMessage());
        }
    }

    private void hapusBaris() {
        int baris = tabelDetail.getSelectedRow();
        if (baris < 0) {
            Ui.peringatan(this, "Pilih baris yang akan dihapus.");
            return;
        }
        draft.hapusDetail(baris);
        tampilkanDetail();
    }

    private void simpanServis() {
        try {
            draft.setPelanggan((Pelanggan) cmbPelanggan.getSelectedItem());
            draft.setPetugas(petugas);
            draft.setNoPolisi(txtPlat.getText());
            draft.setKeluhan(txtKeluhan.getText());
            Servis tersimpan = service.buatServis(draft);
            Ui.info(this, "Servis berhasil disimpan dengan nomor " + tersimpan.getNo() + ".");
            servisBaru();
            muatMaster();
            muatDaftar();
        } catch (IllegalArgumentException | BisnisException e) {
            Ui.peringatan(this, e.getMessage());
        }
    }

    private void servisBaru() {
        draft = new Servis();
        Pelanggan p = (Pelanggan) cmbPelanggan.getSelectedItem();
        if (p != null) {
            draft.setPelanggan(p);
        }
        txtPlat.setText("");
        txtKeluhan.setText("");
        tampilkanDetail();
    }

    // ---------- Aksi daftar servis ----------

    private Servis servisTerpilih() {
        int baris = tabelDaftar.getSelectedRow();
        if (baris < 0 || baris >= daftar.size()) {
            Ui.peringatan(this, "Pilih servis pada daftar terlebih dahulu.");
            return null;
        }
        return daftar.get(baris);
    }

    private void selesaikan() {
        Servis s = servisTerpilih();
        if (s == null || !Ui.konfirmasi(this, "Selesaikan servis " + s.getNo() + "?")) {
            return;
        }
        try {
            Servis hasil = service.selesaikan(s.getNo());
            Ui.info(this, "Servis selesai. Total bayar: " + Format.rupiah(hasil.getTotalBayar()));
            muatDaftar();
        } catch (BisnisException e) {
            Ui.peringatan(this, e.getMessage());
        }
    }

    private void batalkan() {
        Servis s = servisTerpilih();
        if (s == null || !Ui.konfirmasi(this, "Batalkan servis " + s.getNo() + "? Stok sparepart akan dikembalikan.")) {
            return;
        }
        try {
            service.batalkan(s.getNo());
            Ui.info(this, "Servis dibatalkan dan stok dikembalikan.");
            muatMaster();
            muatDaftar();
        } catch (BisnisException e) {
            Ui.peringatan(this, e.getMessage());
        }
    }

    /** Mode 0 = preview, 1 = ekspor PDF, 2 = cetak. */
    private void bukti(int mode) {
        Servis s = servisTerpilih();
        if (s == null) {
            return;
        }
        Map<String, Object> parameter = laporanService.parameterBukti(s);
        switch (mode) {
            case 0:
                LaporanAksi.preview(this, LaporanService.TEMPLATE_BUKTI, parameter);
                break;
            case 1:
                LaporanAksi.pdf(this, LaporanService.TEMPLATE_BUKTI, parameter, "Bukti-" + s.getNo() + ".pdf");
                break;
            default:
                LaporanAksi.cetak(this, LaporanService.TEMPLATE_BUKTI, parameter);
                break;
        }
    }
}
