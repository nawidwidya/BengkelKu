package bengkel.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import bengkel.dao.PelangganDao;
import bengkel.model.Member;
import bengkel.model.Pelanggan;
import bengkel.model.PelangganFactory;
import bengkel.model.Reguler;

/** Form master Pelanggan: CRUD, validasi, dan pencarian. */
public class FormPelanggan extends JFrame {

    private static final long serialVersionUID = 1L;

    private final PelangganDao dao = new PelangganDao();
    private final JTextField txtNama = new JTextField();
    private final JTextField txtNoHp = new JTextField();
    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[] {Reguler.JENIS, Member.JENIS});
    private final JTextField txtNoMember = new JTextField();
    private final JTextField txtCari = new JTextField(15);
    private final JComboBox<String> cmbFilter =
            new JComboBox<>(new String[] {"SEMUA", Reguler.JENIS, Member.JENIS});
    private final DefaultTableModel model =
            Ui.modelTabel("ID", "Nama", "No HP", "Jenis", "No Member", "Diskon");
    private final JTable tabel = new JTable(model);
    private List<Pelanggan> data = new ArrayList<>();
    private int idTerpilih = 0;

    public FormPelanggan() {
        setTitle("Data Pelanggan - BengkelKu");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        Ui.ukuran(this, 980, 720);
        setMinimumSize(new java.awt.Dimension(760, 560));
        setLocationRelativeTo(null);
        JPanel akar = Ui.akar(this);

        txtCari.putClientProperty("placeholder", "Cari nama, no HP, atau no member...");
        txtNama.putClientProperty("placeholder", "Nama lengkap pelanggan");
        txtNoHp.putClientProperty("placeholder", "Contoh: 081234567890");
        txtNoMember.putClientProperty("placeholder", "Contoh: MBR-001");

        JPanel form = new JPanel(new java.awt.GridBagLayout());
        form.setOpaque(false);
        Ui.sel(form, 0, 0, "Nama", txtNama, 1);
        Ui.sel(form, 1, 0, "No HP", txtNoHp, 1);
        Ui.sel(form, 0, 1, "Jenis", cmbJenis, 1);
        Ui.sel(form, 1, 1, "No Member", txtNoMember, 1);

        JButton btnSimpan = Ui.tombol("Simpan", Ui.Gaya.UTAMA);
        JButton btnUbah = Ui.tombol("Ubah", Ui.Gaya.SEKUNDER);
        JButton btnHapus = Ui.tombol("Hapus", Ui.Gaya.BAHAYA);
        JButton btnBersih = Ui.tombol("Bersihkan", Ui.Gaya.HANTU);

        JPanel tombol = Ui.deretan(FlowLayout.LEFT, btnSimpan, btnUbah, btnHapus, btnBersih);
        tombol.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));

        Ui.Kartu atas = Ui.kartu(new BorderLayout(), 20);
        JPanel isiAtas = new JPanel(new BorderLayout());
        isiAtas.setOpaque(false);
        JLabel judulForm = Ui.judulBagian("Form Pelanggan");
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

        akar.add(Ui.header("Data Pelanggan", "Kelola pelanggan reguler dan member bengkel.", Tema.Ikon.PELANGGAN),
                BorderLayout.NORTH);
        akar.add(isi, BorderLayout.CENTER);

        cmbJenis.addActionListener(e -> aturNoMember());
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

        aturNoMember();
        muat();
    }

    private void aturNoMember() {
        boolean member = Member.JENIS.equals(cmbJenis.getSelectedItem());
        txtNoMember.setEnabled(member);
        if (!member) {
            txtNoMember.setText("");
        }
    }

    private void muat() {
        try {
            data = dao.cari(txtCari.getText(), (String) cmbFilter.getSelectedItem());
            model.setRowCount(0);
            for (Pelanggan p : data) {
                model.addRow(new Object[] {p.getId(), p.getNama(), p.getNoHp(), p.getJenis(),
                    p.getNoMember() == null ? "-" : p.getNoMember(), p.getDiskonPersen() + "%"});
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
        Pelanggan p = data.get(baris);
        idTerpilih = p.getId();
        txtNama.setText(p.getNama());
        txtNoHp.setText(p.getNoHp());
        cmbJenis.setSelectedItem(p.getJenis());
        txtNoMember.setText(p.getNoMember() == null ? "" : p.getNoMember());
    }

    private Pelanggan bacaForm(int id) {
        return PelangganFactory.buat((String) cmbJenis.getSelectedItem(), id, txtNama.getText(),
                txtNoHp.getText(), txtNoMember.getText());
    }

    private void periksaDuplikat(Pelanggan p) throws SQLException {
        if (p.getNoMember() != null && dao.noMemberAda(p.getNoMember(), p.getId())) {
            throw new IllegalArgumentException("No member " + p.getNoMember() + " sudah dipakai pelanggan lain.");
        }
    }

    private void simpan() {
        try {
            Pelanggan p = bacaForm(0);
            periksaDuplikat(p);
            dao.simpan(p);
            Ui.info(this, "Data pelanggan berhasil disimpan.");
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
            Pelanggan p = bacaForm(idTerpilih);
            periksaDuplikat(p);
            dao.ubah(p);
            Ui.info(this, "Data pelanggan berhasil diubah.");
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
        if (!Ui.konfirmasi(this, "Hapus pelanggan ini?")) {
            return;
        }
        try {
            dao.hapus(bacaForm(idTerpilih));
            bersihkan();
            muat();
        } catch (SQLIntegrityConstraintViolationException e) {
            Ui.peringatan(this, "Pelanggan sudah dipakai pada transaksi servis sehingga tidak dapat dihapus.");
        } catch (IllegalArgumentException e) {
            Ui.peringatan(this, e.getMessage());
        } catch (SQLException e) {
            Ui.galat(this, "Gagal menghapus: " + e.getMessage());
        }
    }

    private void bersihkan() {
        idTerpilih = 0;
        txtNama.setText("");
        txtNoHp.setText("");
        txtNoMember.setText("");
        cmbJenis.setSelectedIndex(0);
        tabel.clearSelection();
    }
}
