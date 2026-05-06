package finals;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class GuestLogin extends JFrame {

    public static void main(String[] args) {
        new GuestLogin();
    }

    public GuestLogin() {

        setTitle("Aero Pacifica Airlines - Login");
        setSize(500, 380);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);

        Font labelFont = new Font("SF UI Display", Font.PLAIN, 19);
        Font buttonFont = new Font("SF UI Display", Font.PLAIN, 19);
        Font fonts = new Font("SF UI Display", Font.PLAIN, 18);

        JLabel username = new JLabel("Username:");
        JLabel password = new JLabel("Password:");
        JTextField userField = new JTextField();
        JPasswordField passField = new JPasswordField();
        JButton login = new JButton("Login");
        JButton reset = new JButton("Reset");
        JButton back = new JButton("Back");
        JLabel noaccount = new JLabel("Dont have an account?");
        // Underline sa ilalim ng text na "Sign Up"
        JLabel signup = new JLabel("<html><u>Sign up</u></html>");

        username.setFont(labelFont);
        password.setFont(labelFont);
        userField.setFont(labelFont);
        passField.setFont(labelFont);
        login.setFont(buttonFont);
        reset.setFont(buttonFont);
        back.setFont(buttonFont);
        noaccount.setFont(fonts);
        signup.setFont(fonts);

        back.setBounds(360, 15, 100, 30);
        username.setBounds(120, 75, 120, 25);
        userField.setBounds(120, 100, 265, 25);
        password.setBounds(120, 140, 120, 25);
        passField.setBounds(120, 165, 265, 25);
        login.setBounds(120, 230, 110, 32);
        reset.setBounds(285, 230, 100, 32);
        noaccount.setBounds(120, 198, 200, 25);
        signup.setBounds(320, 198, 70, 25);

        login.addActionListener((ActionEvent e) -> {
            // Dito basic if and else lang naman gamit yung log in na kapag nagmatch then continue if not edi hindi mag continue
            String usernameInput = userField.getText();
            String passwordInput = new String(passField.getPassword());

            if (usernameInput.isEmpty() && passwordInput.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Please enter your username and password");
                return;
            }
            if (usernameInput.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Please fill out the username");
                return;
            }
            if (passwordInput.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Please fill out the password");
                return;
            }

            if (validateLogin(usernameInput, passwordInput)) {
                JOptionPane.showMessageDialog(
                        GuestLogin.this,
                        "Login Successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

                Guest next = new Guest();
                next.setVisible(true);
                GuestLogin.this.dispose();
            } else {
                JOptionPane.showMessageDialog(
                        GuestLogin.this,
                        "Wrong username or password",
                        "Login Failed",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });

        reset.addActionListener(e -> {
            userField.setText("");
            passField.setText("");
        });

        back.addActionListener((ActionEvent e) -> {
            Login homePage = new Login();
            homePage.setVisible(true);
            dispose();
        });

        signup.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                new GuestSignUp();
                dispose();
            }
        });

        username.setForeground(Color.WHITE);
        password.setForeground(Color.WHITE);
        noaccount.setForeground(Color.WHITE);
        signup.setForeground(Color.WHITE);
        getContentPane().setBackground(new Color(0, 97, 181));

        add(back);
        add(username);
        add(userField);
        add(password);
        add(passField);
        add(login);
        add(reset);
        add(noaccount);
        add(signup);

        setVisible(true);
    }

    private Connection getConnection() {
        Connection con = null;
        try {
            // Database connection dapat match yung password and username
            con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/accountdb",
                    "root",
                    "082406Sean"
            );
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return con;
    }

// Method para i-check kung tama yung username at password sa login
    private boolean validateLogin(String username, String password) {
        // SQL query para hanapin sa database yung record na may parehong username at password
        String sql = "SELECT * FROM accounttbl WHERE username = ? AND password = ?";
        try (Connection con = getConnection(); PreparedStatement pst = con.prepareStatement(sql)) {
            // I-set yung username at password sa query
            pst.setString(1, username);
            pst.setString(2, password);
            // I-execute yung query
            ResultSet rs = pst.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            // Kapag may error sa database, ipakita message at babalik ng false
            JOptionPane.showMessageDialog(this, "Database error. " + e.getMessage());
            return false;
        }
    }

}
