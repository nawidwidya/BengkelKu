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
        setTitle("Transaksi Servis - BengkelKu");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        Ui.ukuran(this, 1120, 820);
        setMinimumSize(new java.awt.Dimension(900, 620));
        setLocationRelativeTo(null);
        JPanel akar = Ui.akar(this);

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
                setBorder(indeks < 0 ? BorderFactory.createEmptyBorder()
                        : BorderFactory.createEmptyBorder(7, 12, 7, 12));
                if (indeks >= 0) {
                    setBackground(dipilih ? Tema.AKSEN_MUDA : java.awt.Color.WHITE);
                    setForeground(Tema.TEKS);
                }
                return this;
            }
        });

        JSplitPane pemisah = new JSplitPane(JSplitPane.VERTICAL_SPLIT, buatPanelBaru(), buatPanelDaftar());
        pemisah.setUI(new javax.swing.plaf.basic.BasicSplitPaneUI());
        pemisah.setBorder(null);
        pemisah.setOpaque(false);
        pemisah.setDividerSize(14);
        pemisah.setContinuousLayout(true);
        ((javax.swing.plaf.basic.BasicSplitPaneUI) pemisah.getUI()).getDivider().setBackground(Tema.LATAR);
        pemisah.setResizeWeight(0.58);
        tabelDaftar.getColumnModel().getColumn(0).setPreferredWidth(170);
        tabelDaftar.getColumnModel().getColumn(1).setPreferredWidth(90);
        akar.add(Ui.header("Transaksi Servis", "Buat servis baru, pantau statusnya, lalu cetak bukti.",
                Tema.Ikon.SERVIS), BorderLayout.NORTH);
        akar.add(pemisah, BorderLayout.CENTER);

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
        txtPlat.putClientProperty("placeholder", "Contoh: K 1234 AB");
        txtKeluhan.putClientProperty("placeholder", "Keluhan atau permintaan servis");

        JPanel isian = new JPanel(new java.awt.GridBagLayout());
        isian.setOpaque(false);
        Ui.sel(isian, 0, 0, "Pelanggan", cmbPelanggan, 1);
        Ui.sel(isian, 1, 0, "Plat Nomor", txtPlat, 1);
        Ui.sel(isian, 2, 0, "Keluhan", txtKeluhan, 1);

        JButton btnTambah = Ui.tombol("Tambah ke Daftar", Ui.Gaya.UTAMA);
        JButton btnHapusBaris = Ui.tombol("Hapus Baris", Ui.Gaya.BAHAYA);
        spnJumlah.setPreferredSize(new java.awt.Dimension(90, spnJumlah.getPreferredSize().height));

        JPanel tambah = new JPanel(new BorderLayout(14, 0));
        tambah.setOpaque(false);
        tambah.setBorder(BorderFactory.createEmptyBorder(14, 0, 14, 0));
        tambah.add(Ui.bertumpuk("Item", cmbItem), BorderLayout.CENTER);
        tambah.add(Ui.sejajarBawah(10, Ui.bertumpuk("Jumlah", spnJumlah), btnTambah, btnHapusBaris),
                BorderLayout.EAST);

        JLabel judul = Ui.judulBagian("Servis Baru");
        judul.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));
        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        JPanel kepala = new JPanel(new BorderLayout());
        kepala.setOpaque(false);
        kepala.add(judul, BorderLayout.NORTH);
        kepala.add(isian, BorderLayout.CENTER);
        atas.add(kepala, BorderLayout.NORTH);
        atas.add(tambah, BorderLayout.CENTER);

        tabelDetail.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane gulirDetail = Ui.gulir(tabelDetail);
        gulirDetail.setBorder(BorderFactory.createLineBorder(Tema.GARIS));

        JButton btnSimpan = Ui.tombol("Simpan Servis", Ui.Gaya.UTAMA);
        JButton btnBaru = Ui.tombol("Servis Baru", Ui.Gaya.HANTU);
        JPanel angka = new JPanel(new FlowLayout(FlowLayout.RIGHT, 30, 0));
        angka.setOpaque(false);
        angka.add(Ui.statistik("SUBTOTAL", lblSubtotal, false));
        angka.add(Ui.statistik("DISKON", lblDiskon, false));
        angka.add(Ui.statistik("TOTAL BAYAR", lblTotal, true));
        JPanel ringkas = new JPanel(new BorderLayout());
        ringkas.setOpaque(false);
        ringkas.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));
        ringkas.add(angka, BorderLayout.CENTER);
        ringkas.add(Ui.deretan(FlowLayout.RIGHT, btnBaru, btnSimpan), BorderLayout.EAST);

        Ui.Kartu panel = Ui.kartu(new BorderLayout(), 20);
        panel.add(atas, BorderLayout.NORTH);
        panel.add(gulirDetail, BorderLayout.CENTER);
        panel.add(ringkas, BorderLayout.SOUTH);

        btnTambah.addActionListener(e -> tambahBaris());
        btnHapusBaris.addActionListener(e -> hapusBaris());
        btnSimpan.addActionListener(e -> simpanServis());
        btnBaru.addActionListener(e -> servisBaru());
        return panel;
    }

    private JPanel buatPanelDaftar() {
        txtDari.putClientProperty("placeholder", "yyyy-MM-dd");
        txtSampai.putClientProperty("placeholder", "yyyy-MM-dd");
        txtDari.setPreferredSize(new java.awt.Dimension(150, txtDari.getPreferredSize().height));
        txtSampai.setPreferredSize(new java.awt.Dimension(150, txtSampai.getPreferredSize().height));
        cmbStatus.setPreferredSize(new java.awt.Dimension(140, cmbStatus.getPreferredSize().height));

        JButton btnFilter = Ui.tombol("Tampilkan", Ui.Gaya.SEKUNDER);
        JLabel judul = Ui.judulBagian("Daftar Servis");
        judul.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        JPanel filter = new JPanel(new BorderLayout());
        filter.setOpaque(false);
        filter.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));
        filter.add(judul, BorderLayout.NORTH);
        filter.add(Ui.sejajarBawah(12, Ui.bertumpuk("Status", cmbStatus),
                Ui.bertumpuk("Dari (yyyy-MM-dd)", txtDari), Ui.bertumpuk("Sampai", txtSampai), btnFilter),
                BorderLayout.CENTER);

        tabelDaftar.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane gulirDaftar = Ui.gulir(tabelDaftar);
        gulirDaftar.setBorder(BorderFactory.createLineBorder(Tema.GARIS));

        JButton btnSelesai = Ui.tombol("Selesaikan", Ui.Gaya.UTAMA);
        JButton btnBatal = Ui.tombol("Batalkan", Ui.Gaya.BAHAYA);
        JButton btnPreview = Ui.tombol("Preview Bukti", Ui.Gaya.SEKUNDER);
        JButton btnPdf = Ui.tombol("Ekspor PDF", Ui.Gaya.SEKUNDER);
        JButton btnCetak = Ui.tombol("Cetak", Ui.Gaya.SEKUNDER);
        JPanel aksi = new JPanel(new BorderLayout());
        aksi.setOpaque(false);
        aksi.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));
        aksi.add(Ui.deretan(FlowLayout.LEFT, btnSelesai, btnBatal), BorderLayout.WEST);
        aksi.add(Ui.deretan(FlowLayout.RIGHT, btnPreview, btnPdf, btnCetak), BorderLayout.EAST);

        Ui.Kartu panel = Ui.kartu(new BorderLayout(), 20);
        panel.add(filter, BorderLayout.NORTH);
        panel.add(gulirDaftar, BorderLayout.CENTER);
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
