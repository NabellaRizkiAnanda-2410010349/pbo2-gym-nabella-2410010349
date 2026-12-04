package gymfitness;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class Login extends JFrame {

    private final JTextField txtUsername = new JTextField(18);
    private final JPasswordField txtPassword = new JPasswordField(18);

    public Login() {
        super("Login - Gym Fitness");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel judul = new JLabel("LOGIN GYM FITNESS", SwingConstants.CENTER);
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 20f));

        JPanel form = new JPanel(new GridBagLayout());
        Util.tambahBaris(form, 0, "Username", txtUsername);
        Util.tambahBaris(form, 1, "Password", txtPassword);

        JButton btnLogin = new JButton("Login");
        JButton btnBatal = new JButton("Batal");
        btnLogin.addActionListener(e -> prosesLogin());
        btnBatal.addActionListener(e -> System.exit(0));
        JPanel tombol = new JPanel(new GridLayout(1, 2, 10, 0));
        tombol.add(btnLogin);
        tombol.add(btnBatal);

        JPanel isi = new JPanel(new BorderLayout(0, 15));
        isi.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        isi.add(judul, BorderLayout.NORTH);
        isi.add(form, BorderLayout.CENTER);
        isi.add(tombol, BorderLayout.SOUTH);

        setContentPane(isi);
        getRootPane().setDefaultButton(btnLogin);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void prosesLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan password wajib diisi!");
            return;
        }

        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    new MenuUtama(username).setVisible(true);
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Username atau password salah!",
                        "Login gagal", JOptionPane.WARNING_MESSAGE);
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Koneksi ke database gagal.\n"
                + "Pastikan Laragon sudah Start All dan driver MySQL JDBC sudah ditambahkan.\n\n"
                + "Detail: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
