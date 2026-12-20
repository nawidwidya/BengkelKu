package bengkel.view;

import java.awt.BorderLayout;
import java.awt.Font;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import bengkel.dao.PetugasDao;
import bengkel.model.Petugas;

/** Form login petugas. */
public class LoginForm extends JFrame {

    private static final long serialVersionUID = 1L;

    private final PetugasDao dao = new PetugasDao();
    private final JTextField txtUsername = new JTextField(15);
    private final JPasswordField txtPassword = new JPasswordField(15);

    public LoginForm() {
        setTitle("Login - Bengkel Servis Motor");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel judul = new JLabel("BENGKEL SERVIS MOTOR", SwingConstants.CENTER);
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 16f));
        judul.setBorder(BorderFactory.createEmptyBorder(12, 0, 4, 0));

        JPanel isian = new JPanel(new java.awt.GridBagLayout());
        isian.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        Ui.baris(isian, 0, "Username", txtUsername);
        Ui.baris(isian, 1, "Password", txtPassword);

        JButton btnMasuk = new JButton("Masuk");
        btnMasuk.addActionListener(e -> masuk());
        JPanel bawah = new JPanel();
        bawah.add(btnMasuk);

        add(judul, BorderLayout.NORTH);
        add(isian, BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(btnMasuk);
        pack();
        setLocationRelativeTo(null);
    }

    private void masuk() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            Ui.peringatan(this, "Username dan password wajib diisi.");
            return;
        }
        try {
            Petugas petugas = dao.login(username, password);
            if (petugas == null) {
                Ui.peringatan(this, "Username atau password salah.");
                return;
            }
            new MenuUtama(petugas).setVisible(true);
            dispose();
        } catch (SQLException e) {
            Ui.galat(this, e.getMessage());
        }
    }
}
