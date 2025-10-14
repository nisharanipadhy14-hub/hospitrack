import javax.swing.*;
import java.awt.*;

public class HospitrackDashboard extends JFrame {
    private JButton btnPatient, btnDoctor, btnStaff, btnRoom;

    public HospitrackDashboard() {
        setTitle("Hospitrack Dashboard");
        setSize(900, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Background color
        Color warmGreen = new Color(204, 255, 204);
        getContentPane().setBackground(warmGreen);

        // Title label
        JLabel title = new JLabel("🏥 Welcome to Hospitrack", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 36));
        title.setForeground(new Color(0, 102, 0));
        title.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        // Buttons
        btnPatient = new JButton("Patient Management");
        btnDoctor = new JButton("Doctor Management");
        btnStaff = new JButton("Staff Management");
        btnRoom = new JButton("Room Allocation");

        // Style buttons: light blue background, bold black text
        JButton[] buttons = {btnPatient, btnDoctor, btnStaff, btnRoom};
        for (JButton btn : buttons) {
            btn.setFont(new Font("SansSerif", Font.BOLD, 18));
            btn.setBackground(new Color(173, 216, 230)); // light blue
            btn.setForeground(Color.BLACK); // bold black text
            btn.setFocusPainted(false);
            btn.setBorder(BorderFactory.createLineBorder(new Color(0, 102, 204), 2)); // blue border
        }

        // Button panel
        JPanel buttonPanel = new JPanel(new GridLayout(4, 1, 15, 15));
        buttonPanel.setBackground(warmGreen);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 200, 20, 200));
        buttonPanel.add(btnPatient);
        buttonPanel.add(btnDoctor);
        buttonPanel.add(btnStaff);
        buttonPanel.add(btnRoom);

        // Button actions
        btnPatient.addActionListener(e -> new PatientManagement().setVisible(true));
        btnDoctor.addActionListener(e -> new DoctorManagement().setVisible(true));
        btnStaff.addActionListener(e -> new StaffManagement().setVisible(true));
        btnRoom.addActionListener(e -> new RoomManagement().setVisible(true));

        // Layout setup
        setLayout(new BorderLayout(10, 10));
        add(title, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.CENTER);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HospitrackDashboard().setVisible(true));
    }
}