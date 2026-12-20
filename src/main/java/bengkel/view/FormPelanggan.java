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
        setTitle("Data Pelanggan");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(760, 520);
        setLocationRelativeTo(null);

        JPanel form = new JPanel(new java.awt.GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Form Pelanggan"));
        Ui.baris(form, 0, "Nama", txtNama);
        Ui.baris(form, 1, "No HP", txtNoHp);
        Ui.baris(form, 2, "Jenis", cmbJenis);
        Ui.baris(form, 3, "No Member", txtNoMember);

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
        cari.add(new javax.swing.JLabel("Cari (nama/HP/no member):"));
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
