import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class AdminPanel extends JFrame {
    JTable table;
    DefaultTableModel model;
    JComboBox<String> box;

    public AdminPanel() {
        setTitle("Admin Panel");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        box = new JComboBox<>(new String[]{"users","appointments","medical_records","uploaded_images"});
        JButton load = new JButton("Load");
        JButton delete = new JButton("Delete");
        JButton logout = new JButton("Logout");

        JPanel top = new JPanel();
        top.add(box); top.add(load); top.add(delete); top.add(logout);
        add(top,BorderLayout.NORTH);

        model = new DefaultTableModel();
        table = new JTable(model);
        add(new JScrollPane(table));

        load.addActionListener(e->load());
        delete.addActionListener(e->delete());
        logout.addActionListener(e->{dispose();new LoginPage();});

        setVisible(true);
    }

    void load() {
        model.setRowCount(0);
        model.setColumnCount(0);
        try (Connection con = DBConnection.getConnection()) {
            ResultSet rs = con.createStatement()
                .executeQuery("SELECT * FROM "+box.getSelectedItem());
            ResultSetMetaData md = rs.getMetaData();
            for (int i=1;i<=md.getColumnCount();i++)
                model.addColumn(md.getColumnName(i));
            while (rs.next()) {
                Object[] row = new Object[md.getColumnCount()];
                for (int i=0;i<row.length;i++)
                    row[i]=rs.getObject(i+1);
                model.addRow(row);
            }
        } catch (Exception e) { }
    }

    void delete() {
        int r = table.getSelectedRow();
        if (r==-1) return;
        int id = Integer.parseInt(model.getValueAt(r,0).toString());

        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "DELETE FROM "+box.getSelectedItem()+" WHERE id=?");
            ps.setInt(1,id);
            ps.executeUpdate();
            load();
        } catch (Exception e) { }
    }
}
