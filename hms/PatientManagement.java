import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;
import java.util.Properties;
import jakarta.mail.*;
import jakarta.mail.internet.*;

public class PatientManagement extends JFrame {
    private JTable patientTable;
    private DefaultTableModel tableModel;

    // Input fields
    private JTextField tfName, tfAddress, tfEmail, tfMobile, tfAppointmentDate, tfAppointmentTime, tfAge;
    private JComboBox<String> cbGender, cbStatus;

    // Buttons
    private JButton btnAdd, btnEdit, btnViewAll, btnBack;

    // Gmail credentials (App Password)
    private final String SENDER_EMAIL = "nisharanipadhy14@gmail.com";
    private final String APP_PASSWORD = "whwr msdy kulk ysze"; // Replace with your Gmail App Password

    public PatientManagement() {
        setTitle("Patient Management");
        setSize(1150, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(230, 255, 250));

        // Table columns
        String[] columnNames = {
            "ID", "Name", "Gender", "Age", "Address", "Email", "Mobile",
            "Appointment Date", "Time", "Status", "Send Mail"
        };
        tableModel = new DefaultTableModel(columnNames, 0) {
            public boolean isCellEditable(int row, int column) {
                return column == 10; // Only Send Mail editable
            }
        };

        patientTable = new JTable(tableModel);
        patientTable.setRowHeight(30);
        patientTable.getTableHeader().setBackground(new Color(0, 102, 102));
        patientTable.getTableHeader().setForeground(Color.WHITE);
        patientTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));

        patientTable.getColumn("Send Mail").setCellRenderer(new ButtonRenderer());
        patientTable.getColumn("Send Mail").setCellEditor(new ButtonEditor(new JCheckBox()));

        JScrollPane scrollPane = new JScrollPane(patientTable);
        scrollPane.setPreferredSize(new Dimension(1100, 250));

        // Input fields
        tfName = new JTextField(10);
        tfAge = new JTextField(5);
        tfAddress = new JTextField(10);
        tfEmail = new JTextField(12);
        tfMobile = new JTextField(10);
        tfAppointmentDate = new JTextField(10);
        tfAppointmentTime = new JTextField(8);
        cbGender = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        cbStatus = new JComboBox<>(new String[]{"Pending", "Confirmed", "Completed", "Cancelled"});

        Color inputColor = new Color(240, 248, 255);
        for (JComponent c : new JComponent[]{tfName, tfAge, tfAddress, tfEmail, tfMobile, tfAppointmentDate, tfAppointmentTime})
            c.setBackground(inputColor);

        // Input panel
        JPanel inputPanel = new JPanel(new GridLayout(3, 5, 5, 5));
        inputPanel.setBackground(new Color(230, 255, 250));

        inputPanel.add(new JLabel("Name:")); inputPanel.add(tfName);
        inputPanel.add(new JLabel("Gender:")); inputPanel.add(cbGender);
        inputPanel.add(new JLabel("Age:")); inputPanel.add(tfAge);
        inputPanel.add(new JLabel("Address:")); inputPanel.add(tfAddress);
        inputPanel.add(new JLabel("Email:")); inputPanel.add(tfEmail);
        inputPanel.add(new JLabel("Mobile:")); inputPanel.add(tfMobile);
        inputPanel.add(new JLabel("Appointment Date (YYYY-MM-DD):")); inputPanel.add(tfAppointmentDate);
        inputPanel.add(new JLabel("Time (HH:MM):")); inputPanel.add(tfAppointmentTime);
        inputPanel.add(new JLabel("Status:")); inputPanel.add(cbStatus);

        // Buttons
        btnAdd = new JButton("Add Patient");
        btnEdit = new JButton("Edit Patient");
        btnViewAll = new JButton("View All Patients");
        btnBack = new JButton("Back");

        Font btnFont = new Font("Arial", Font.BOLD, 13);
        for (JButton b : new JButton[]{btnAdd, btnEdit, btnViewAll, btnBack})
            b.setFont(btnFont);

        Color teal = new Color(0, 153, 153);
        Color blue = new Color(0, 102, 204);
        Color red = new Color(255, 102, 102);

        btnAdd.setBackground(teal); btnAdd.setForeground(Color.WHITE);
        btnEdit.setBackground(blue); btnEdit.setForeground(Color.WHITE);
        btnViewAll.setBackground(teal.darker()); btnViewAll.setForeground(Color.WHITE);
        btnBack.setBackground(red); btnBack.setForeground(Color.WHITE);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(230, 255, 250));
        buttonPanel.add(btnAdd); buttonPanel.add(btnEdit);
        buttonPanel.add(btnViewAll); buttonPanel.add(btnBack);

        // Load selected row into input fields for editing
        patientTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = patientTable.getSelectedRow();
                if (row != -1) {
                    tfName.setText(tableModel.getValueAt(row, 1).toString());
                    cbGender.setSelectedItem(tableModel.getValueAt(row, 2).toString());
                    tfAge.setText(tableModel.getValueAt(row, 3).toString());
                    tfAddress.setText(tableModel.getValueAt(row, 4).toString());
                    tfEmail.setText(tableModel.getValueAt(row, 5).toString());
                    tfMobile.setText(tableModel.getValueAt(row, 6).toString());
                    tfAppointmentDate.setText(tableModel.getValueAt(row, 7).toString());
                    tfAppointmentTime.setText(tableModel.getValueAt(row, 8).toString());
                    cbStatus.setSelectedItem(tableModel.getValueAt(row, 9).toString());
                }
            }
        });

        // Button actions
        btnAdd.addActionListener(e -> addPatientToDB());
        btnEdit.addActionListener(e -> editPatientInDB());
        btnViewAll.addActionListener(e -> loadPatientsFromDB());
        btnBack.addActionListener(e -> dispose());

        setLayout(new BorderLayout());
        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        loadPatientsFromDB();
    }

    private void addPatientToDB() {
        String sql = "INSERT INTO patients (name, gender, age, address, email, mobile, appointment_date, appointment_time, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, tfName.getText());
            pstmt.setString(2, cbGender.getSelectedItem().toString());
            pstmt.setInt(3, Integer.parseInt(tfAge.getText()));
            pstmt.setString(4, tfAddress.getText());
            pstmt.setString(5, tfEmail.getText());
            pstmt.setString(6, tfMobile.getText());
            pstmt.setString(7, tfAppointmentDate.getText());
            pstmt.setString(8, tfAppointmentTime.getText());
            pstmt.setString(9, cbStatus.getSelectedItem().toString());

            pstmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Patient added successfully!");
            clearFields(tfName, tfAge, tfAddress, tfEmail, tfMobile, tfAppointmentDate, tfAppointmentTime);
            loadPatientsFromDB();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error adding patient: " + e.getMessage());
        }
    }

    private void editPatientInDB() {
        int selectedRow = patientTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a patient to edit!");
            return;
        }

        int patientId = Integer.parseInt(tableModel.getValueAt(selectedRow, 0).toString());
        String sql = "UPDATE patients SET name=?, gender=?, age=?, address=?, email=?, mobile=?, appointment_date=?, appointment_time=?, status=? WHERE patient_id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, tfName.getText());
            pstmt.setString(2, cbGender.getSelectedItem().toString());
            pstmt.setInt(3, Integer.parseInt(tfAge.getText()));
            pstmt.setString(4, tfAddress.getText());
            pstmt.setString(5, tfEmail.getText());
            pstmt.setString(6, tfMobile.getText());
            pstmt.setString(7, tfAppointmentDate.getText());
            pstmt.setString(8, tfAppointmentTime.getText());
            pstmt.setString(9, cbStatus.getSelectedItem().toString());
            pstmt.setInt(10, patientId);

            pstmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Patient updated successfully!");
            loadPatientsFromDB();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error updating patient: " + e.getMessage());
        }
    }

    private void loadPatientsFromDB() {
        tableModel.setRowCount(0);
        String sql = "SELECT patient_id, name, gender, age, address, email, mobile, appointment_date, appointment_time, status FROM patients";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Object[] row = {
                    rs.getInt("patient_id"),
                    rs.getString("name"),
                    rs.getString("gender"),
                    rs.getInt("age"),
                    rs.getString("address"),
                    rs.getString("email"),
                    rs.getString("mobile"),
                    rs.getString("appointment_date"),
                    rs.getString("appointment_time"),
                    rs.getString("status"),
                    "Send Mail"
                };
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading patients: " + e.getMessage());
        }
    }

    private void clearFields(JTextField... fields) {
        for (JTextField tf : fields) tf.setText("");
    }

    private void sendMail(String toEmail, String name, String date) {
        try {
            Properties props = new Properties();
            props.put("mail.smtp.host", "smtp.gmail.com");
            props.put("mail.smtp.port", "587");
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");

            Session session = Session.getInstance(props, new Authenticator() {
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(SENDER_EMAIL, APP_PASSWORD);
                }
            });

            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(SENDER_EMAIL));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject("Appointment Confirmation");
            message.setText("Dear " + name + ",\n\nYour appointment on " + date +
                    " has been confirmed.\n\nBest Regards,\nHospitrack Team");

            Transport.send(message);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error sending email: " + e.getMessage());
        }
    }

    // ButtonRenderer
    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() { setOpaque(true); }
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            setText((value == null) ? "Send Mail" : value.toString());
            return this;
        }
    }

    // ButtonEditor
    class ButtonEditor extends DefaultCellEditor {
        private JButton button;
        private String label;
        private boolean clicked;
        private int row;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }

        public Component getTableCellEditorComponent(JTable table, Object value,
                                                     boolean isSelected, int row, int column) {
            this.row = row;
            label = (value == null) ? "Send Mail" : value.toString();
            button.setText(label);
            clicked = true;
            return button;
        }

        public Object getCellEditorValue() {
            if (clicked) {
                String email = (String) tableModel.getValueAt(row, 5);
                String name = (String) tableModel.getValueAt(row, 1);
                String date = (String) tableModel.getValueAt(row, 7);
                sendMail(email, name, date);
                JOptionPane.showMessageDialog(button, "Email sent to " + email);
            }
            clicked = false;
            return label;
        }

        public boolean stopCellEditing() { clicked = false; return super.stopCellEditing(); }
        protected void fireEditingStopped() { super.fireEditingStopped(); }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PatientManagement().setVisible(true));
    }
}
