package bengkel.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import bengkel.dao.ItemServisDao;
import bengkel.model.ItemFactory;
import bengkel.model.ItemServis;
import bengkel.model.Jasa;
import bengkel.model.Sparepart;
import bengkel.util.Format;

/** Form master Item Servis (jasa dan sparepart): CRUD, validasi, dan pencarian. */
public class FormItemServis extends JFrame {

    private static final long serialVersionUID = 1L;

    private final ItemServisDao dao = new ItemServisDao();
    private final JTextField txtKode = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[] {Jasa.JENIS, Sparepart.JENIS});
    private final JTextField txtHarga = new JTextField();
    private final JTextField txtStok = new JTextField();
    private final JTextField txtCari = new JTextField(15);
    private final JComboBox<String> cmbFilter =
            new JComboBox<>(new String[] {"SEMUA", Jasa.JENIS, Sparepart.JENIS});
    private final DefaultTableModel model = Ui.modelTabel("ID", "Kode", "Nama", "Jenis", "Harga", "Stok");
    private final JTable tabel = new JTable(model);
    private List<ItemServis> data = new ArrayList<>();
    private int idTerpilih = 0;

    public FormItemServis() {
        setTitle("Data Item Servis - BengkelKu");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        Ui.ukuran(this, 980, 760);
        setMinimumSize(new java.awt.Dimension(760, 580));
        setLocationRelativeTo(null);
        JPanel akar = Ui.akar(this);

        txtCari.putClientProperty("placeholder", "Cari kode atau nama item...");
        txtKode.putClientProperty("placeholder", "Contoh: SP001");
        txtNama.putClientProperty("placeholder", "Nama jasa atau sparepart");
        txtHarga.putClientProperty("placeholder", "Contoh: 25000");

        JPanel form = new JPanel(new java.awt.GridBagLayout());
        form.setOpaque(false);
        Ui.sel(form, 0, 0, "Kode", txtKode, 1);
        Ui.sel(form, 1, 0, "Nama", txtNama, 1);
        Ui.sel(form, 0, 1, "Jenis", cmbJenis, 1);
        Ui.sel(form, 1, 1, "Harga (Rp)", txtHarga, 1);
        Ui.sel(form, 0, 2, "Stok", txtStok, 1);

        JButton btnSimpan = Ui.tombol("Simpan", Ui.Gaya.UTAMA);
        JButton btnUbah = Ui.tombol("Ubah", Ui.Gaya.SEKUNDER);
        JButton btnHapus = Ui.tombol("Hapus", Ui.Gaya.BAHAYA);
        JButton btnBersih = Ui.tombol("Bersihkan", Ui.Gaya.HANTU);

        JPanel tombol = Ui.deretan(FlowLayout.LEFT, btnSimpan, btnUbah, btnHapus, btnBersih);
        tombol.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));

        Ui.Kartu atas = Ui.kartu(new BorderLayout(), 20);
        JPanel isiAtas = new JPanel(new BorderLayout());
        isiAtas.setOpaque(false);
        JLabel judulForm = Ui.judulBagian("Form Item Servis");
        judulForm.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));
        isiAtas.add(judulForm, BorderLayout.NORTH);
        isiAtas.add(form, BorderLayout.CENTER);
        isiAtas.add(tombol, BorderLayout.SOUTH);
        atas.add(isiAtas, BorderLayout.CENTER);

        JButton btnCari = Ui.tombol("Cari", Ui.Gaya.SEKUNDER);
        JPanel cari = new JPanel(new java.awt.GridBagLayout());
        cari.setOpaque(false);
        cari.setBorder(BorderFactory.createEmptyBorder(16, 16, 14, 16));
        java.awt.GridBagConstraints gc = new java.awt.GridBagConstraints();
        gc.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        cari.add(txtCari, gc);
        gc = new java.awt.GridBagConstraints();
        gc.insets = new java.awt.Insets(0, 10, 0, 0);
        cmbFilter.setPreferredSize(new java.awt.Dimension(150, cmbFilter.getPreferredSize().height));
        cari.add(cmbFilter, gc);
        cari.add(btnCari, gc);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Ui.Kartu tengah = Ui.kartu(new BorderLayout(), 0);
        tengah.add(cari, BorderLayout.NORTH);
        tengah.add(Ui.gulir(tabel), BorderLayout.CENTER);

        JPanel isi = new JPanel(new BorderLayout(0, 16));
        isi.setOpaque(false);
        isi.add(atas, BorderLayout.NORTH);
        isi.add(tengah, BorderLayout.CENTER);

        akar.add(Ui.header("Data Item Servis", "Kelola jasa servis dan stok sparepart.", Tema.Ikon.ITEM),
                BorderLayout.NORTH);
        akar.add(isi, BorderLayout.CENTER);

        cmbJenis.addActionListener(e -> aturStok());
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });
        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnBersih.addActionListener(e -> bersihkan());
        btnCari.addActionListener(e -> muat());
        txtCari.addActionListener(e -> muat());

        aturStok();
        muat();
    }

    /** Jasa tidak memiliki stok. */
    private void aturStok() {
        boolean sparepart = Sparepart.JENIS.equals(cmbJenis.getSelectedItem());
        txtStok.setEnabled(sparepart);
        if (!sparepart) {
            txtStok.setText("0");
        }
    }

    private void muat() {
        try {
            data = dao.cari(txtCari.getText(), (String) cmbFilter.getSelectedItem());
            model.setRowCount(0);
            for (ItemServis i : data) {
                model.addRow(new Object[] {i.getId(), i.getKode(), i.getNama(), i.getJenis(),
                    Format.rupiah(i.getHarga()), i.isMemakaiStok() ? String.valueOf(i.getStok()) : "-"});
            }
        } catch (SQLException e) {
            Ui.galat(this, e.getMessage());
        }
    }

    private void isiFormDariTabel() {
        int baris = tabel.getSelectedRow();
        if (baris < 0 || baris >= data.size()) {
            return;
        }
        ItemServis i = data.get(baris);
        idTerpilih = i.getId();
        txtKode.setText(i.getKode());
        txtNama.setText(i.getNama());
        cmbJenis.setSelectedItem(i.getJenis());
        txtHarga.setText(String.valueOf(i.getHarga()));
        txtStok.setText(String.valueOf(i.getStok()));
    }

    private static long angka(String teks, String namaField) {
        try {
            return Long.parseLong(teks.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(namaField + " harus berupa angka bulat.");
        }
    }

    private ItemServis bacaForm(int id) {
        long harga = angka(txtHarga.getText(), "Harga");
        int stok = (int) angka(txtStok.getText(), "Stok");
        return ItemFactory.buat((String) cmbJenis.getSelectedItem(), id, txtKode.getText(), txtNama.getText(),
                harga, stok);
    }

    private void periksaDuplikat(ItemServis item) throws SQLException {
        if (dao.kodeAda(item.getKode(), item.getId())) {
            throw new IllegalArgumentException("Kode " + item.getKode() + " sudah dipakai item lain.");
        }
    }

    private void simpan() {
        try {
            ItemServis item = bacaForm(0);
            periksaDuplikat(item);
            dao.simpan(item);
            Ui.info(this, "Data item berhasil disimpan.");
            bersihkan();
            muat();
        } catch (IllegalArgumentException e) {
            Ui.peringatan(this, e.getMessage());
        } catch (SQLException e) {
            Ui.galat(this, "Gagal menyimpan: " + e.getMessage());
        }
    }

    private void ubah() {
        if (idTerpilih == 0) {
            Ui.peringatan(this, "Pilih data pada tabel terlebih dahulu.");
            return;
        }
        try {
            ItemServis item = bacaForm(idTerpilih);
            periksaDuplikat(item);
            dao.ubah(item);
            Ui.info(this, "Data item berhasil diubah.");
            bersihkan();
            muat();
        } catch (IllegalArgumentException e) {
            Ui.peringatan(this, e.getMessage());
        } catch (SQLException e) {
            Ui.galat(this, "Gagal mengubah: " + e.getMessage());
        }
    }

    private void hapus() {
        if (idTerpilih == 0) {
            Ui.peringatan(this, "Pilih data pada tabel terlebih dahulu.");
            return;
        }
        if (!Ui.konfirmasi(this, "Hapus item ini?")) {
            return;
        }
        try {
            dao.hapus(bacaForm(idTerpilih));
            bersihkan();
            muat();
        } catch (SQLIntegrityConstraintViolationException e) {
            Ui.peringatan(this, "Item sudah dipakai pada transaksi servis sehingga tidak dapat dihapus.");
        } catch (IllegalArgumentException e) {
            Ui.peringatan(this, e.getMessage());
        } catch (SQLException e) {
            Ui.galat(this, "Gagal menghapus: " + e.getMessage());
        }
    }

    private void bersihkan() {
        idTerpilih = 0;
        txtKode.setText("");
        txtNama.setText("");
        txtHarga.setText("");
        cmbJenis.setSelectedIndex(0);
        txtStok.setText("0");
        tabel.clearSelection();
    }
}
