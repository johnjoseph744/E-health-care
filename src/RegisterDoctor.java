import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class RegisterDoctor extends JFrame {
    JTextField name, email;
    JPasswordField password;

    public RegisterDoctor() {
        setTitle("Register Doctor");
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        JPanel p = new JPanel(new GridLayout(5,2,10,10));
        p.setBorder(BorderFactory.createEmptyBorder(200,400,200,400));

        p.add(new JLabel("Name"));
        name = new JTextField();
        p.add(name);

        p.add(new JLabel("Email"));
        email = new JTextField();
        p.add(email);

        p.add(new JLabel("Password"));
        password = new JPasswordField();
        p.add(password);

        JButton reg = new JButton("Register");
        JButton back = new JButton("Back");

        p.add(reg);
        p.add(back);

        add(p);

        reg.addActionListener(e -> register());
        back.addActionListener(e -> { dispose(); new LoginPage(); });

        setVisible(true);
    }

    private void register() {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO users(name,email,password,role) VALUES(?,?,?,'doctor')"
            );
            ps.setString(1, name.getText());
            ps.setString(2, email.getText());
            ps.setString(3, String.valueOf(password.getPassword()));
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,"Doctor Registered");
            dispose();
            new LoginPage();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,e.getMessage());
        }
    }
}
