import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class DoctorPanel extends JFrame {
    int doctorId;
    JTable table;
    DefaultTableModel model;

    public DoctorPanel(int id) {
        doctorId = id;
        setTitle("Doctor Dashboard");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        model = new DefaultTableModel(
            new String[]{"ID","Patient","Date","Time","Reason","Status"},0);
        table = new JTable(model);
        add(new JScrollPane(table));

        JPanel p = new JPanel();
        JButton approve = new JButton("Approve");
        JButton reject = new JButton("Reject");
        JButton record = new JButton("Add Record");
        JButton images = new JButton("View Images");
        JButton logout = new JButton("Logout");

        p.add(approve); p.add(reject); p.add(record); p.add(images); p.add(logout);
        add(p,BorderLayout.SOUTH);

        approve.addActionListener(e->update("approved"));
        reject.addActionListener(e->update("rejected"));
        record.addActionListener(e->addRecord());
        images.addActionListener(e->viewImages());
        logout.addActionListener(e->{dispose();new LoginPage();});

        load();
        setVisible(true);
    }

    void load() {
        model.setRowCount(0);
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "SELECT a.*,u.name FROM appointments a JOIN users u ON a.patient_id=u.id WHERE doctor_id=?");
            ps.setInt(1,doctorId);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                model.addRow(new Object[]{
                    rs.getInt("id"),rs.getString("name"),
                    rs.getString("date"),rs.getString("time"),
                    rs.getString("reason"),rs.getString("status")
                });
        } catch (Exception e) { }
    }

    void update(String s) {
        int r = table.getSelectedRow();
        if (r==-1) return;
        int id = (int)model.getValueAt(r,0);
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "UPDATE appointments SET status=? WHERE id=?");
            ps.setString(1,s);
            ps.setInt(2,id);
            ps.executeUpdate();
            load();
        } catch (Exception e) { }
    }

    void addRecord() {
        int r = table.getSelectedRow();
        if (r==-1) return;
        int appId = (int)model.getValueAt(r,0);

        String diag = JOptionPane.showInputDialog("Diagnosis");
        String pres = JOptionPane.showInputDialog("Prescription");

        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO medical_records(patient_id,doctor_id,date,diagnosis,prescription) "+
                "SELECT patient_id,doctor_id,date,?,? FROM appointments WHERE id=?");
            ps.setString(1,diag);
            ps.setString(2,pres);
            ps.setInt(3,appId);
            ps.executeUpdate();
        } catch (Exception e) { }
    }

    void viewImages() {
        int r = table.getSelectedRow();
        if (r == -1) {
            JOptionPane.showMessageDialog(this, "Please select an appointment first.");
            return;
        }
        int appId = (int) model.getValueAt(r, 0);

        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "SELECT file_path, file_name FROM uploaded_images WHERE appointment_id=?");
            ps.setInt(1, appId);
            ResultSet rs = ps.executeQuery();

            java.util.List<String> files = new java.util.ArrayList<>();
            java.util.List<String> paths = new java.util.ArrayList<>();

            while (rs.next()) {
                files.add(rs.getString("file_name"));
                paths.add(rs.getString("file_path"));
            }

            if (files.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No uploaded reports found for this appointment.");
                return;
            }

            // Show list of files
            String[] fileArray = files.toArray(new String[0]);
            String selected = (String) JOptionPane.showInputDialog(this,
                "Select a file to open:", "Uploaded Reports",
                JOptionPane.QUESTION_MESSAGE, null, fileArray, fileArray[0]);

            if (selected == null) return;

            int index = files.indexOf(selected);
            String filePath = paths.get(index);
            java.io.File file = new java.io.File(filePath);

            if (!file.exists()) {
                JOptionPane.showMessageDialog(this, "File not found: " + filePath);
                return;
            }

            // Check if it's an image file
            String lowerName = selected.toLowerCase();
            if (lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg") || 
                lowerName.endsWith(".png") || lowerName.endsWith(".gif")) {
                // Display image in dialog
                ImageIcon icon = new ImageIcon(filePath);
                // Scale if too large
                if (icon.getIconWidth() > 800 || icon.getIconHeight() > 600) {
                    java.awt.Image img = icon.getImage().getScaledInstance(800, -1, java.awt.Image.SCALE_SMOOTH);
                    icon = new ImageIcon(img);
                }
                JLabel label = new JLabel(icon);
                JScrollPane scrollPane = new JScrollPane(label);
                scrollPane.setPreferredSize(new Dimension(850, 650));
                JOptionPane.showMessageDialog(this, scrollPane, "Image: " + selected, JOptionPane.PLAIN_MESSAGE);
            } else {
                // Open file with default system application
                java.awt.Desktop.getDesktop().open(file);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
}
