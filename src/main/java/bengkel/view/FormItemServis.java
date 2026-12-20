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
        setTitle("Data Item Servis");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(760, 540);
        setLocationRelativeTo(null);

        JPanel form = new JPanel(new java.awt.GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Form Item Servis"));
        Ui.baris(form, 0, "Kode", txtKode);
        Ui.baris(form, 1, "Nama", txtNama);
        Ui.baris(form, 2, "Jenis", cmbJenis);
        Ui.baris(form, 3, "Harga (Rp)", txtHarga);
        Ui.baris(form, 4, "Stok", txtStok);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnSimpan = new JButton("Simpan");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersih = new JButton("Bersihkan");
        tombol.add(btnSimpan);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnBersih);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(form, BorderLayout.CENTER);
        atas.add(tombol, BorderLayout.SOUTH);

        JPanel cari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnCari = new JButton("Cari");
        cari.add(new javax.swing.JLabel("Cari (kode/nama):"));
        cari.add(txtCari);
        cari.add(new javax.swing.JLabel("Jenis:"));
        cari.add(cmbFilter);
        cari.add(btnCari);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JPanel tengah = new JPanel(new BorderLayout());
        tengah.add(cari, BorderLayout.NORTH);
        tengah.add(new JScrollPane(tabel), BorderLayout.CENTER);

        add(atas, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);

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
