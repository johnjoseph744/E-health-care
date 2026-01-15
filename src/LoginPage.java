import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginPage extends JFrame {
    JTextField emailField;
    JPasswordField passwordField;
    JComboBox<String> roleBox;

    public LoginPage() {
        setTitle("E-Healthcare Login");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(30, 30, 30));

        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(200, 400, 200, 400));
        panel.setBackground(new Color(30, 30, 30));

        JLabel title = new JLabel("E-Healthcare System", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Color.WHITE);

        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setForeground(Color.WHITE);
        emailField = new JTextField();

        JLabel passLabel = new JLabel("Password:");
        passLabel.setForeground(Color.WHITE);
        passwordField = new JPasswordField();

        JLabel roleLabel = new JLabel("Role:");
        roleLabel.setForeground(Color.WHITE);
        roleBox = new JComboBox<>(new String[]{"patient", "doctor", "admin"});

        JButton loginBtn = new JButton("Login");
        JButton registerPatientBtn = new JButton("Register as Patient");
        JButton registerDoctorBtn = new JButton("Register as Doctor");

        panel.add(emailLabel);
        panel.add(emailField);
        panel.add(passLabel);
        panel.add(passwordField);
        panel.add(roleLabel);
        panel.add(roleBox);
        panel.add(loginBtn);
        panel.add(new JLabel());
        panel.add(registerPatientBtn);
        panel.add(registerDoctorBtn);

        setLayout(new BorderLayout());
        add(title, BorderLayout.NORTH);
        add(panel, BorderLayout.CENTER);

        loginBtn.addActionListener(e -> login());
        registerPatientBtn.addActionListener(e -> {
            dispose();
            new RegisterPatient();
        });
        registerDoctorBtn.addActionListener(e -> {
            dispose();
            new RegisterDoctor();
        });

        setVisible(true);
    }

    void login() {
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());
        String role = (String) roleBox.getSelectedItem();

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                JOptionPane.showMessageDialog(this, "Database connection failed!");
                return;
            }

            PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM users WHERE email=? AND password=? AND role=?");
            ps.setString(1, email);
            ps.setString(2, password);
            ps.setString(3, role);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int userId = rs.getInt("id");
                dispose();
                switch (role) {
                    case "patient":
                        new PatientPanel(userId);
                        break;
                    case "doctor":
                        new DoctorPanel(userId);
                        break;
                    case "admin":
                        new AdminPanel();
                        break;
                }
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials!");
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginPage());
    }
}
