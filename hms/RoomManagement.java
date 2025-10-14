import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;

public class RoomManagement extends JFrame {
    private JTable roomTable;
    private DefaultTableModel tableModel;

    // Input fields
    private JTextField tfRoomID, tfCapacity, tfAssignedStaff;
    private JComboBox<String> cbRoomType;
    private JCheckBox cbAvailable;

    // Buttons
    private JButton btnAdd, btnEdit, btnViewAll, btnBack;

    public RoomManagement() {
        setTitle("Room Management");
        setSize(900, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // ===== Colors (matching your Patient Management look) =====
        Color mintBackground = new Color(230, 255, 250);   // soft mint green
        Color tealHeader = new Color(0, 102, 102);         // dark teal text
        Color buttonBlue = new Color(0, 153, 204);         // add/edit blue
        Color buttonGreen = new Color(0, 128, 128);        // view teal
        Color buttonRed = new Color(255, 102, 102);        // back red
        Color tableHeaderColor = new Color(0, 102, 102);   // teal for table headers

        // ===== Table setup =====
        String[] columnNames = {"Room ID", "Type", "Capacity", "Available", "Assigned Staff"};
        tableModel = new DefaultTableModel(columnNames, 0);
        roomTable = new JTable(tableModel);
        roomTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        roomTable.setRowHeight(24);

        JTableHeader header = roomTable.getTableHeader();
        header.setBackground(tableHeaderColor);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JScrollPane scrollPane = new JScrollPane(roomTable);

        // ===== Input fields =====
        tfRoomID = new JTextField(6);
        tfCapacity = new JTextField(5);
        tfAssignedStaff = new JTextField(10);
        cbRoomType = new JComboBox<>(new String[]{"ICU", "General", "Private", "Emergency"});
        cbAvailable = new JCheckBox("Available");
        cbAvailable.setBackground(mintBackground);
        cbAvailable.setForeground(tealHeader);

        // ===== Input layout =====
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row1.setBackground(mintBackground);
        row1.add(labelStyled("Room ID:", tealHeader));
        row1.add(tfRoomID);
        row1.add(labelStyled("Type:", tealHeader));
        row1.add(cbRoomType);
        row1.add(labelStyled("Capacity:", tealHeader));
        row1.add(tfCapacity);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row2.setBackground(mintBackground);
        row2.add(cbAvailable);
        row2.add(labelStyled("Assigned Staff:", tealHeader));
        row2.add(tfAssignedStaff);

        JPanel inputPanel = new JPanel(new GridLayout(2, 1));
        inputPanel.setBackground(mintBackground);
        inputPanel.add(row1);
        inputPanel.add(row2);

        // ===== Buttons =====
        btnAdd = styledButton("Add Room", buttonBlue, Color.WHITE);
        btnEdit = styledButton("Edit Room", buttonBlue, Color.WHITE);
        btnViewAll = styledButton("View All Rooms", buttonGreen, Color.WHITE);
        btnBack = styledButton("Back", buttonRed, Color.WHITE);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(mintBackground);
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnEdit);
        buttonPanel.add(btnViewAll);
        buttonPanel.add(btnBack);

        // ===== Load data at startup =====
        loadRoomsFromDB();

        // ===== Button actions =====
        btnAdd.addActionListener(e -> addRoomToDB());
        btnEdit.addActionListener(e -> editRoomInDB());
        btnViewAll.addActionListener(e -> loadRoomsFromDB());
        btnBack.addActionListener(e -> {
            dispose();
            new HospitrackDashboard().setVisible(true);
        });

        // ===== Fill form when table row selected =====
        roomTable.getSelectionModel().addListSelectionListener(e -> {
            int row = roomTable.getSelectedRow();
            if (row != -1) {
                tfRoomID.setText(tableModel.getValueAt(row, 0).toString());
                cbRoomType.setSelectedItem(tableModel.getValueAt(row, 1));
                tfCapacity.setText(tableModel.getValueAt(row, 2).toString());
                cbAvailable.setSelected(tableModel.getValueAt(row, 3).toString().equalsIgnoreCase("Yes"));
                tfAssignedStaff.setText(tableModel.getValueAt(row, 4).toString());
            }
        });

        // ===== Frame Layout =====
        setLayout(new BorderLayout());
        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        getContentPane().setBackground(mintBackground);
    }

    // === Helper method: styled label ===
    private JLabel labelStyled(String text, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(color);
        return label;
    }

    // === Helper method: styled button ===
    private JButton styledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(6, 15, 6, 15));

        // Simple hover effect
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(bg.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(bg);
            }
        });
        return btn;
    }

    // === Database operations ===
    private void addRoomToDB() {
        String roomID = tfRoomID.getText();
        String roomType = cbRoomType.getSelectedItem().toString();
        String capacityStr = tfCapacity.getText();
        boolean available = cbAvailable.isSelected();
        String assignedStaff = tfAssignedStaff.getText();

        if (roomID.isEmpty() || capacityStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all required fields.");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement(
                    "INSERT INTO rooms (room_id, room_type, capacity, available, assigned_staff) VALUES (?, ?, ?, ?, ?)");
            pstmt.setString(1, roomID);
            pstmt.setString(2, roomType);
            pstmt.setInt(3, Integer.parseInt(capacityStr));
            pstmt.setBoolean(4, available);
            pstmt.setString(5, assignedStaff.isEmpty() ? null : assignedStaff);

            pstmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Room added successfully!");

            loadRoomsFromDB();
            clearFields(tfRoomID, tfCapacity, tfAssignedStaff);
            cbRoomType.setSelectedIndex(0);
            cbAvailable.setSelected(false);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error adding room: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void editRoomInDB() {
        int selectedRow = roomTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a room to edit.");
            return;
        }

        String roomID = tfRoomID.getText();
        String roomType = cbRoomType.getSelectedItem().toString();
        String capacityStr = tfCapacity.getText();
        boolean available = cbAvailable.isSelected();
        String assignedStaff = tfAssignedStaff.getText();

        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement(
                    "UPDATE rooms SET room_type=?, capacity=?, available=?, assigned_staff=? WHERE room_id=?");
            pstmt.setString(1, roomType);
            pstmt.setInt(2, Integer.parseInt(capacityStr));
            pstmt.setBoolean(3, available);
            pstmt.setString(4, assignedStaff.isEmpty() ? null : assignedStaff);
            pstmt.setString(5, roomID);

            pstmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Room updated successfully!");
            loadRoomsFromDB();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error updating room: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void loadRoomsFromDB() {
        tableModel.setRowCount(0);
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM rooms ORDER BY room_id ASC")) {

            while (rs.next()) {
                Object[] row = {
                        rs.getString("room_id"),
                        rs.getString("room_type"),
                        rs.getInt("capacity"),
                        rs.getBoolean("available") ? "Yes" : "No",
                        rs.getString("assigned_staff") != null ? rs.getString("assigned_staff") : "-"
                };
                tableModel.addRow(row);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading rooms: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void clearFields(JTextField... fields) {
        for (JTextField tf : fields) tf.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RoomManagement().setVisible(true));
    }
}
