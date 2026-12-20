package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginForm extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;

    public LoginForm() {
        setTitle("Freelancer PMS — Login");
        setSize(440, 460);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(util.UITheme.PRIMARY_DARK);
        setLayout(new GridBagLayout());

        JPanel card = util.UITheme.createCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(350, 360));

        JLabel titleLabel = new JLabel("Welcome back");
        titleLabel.setFont(util.UITheme.FONT_TITLE);
        titleLabel.setForeground(util.UITheme.PRIMARY_DARK);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subLabel = new JLabel("Sign in to manage your freelance projects");
        subLabel.setFont(util.UITheme.FONT_SUBTITLE);
        subLabel.setForeground(util.UITheme.TEXT_MUTED);
        subLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel userLabel = new JLabel("Username");
        util.UITheme.styleLabel(userLabel);
        userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        usernameField = new JTextField();
        util.UITheme.styleTextField(usernameField);
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel passLabel = new JLabel("Password");
        util.UITheme.styleLabel(passLabel);
        passLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        passwordField = new JPasswordField();
        util.UITheme.styleTextField(passwordField);
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);

        loginButton = new JButton("Sign In");
        util.UITheme.styleButton(loginButton);
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(subLabel);
        card.add(Box.createVerticalStrut(28));
        card.add(userLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(usernameField);
        card.add(Box.createVerticalStrut(16));
        card.add(passLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(passwordField);
        card.add(Box.createVerticalStrut(26));
        card.add(loginButton);

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(24, 24, 24, 24));
        wrapper.add(card);
        add(wrapper);

        loginButton.addActionListener(e -> attemptLogin());
        // Enter key signs in from either field.
        getRootPane().setDefaultButton(loginButton);
        usernameField.addActionListener(e -> passwordField.requestFocusInWindow());

        setVisible(true);
        usernameField.requestFocusInWindow();
    }

    private void attemptLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter both username and password.",
                    "Missing details", JOptionPane.WARNING_MESSAGE);
            return;
        }

        java.sql.Connection conn = util.DBConnection.getConnection();
        if (conn == null) {
            JOptionPane.showMessageDialog(this,
                    "Could not connect to the database.\n"
                            + "Check MySQL is running, schema.sql has been imported,\n"
                            + "and the DB_PASSWORD environment variable is set.",
                    "Database unavailable", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (conn;
             java.sql.PreparedStatement stmt = conn.prepareStatement(
                     "SELECT * FROM users WHERE username=? AND password=?")) {

            stmt.setString(1, username);
            stmt.setString(2, password);
            java.sql.ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                dispose();
                new Dashboard();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Invalid username or password. Please try again.",
                        "Sign in failed", JOptionPane.WARNING_MESSAGE);
                passwordField.setText("");
                passwordField.requestFocusInWindow();
            }
        } catch (java.sql.SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Database error during login: " + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginForm::new);
    }
}
