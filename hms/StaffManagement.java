import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class StaffManagement extends JFrame {

    private JTable staffTable;
    private DefaultTableModel tableModel;
    private JTextField tfStaffID, tfName, tfAddress, tfEmail, tfMobile, tfShiftTime;
    private JComboBox<String> cbRole;
    private JButton btnAdd, btnEdit, btnViewAll, btnBack;

    public StaffManagement() {
        setTitle("Staff Management");
        setSize(1000, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        Color bgColor = new Color(230, 255, 250);
        getContentPane().setBackground(bgColor);

        // === TABLE SETUP ===
        String[] columnNames = {"Staff ID", "Name", "Address", "Email", "Mobile", "Role", "Shift Time"};
        tableModel = new DefaultTableModel(columnNames, 0);
        staffTable = new JTable(tableModel);
        staffTable.setRowHeight(25);
        staffTable.setFont(new Font("Arial", Font.PLAIN, 13));
        staffTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        staffTable.getTableHeader().setBackground(new Color(0, 102, 102));
        staffTable.getTableHeader().setForeground(Color.WHITE);
        JScrollPane scrollPane = new JScrollPane(staffTable);

        // === INPUT FIELDS ===
        tfStaffID = new JTextField(8);
        tfName = new JTextField(10);
        tfAddress = new JTextField(10);
        tfEmail = new JTextField(12);
        tfMobile = new JTextField(10);
        tfShiftTime = new JTextField(10);
        cbRole = new JComboBox<>(new String[]{"Nurse", "Wardboy", "Receptionist", "Cleaner", "Technician"});

        Color inputColor = new Color(240, 248, 255);
        for (JComponent c : new JComponent[]{tfStaffID, tfName, tfAddress, tfEmail, tfMobile, tfShiftTime, cbRole})
            c.setBackground(inputColor);

        // === BUTTONS ===
        btnAdd = new JButton("Add Staff");
        btnEdit = new JButton("Edit Staff");
        btnViewAll = new JButton("View All");
        btnBack = new JButton("Back");

        Font btnFont = new Font("Arial", Font.BOLD, 13);
        Color teal = new Color(0, 153, 153);
        Color blue = new Color(0, 102, 204);
        Color red = new Color(255, 102, 102);

        JButton[] buttons = {btnAdd, btnEdit, btnViewAll, btnBack};
        Color[] colors = {teal, blue, teal.darker(), red};
        for (int i = 0; i < buttons.length; i++) {
            buttons[i].setFont(btnFont);
            buttons[i].setForeground(Color.WHITE);
            buttons[i].setBackground(colors[i]);
        }

        // === TITLE ===
        JLabel titleLabel = new JLabel("Staff Management", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(0, 102, 102));

        // === INPUT PANEL ===
        JPanel inputPanel = new JPanel(new GridLayout(2, 1, 10, 5));
        inputPanel.setBackground(bgColor);
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        row1.setBackground(bgColor);
        row1.add(new JLabel("Staff ID:")); row1.add(tfStaffID);
        row1.add(new JLabel("Name:")); row1.add(tfName);
        row1.add(new JLabel("Address:")); row1.add(tfAddress);
        row1.add(new JLabel("Email:")); row1.add(tfEmail);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        row2.setBackground(bgColor);
        row2.add(new JLabel("Mobile:")); row2.add(tfMobile);
        row2.add(new JLabel("Role:")); row2.add(cbRole);
        row2.add(new JLabel("Shift Time:")); row2.add(tfShiftTime);

        inputPanel.add(row1);
        inputPanel.add(row2);

        // === BUTTON PANEL ===
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(bgColor);
        for (JButton b : buttons) buttonPanel.add(b);

        // === LAYOUT ===
        setLayout(new BorderLayout());
        add(titleLabel, BorderLayout.NORTH);
        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // === EVENT HANDLERS ===
        loadStaffFromDB();

        btnAdd.addActionListener(e -> addStaffToDB());
        btnEdit.addActionListener(e -> editStaffInDB());
        btnViewAll.addActionListener(e -> loadStaffFromDB());
        btnBack.addActionListener(e -> {
            dispose();
            new HospitrackDashboard().setVisible(true);
        });

        // Load selected row into fields
        staffTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent evt) {
                int row = staffTable.getSelectedRow();
                if (row != -1) {
                    tfStaffID.setText(tableModel.getValueAt(row, 0).toString());
                    tfName.setText(tableModel.getValueAt(row, 1).toString());
                    tfAddress.setText(tableModel.getValueAt(row, 2).toString());
                    tfEmail.setText(tableModel.getValueAt(row, 3).toString());
                    tfMobile.setText(tableModel.getValueAt(row, 4).toString());
                    cbRole.setSelectedItem(tableModel.getValueAt(row, 5).toString());
                    tfShiftTime.setText(tableModel.getValueAt(row, 6).toString());
                }
            }
        });
    }

    // === CLEAR FIELDS ===
    private void clearFields() {
        tfStaffID.setText("");
        tfName.setText("");
        tfAddress.setText("");
        tfEmail.setText("");
        tfMobile.setText("");
        tfShiftTime.setText("");
        cbRole.setSelectedIndex(0);
    }

    // === LOAD STAFF ===
    private void loadStaffFromDB() {
        tableModel.setRowCount(0);
        String sql = "SELECT * FROM staff";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getString("staff_id"),
                        rs.getString("name"),
                        rs.getString("address"),
                        rs.getString("email"),
                        rs.getString("mobile"),
                        rs.getString("role"),
                        rs.getString("shift_time")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading staff: " + e.getMessage());
        }
    }

    // === ADD STAFF ===
    private void addStaffToDB() {
        if (tfStaffID.getText().isEmpty() || tfName.getText().isEmpty() || tfMobile.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill Staff ID, Name, and Mobile.");
            return;
        }

        String sql = "INSERT INTO staff (staff_id, name, address, email, mobile, role, shift_time) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, tfStaffID.getText());
            pstmt.setString(2, tfName.getText());
            pstmt.setString(3, tfAddress.getText());
            pstmt.setString(4, tfEmail.getText());
            pstmt.setString(5, tfMobile.getText());
            pstmt.setString(6, cbRole.getSelectedItem().toString());
            pstmt.setString(7, tfShiftTime.getText());

            pstmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Staff added successfully!");
            clearFields();
            loadStaffFromDB();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error adding staff: " + e.getMessage());
        }
    }

    // === EDIT STAFF ===
    private void editStaffInDB() {
        String staffID = tfStaffID.getText().trim();
        if (staffID.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a staff record or enter Staff ID to edit.");
            return;
        }

        String sql = "UPDATE staff SET name=?, address=?, email=?, mobile=?, role=?, shift_time=? WHERE staff_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, tfName.getText());
            pstmt.setString(2, tfAddress.getText());
            pstmt.setString(3, tfEmail.getText());
            pstmt.setString(4, tfMobile.getText());
            pstmt.setString(5, cbRole.getSelectedItem().toString());
            pstmt.setString(6, tfShiftTime.getText());
            pstmt.setString(7, staffID);

            int updated = pstmt.executeUpdate();
            if (updated > 0) {
                JOptionPane.showMessageDialog(this, "Staff updated successfully!");
                loadStaffFromDB();
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "No record found for Staff ID: " + staffID);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error updating staff: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StaffManagement().setVisible(true));
    }
}
