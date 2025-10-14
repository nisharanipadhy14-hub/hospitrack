import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class Login extends JFrame implements ActionListener {

    JTextField userText;
    JPasswordField passText;
    JButton loginBtn;

    public Login() {
        setTitle("Hospital Management System - Login");
        setSize(400, 250);
        setLocationRelativeTo(null);
        setLayout(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // 🌿 Background for main frame
        getContentPane().setBackground(new Color(230, 255, 250)); // mint green

        JLabel userLabel = new JLabel("Username:");
        userLabel.setBounds(50, 50, 100, 30);
        add(userLabel);

        userText = new JTextField();
        userText.setBounds(150, 50, 150, 30);
        userText.setBackground(new Color(240, 248, 255)); // light blue
        add(userText);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(50, 100, 100, 30);
        add(passLabel);

        passText = new JPasswordField();
        passText.setBounds(150, 100, 150, 30);
        passText.setBackground(new Color(240, 248, 255)); // same as username field
        add(passText);

        loginBtn = new JButton("Login");
        loginBtn.setBounds(150, 150, 100, 30);
        loginBtn.addActionListener(this);

        // 🎨 Button styling
        loginBtn.setBackground(new Color(0, 153, 153)); // teal
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFont(new Font("Arial", Font.BOLD, 13));
        loginBtn.setFocusPainted(false);

        add(loginBtn);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String username = userText.getText();
        String password = new String(passText.getPassword());

        if (username.equals("admin") && password.equals("1234")) {
            // ✅ Green success panel
            JPanel successPanel = new JPanel();
            successPanel.setBackground(new Color(204, 255, 204)); // light green
            JLabel successLabel = new JLabel("✅ Login Successful!");
            successLabel.setFont(new Font("Arial", Font.BOLD, 14));
            successPanel.add(successLabel);

            JOptionPane.showMessageDialog(
                this,
                successPanel,
                "Success",
                JOptionPane.PLAIN_MESSAGE
            );

            // Open dashboard
            new HospitrackDashboard().setVisible(true);
            this.dispose();
        } else {
            // ❌ Blue or red incorrect panel
            JPanel errorPanel = new JPanel();
            errorPanel.setBackground(new Color(204, 229, 255)); // light blue
            JLabel errorLabel = new JLabel("❌ Invalid username or password");
            errorLabel.setFont(new Font("Arial", Font.BOLD, 13));
            errorPanel.add(errorLabel);

            JOptionPane.showMessageDialog(
                this,
                errorPanel,
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Login());
    }
}
