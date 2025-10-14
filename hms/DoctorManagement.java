import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class DoctorManagement extends JFrame {
    private JTable doctorTable;
    private DefaultTableModel tableModel;
    private JTextField tfName, tfSpecialization, tfEmail, tfMobile;
    private JButton btnAdd, btnEdit, btnViewAll, btnBack, btnDelete; // 🆕 Added delete button

    public DoctorManagement() {
        setTitle("Doctor Management");
        setSize(800, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // 🌿 Background color for entire window
        getContentPane().setBackground(new Color(230, 255, 250)); // mint green

        // Table Model and JTable
        String[] columnNames = {"Doctor ID", "Name", "Specialization", "Email", "Mobile"};
        tableModel = new DefaultTableModel(columnNames, 0);
        doctorTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(doctorTable);

        // 🩵 Table header color styling
        doctorTable.getTableHeader().setBackground(new Color(0, 102, 102)); // dark teal
        doctorTable.getTableHeader().setForeground(Color.WHITE);
        doctorTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));

        // Input Fields
        tfName = new JTextField(10);
        tfSpecialization = new JTextField(10);
        tfEmail = new JTextField(15);
        tfMobile = new JTextField(10);

        // 🩵 Input field color
        Color inputColor = new Color(240, 248, 255); // light bluish
        tfName.setBackground(inputColor);
        tfSpecialization.setBackground(inputColor);
        tfEmail.setBackground(inputColor);
        tfMobile.setBackground(inputColor);

        // Buttons
        btnAdd = new JButton("Add Doctor");
        btnEdit = new JButton("Edit Doctor");
        btnViewAll = new JButton("View All Doctors");
        btnBack = new JButton("Back");
        btnDelete = new JButton("Delete Doctor"); // 🆕 Added

        // 🎨 Button colors and font
        Font btnFont = new Font("Arial", Font.BOLD, 13);
        Color teal = new Color(0, 153, 153);
        Color blue = new Color(0, 102, 204);
        Color red = new Color(255, 102, 102);

        btnAdd.setBackground(teal);
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setFont(btnFont);
        btnAdd.setFocusPainted(false);

        btnEdit.setBackground(blue);
        btnEdit.setForeground(Color.WHITE);
        btnEdit.setFont(btnFont);
        btnEdit.setFocusPainted(false);

        btnViewAll.setBackground(teal.darker());
        btnViewAll.setForeground(Color.WHITE);
        btnViewAll.setFont(btnFont);
        btnViewAll.setFocusPainted(false);

        btnBack.setBackground(red);
        btnBack.setForeground(Color.WHITE);
        btnBack.setFont(btnFont);
        btnBack.setFocusPainted(false);

        btnDelete.setBackground(new Color(204, 0, 0)); // 🆕 Deep red
        btnDelete.setForeground(Color.WHITE);
        btnDelete.setFont(btnFont);
        btnDelete.setFocusPainted(false);

        // Input Panel
        JPanel inputPanel = new JPanel(new GridLayout(2, 4, 5, 5));
        inputPanel.setBackground(new Color(230, 255, 250)); // mint green
        inputPanel.add(new JLabel("Name:"));
        inputPanel.add(tfName);
        inputPanel.add(new JLabel("Specialization:"));
        inputPanel.add(tfSpecialization);
        inputPanel.add(new JLabel("Email:"));
        inputPanel.add(tfEmail);
        inputPanel.add(new JLabel("Mobile:"));
        inputPanel.add(tfMobile);

        // Button Panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(230, 255, 250)); // same background
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnEdit);
        buttonPanel.add(btnViewAll);
        buttonPanel.add(btnDelete); // 🆕 Added to panel
        buttonPanel.add(btnBack);

        // Add listeners
        btnAdd.addActionListener(e -> addDoctor());
        btnEdit.addActionListener(e -> editDoctor());
        btnViewAll.addActionListener(e -> loadDoctorsFromDB());
        btnDelete.addActionListener(e -> deleteDoctor()); // 🆕 Added action listener
        btnBack.addActionListener(e -> {
            dispose();
            new HospitrackDashboard().setVisible(true);
        });

        // Auto-fill fields on row selection
        doctorTable.getSelectionModel().addListSelectionListener(e -> {
            int selectedRow = doctorTable.getSelectedRow();
            if (selectedRow != -1) {
                tfName.setText(tableModel.getValueAt(selectedRow, 1).toString());
                tfSpecialization.setText(tableModel.getValueAt(selectedRow, 2).toString());
                tfEmail.setText(tableModel.getValueAt(selectedRow, 3).toString());
                tfMobile.setText(tableModel.getValueAt(selectedRow, 4).toString());
            }
        });

        // Layout
        setLayout(new BorderLayout());
        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        loadDoctorsFromDB(); // Load data at startup
    }

    private void addDoctor() {
        String name = tfName.getText();
        String spec = tfSpecialization.getText();
        String email = tfEmail.getText();
        String mobile = tfMobile.getText();

        if (name.isEmpty() || spec.isEmpty() || email.isEmpty() || mobile.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO doctors (name, specialization, email, mobile) VALUES (?, ?, ?, ?)");
            ps.setString(1, name);
            ps.setString(2, spec);
            ps.setString(3, email);
            ps.setString(4, mobile);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Doctor added successfully!");
            loadDoctorsFromDB();
            clearFields();

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error adding doctor: " + e.getMessage());
        }
    }

    private void editDoctor() {
        int selectedRow = doctorTable.getSelectedRow();
        if (selectedRow != -1) {
            try {
                int doctorId = (int) tableModel.getValueAt(selectedRow, 0);
                String name = tfName.getText();
                String spec = tfSpecialization.getText();
                String email = tfEmail.getText();
                String mobile = tfMobile.getText();

                try (Connection conn =DBConnection.getConnection()) {
                    PreparedStatement ps = conn.prepareStatement(
                            "UPDATE doctors SET name=?, specialization=?, email=?, mobile=? WHERE doctor_id=?");
                    ps.setString(1, name);
                    ps.setString(2, spec);
                    ps.setString(3, email);
                    ps.setString(4, mobile);
                    ps.setInt(5, doctorId);
                    ps.executeUpdate();

                    JOptionPane.showMessageDialog(this, "Doctor updated successfully!");
                    loadDoctorsFromDB();
                    clearFields();
                }

            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error updating doctor: " + e.getMessage());
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a doctor to edit.");
        }
    }

    // 🆕 DELETE FUNCTION
    private void deleteDoctor() {
        int selectedRow = doctorTable.getSelectedRow();
        if (selectedRow != -1) {
            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to delete this doctor?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION
            );
            if (confirm == JOptionPane.YES_OPTION) {
                int doctorId = (int) tableModel.getValueAt(selectedRow, 0);
                try (Connection conn = DBConnection.getConnection()) {
                    PreparedStatement ps = conn.prepareStatement("DELETE FROM doctors WHERE doctor_id=?");
                    ps.setInt(1, doctorId);
                    ps.executeUpdate();

                    JOptionPane.showMessageDialog(this, "Doctor deleted successfully!");
                    loadDoctorsFromDB();
                    clearFields();
                } catch (SQLException e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Error deleting doctor: " + e.getMessage());
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a doctor to delete.");
        }
    }

    private void loadDoctorsFromDB() {
        tableModel.setRowCount(0);
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM doctors ORDER BY doctor_id ASC")) {

            while (rs.next()) {
                Object[] row = {
                        rs.getInt("doctor_id"),
                        rs.getString("name"),
                        rs.getString("specialization"),
                        rs.getString("email"),
                        rs.getString("mobile")
                };
                tableModel.addRow(row);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading doctors: " + e.getMessage());
        }
    }

    private void clearFields() {
        tfName.setText("");
        tfSpecialization.setText("");
        tfEmail.setText("");
        tfMobile.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DoctorManagement().setVisible(true));
    }
}
