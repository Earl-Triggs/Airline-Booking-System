package finals;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class AdminLogin extends JFrame {

    public static void main(String[] args) {
        new AdminLogin();
    }

    public AdminLogin() {

        setTitle("Aero Pacifica Airlines - Login as Admin");
        setSize(500, 360);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);

        Font labelFont = new Font("SF UI Display", Font.PLAIN, 19);
        Font buttonFont = new Font("SF UI Display", Font.PLAIN, 19);

        JLabel username = new JLabel("Username:");
        JLabel password = new JLabel("Password:");

        JTextField userField = new JTextField();
        JPasswordField passField = new JPasswordField();

        JButton login = new JButton("Login");
        JButton reset = new JButton("Reset");
        JButton back = new JButton("Back");

        username.setFont(labelFont);
        password.setFont(labelFont);
        userField.setFont(labelFont);
        passField.setFont(labelFont);
        login.setFont(buttonFont);
        reset.setFont(buttonFont);
        back.setFont(buttonFont);

        back.setBounds(360, 15, 100, 30);

        username.setBounds(120, 90, 120, 25);
        userField.setBounds(120, 115, 265, 25);

        password.setBounds(120, 155, 120, 25);
        passField.setBounds(120, 180, 265, 25);

        login.setBounds(120, 235, 110, 32);
        reset.setBounds(275, 235, 110, 32);

        login.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {

                String usernameInput = userField.getText();
                String passwordInput = new String(passField.getPassword());

                if (usernameInput.isEmpty() && passwordInput.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Please enter your username and password");
                } else if (usernameInput.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Please fill out the username");
                } else if (passwordInput.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Please fill out the password");
                } else if (usernameInput.equals("admin") && passwordInput.equals("admin")) {
                    JOptionPane.showMessageDialog(
                            AdminLogin.this,
                            "Login Successfully!",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                    Admin adminPage = new Admin();
                    adminPage.setVisible(true);
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(null, "Wrong username or password");
                }
            }
        });

        reset.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                userField.setText("");
                passField.setText("");
            }
        });

        back.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                Login homePage = new Login();
                homePage.setVisible(true);
                dispose();
            }
        });

        username.setForeground(Color.WHITE);
        password.setForeground(Color.WHITE);

        getContentPane().setBackground(new Color(0, 97, 181));

        add(back);
        add(username);
        add(userField);
        add(password);
        add(passField);
        add(login);
        add(reset);

        setVisible(true);
    }
}
