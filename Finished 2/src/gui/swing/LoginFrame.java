package gui.swing;

import auth.AuthService;
import javax.swing.ImageIcon;
import java.awt.Image;
import models.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class LoginFrame extends JFrame {
	
    private final JTextField username = new JTextField(16);
    private final JPasswordField password = new JPasswordField(16);
    private final JLabel status = new JLabel(" ");

    private final AuthService auth = new AuthService();

    public LoginFrame() {
        super("Hotel Cortez Management - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(380, 220);
        setLocationRelativeTo(null);

        var panel = new JPanel(new GridBagLayout());
        var gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int r = 0;
        gbc.gridx = 0; gbc.gridy = r; panel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1; gbc.gridy = r++; panel.add(username, gbc);

        gbc.gridx = 0; gbc.gridy = r; panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; gbc.gridy = r++; panel.add(password, gbc);

        var loginBtn = new JButton(new AbstractAction("Sign In") {
            @Override public void actionPerformed(ActionEvent e) { doLogin(); }
        });
        gbc.gridwidth = 2; gbc.gridx = 0; gbc.gridy = r++; panel.add(loginBtn, gbc);

        status.setForeground(new Color(180, 0, 0));
        gbc.gridx = 0; gbc.gridy = r; panel.add(status, gbc);

        setContentPane(panel);
        getRootPane().setDefaultButton(loginBtn);
    }

    private void doLogin() {
        String u = username.getText().trim();
        String p = new String(password.getPassword());
        if (u.isEmpty() || p.isEmpty()) { status.setText("Enter username & password."); return; }

        User user = auth.login(u, p);
        if (user == null) { status.setText("Invalid credentials."); return; }

        // Open main window
        var main = new MainFrame(user);
        main.setVisible(true);
        dispose();
    }
}
