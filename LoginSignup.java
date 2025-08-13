package BrickBakerGame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class LoginSignup extends JFrame {
    private JTextField userField;
    private JPasswordField passField;
    private JButton loginBtn, signupBtn;
    private JLabel messageLabel;

    private Connection con;

    public LoginSignup() {
        setTitle("Login / Signup");
        setSize(350, 250);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridLayout(6, 1, 10, 10));

        userField = new JTextField();
        passField = new JPasswordField();
        loginBtn = new JButton("Login");
        signupBtn = new JButton("Signup");
        messageLabel = new JLabel("", SwingConstants.CENTER);

        add(new JLabel("Username:"));
        add(userField);
        add(new JLabel("Password:"));
        add(passField);
        add(messageLabel);

        JPanel btnPanel = new JPanel();
        btnPanel.add(loginBtn);
        btnPanel.add(signupBtn);
        add(btnPanel);

        loginBtn.addActionListener(e -> loginUser());
        signupBtn.addActionListener(e -> signupUser());

        connectDB();
    }

    private void connectDB() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            // Update URL, username, password according to your setup
            con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/brickbreaker?useSSL=false&serverTimezone=UTC",
                    "root",
                    "123456"
            );
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "DB Connection Failed: " + e.getMessage());
            System.exit(0);
        }
    }

    private void loginUser() {
        String username = userField.getText().trim();
        String password = String.valueOf(passField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Please enter username and password");
            return;
        }

        try {
            PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM users WHERE username=? AND password=?"
            );
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                messageLabel.setText("Login Successful!");
                int highScore = rs.getInt("highscore");
                SwingUtilities.invokeLater(() -> {
                    new BrickBreakerGame(username, highScore, con);
                    dispose();
                });
            } else {
                messageLabel.setText("Invalid username or password");
            }
        } catch (SQLException e) {
            messageLabel.setText("DB Error: " + e.getMessage());
        }
    }

    private void signupUser() {
        String username = userField.getText().trim();
        String password = String.valueOf(passField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Please enter username and password");
            return;
        }

        try {
            PreparedStatement check = con.prepareStatement(
                    "SELECT * FROM users WHERE username=?"
            );
            check.setString(1, username);
            ResultSet rs = check.executeQuery();
            if (rs.next()) {
                messageLabel.setText("Username already exists");
                return;
            }

            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO users(username, password, highscore) VALUES (?, ?, 0)"
            );
            ps.setString(1, username);
            ps.setString(2, password);
            ps.executeUpdate();
            messageLabel.setText("Signup successful! You can login now.");
        } catch (SQLException e) {
            messageLabel.setText("DB Error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginSignup().setVisible(true));
    }
}
