import java.awt.*;
import java.io.*;
import java.nio.file.*;
import java.sql.*;
import javax.swing.*;

public class PatientPanel extends JFrame {
    private int userId;
    private JComboBox<String> doctorList;
    private JTextField dateField, timeField, reasonField;

    public PatientPanel(int userId) {
        this.userId = userId;
        setTitle("Patient Dashboard");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(30, 30, 30));
        setLayout(new BorderLayout());

        JLabel title = new JLabel("Patient Dashboard", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Color.WHITE);
        add(title, BorderLayout.NORTH);

        JPanel panel = new JPanel(new GridLayout(7,2,10,10));
        panel.setBorder(BorderFactory.createEmptyBorder(100,400,100,400));
        panel.setBackground(new Color(30, 30, 30));

        doctorList = new JComboBox<>();
        populateDoctorList();

        dateField = new JTextField();
        timeField = new JTextField();
        reasonField = new JTextField();

        panel.add(createLabel("Doctor"));
        panel.add(doctorList);
        panel.add(createLabel("Date (YYYY-MM-DD)"));
        panel.add(dateField);
        panel.add(createLabel("Time (HH:MM:SS)"));
        panel.add(timeField);
        panel.add(createLabel("Reason"));
        panel.add(reasonField);

        JButton book = createButton("Book Appointment");
        JButton upload = createButton("Upload Report");
        JButton history = createButton("View Appointments");
        JButton records = createButton("Medical Records");
        JButton logout = createButton("Logout");

        panel.add(book);
        panel.add(upload);
        panel.add(history);
        panel.add(records);
        panel.add(logout);

        add(panel, BorderLayout.CENTER);

        book.addActionListener(e -> bookAppointment());
        upload.addActionListener(e -> uploadImage());
        history.addActionListener(e -> showHistory());
        records.addActionListener(e -> viewRecords());
        logout.addActionListener(e -> { dispose(); new LoginPage(); });

        setVisible(true);
    }

    private JLabel createLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(Color.WHITE);
        return l;
    }

    private JButton createButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(new Color(70,130,180));
        b.setForeground(Color.BLACK);
        return b;
    }

    private void populateDoctorList() {
        try (Connection con = DBConnection.getConnection()) {
            ResultSet rs = con.createStatement()
                .executeQuery("SELECT id,name FROM users WHERE role='doctor'");
            while (rs.next())
                doctorList.addItem(rs.getString("name")+" (ID:"+rs.getInt("id")+")");
        } catch (Exception e) { }
    }

    private void bookAppointment() {
        try (Connection con = DBConnection.getConnection()) {
            String doc = doctorList.getSelectedItem().toString();
            int doctorId = Integer.parseInt(doc.substring(doc.indexOf("ID:")+3, doc.indexOf(")")));

            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO appointments(patient_id,doctor_id,date,time,reason,status) VALUES(?,?,?,?,?,'pending')");
            ps.setInt(1,userId);
            ps.setInt(2,doctorId);
            ps.setString(3,dateField.getText());
            ps.setString(4,timeField.getText());
            ps.setString(5,reasonField.getText());
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,"Appointment Booked");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,e.getMessage());
        }
    }

    private void uploadImage() {
        // First, get list of user's appointments to choose from
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "SELECT id, date, reason FROM appointments WHERE patient_id=?");
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            
            java.util.List<String> appointments = new java.util.ArrayList<>();
            while (rs.next()) {
                appointments.add("ID:" + rs.getInt("id") + " - " + rs.getString("date") + " - " + rs.getString("reason"));
            }
            
            if (appointments.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No appointments found. Please book an appointment first.");
                return;
            }
            
            String[] appArray = appointments.toArray(new String[0]);
            String selected = (String) JOptionPane.showInputDialog(this, 
                "Select Appointment:", "Upload Report",
                JOptionPane.QUESTION_MESSAGE, null, appArray, appArray[0]);
            
            if (selected == null) return;
            
            // Extract appointment ID from selection
            int appId = Integer.parseInt(selected.substring(3, selected.indexOf(" -")));

            JFileChooser fc = new JFileChooser();
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File f = fc.getSelectedFile();
                Files.createDirectories(Paths.get("uploads"));
                String dest = "uploads/user_" + userId + "_app_" + appId + "_" + f.getName();
                Files.copy(f.toPath(), Paths.get(dest), StandardCopyOption.REPLACE_EXISTING);

                PreparedStatement insertPs = con.prepareStatement(
                    "INSERT INTO uploaded_images(user_id,appointment_id,file_path,file_name) VALUES(?,?,?,?)");
                insertPs.setInt(1, userId);
                insertPs.setInt(2, appId);
                insertPs.setString(3, dest);
                insertPs.setString(4, f.getName());
                insertPs.executeUpdate();

                JOptionPane.showMessageDialog(this, "Image Uploaded Successfully!");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void showHistory() {
        try (Connection con = DBConnection.getConnection()) {
            ResultSet rs = con.prepareStatement(
                "SELECT * FROM appointments WHERE patient_id=?")
                .executeQuery();
            JTextArea ta = new JTextArea();
            while (rs.next())
                ta.append("ID:"+rs.getInt("id")+" "+rs.getString("date")+" "+rs.getString("status")+"\n");
            JOptionPane.showMessageDialog(this,new JScrollPane(ta));
        } catch (Exception e) { }
    }

    private void viewRecords() {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM medical_records WHERE patient_id=?");
            ps.setInt(1,userId);
            ResultSet rs = ps.executeQuery();
            JTextArea ta = new JTextArea();
            while (rs.next())
                ta.append(rs.getString("diagnosis")+" | "+rs.getString("prescription")+"\n");
            JOptionPane.showMessageDialog(this,new JScrollPane(ta));
        } catch (Exception e) { }
    }
}
