package finals;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class GuestSignUp extends JFrame {

    public static void main(String[] args) {
        new GuestSignUp();
    }

    public GuestSignUp() {

        // Pagset ng window title, size, center, manual positioning
        setTitle("Aero Pacifica Airlines - Sign Up");
        setSize(500, 380);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);

        // Fonts
        Font font = new Font("SF UI Display", Font.PLAIN, 19);
        Font fonts = new Font("SF UI Display", Font.PLAIN, 17);

        JLabel usernameLabel = new JLabel("Username: ");
        JLabel passwordLabel = new JLabel("Password: ");
        JButton home = new JButton("Home");

        JTextField userField = new JTextField();
        JPasswordField passField = new JPasswordField();

        JButton signup = new JButton("Create Account");
        JButton back = new JButton("Back");

        usernameLabel.setFont(font);
        passwordLabel.setFont(font);
        userField.setFont(font);
        passField.setFont(font);
        signup.setFont(fonts);
        back.setFont(fonts);
        home.setFont(font);

        usernameLabel.setBounds(120, 75, 120, 25);
        userField.setBounds(120, 100, 265, 25);
        passwordLabel.setBounds(120, 140, 120, 25);
        passField.setBounds(120, 165, 265, 25);

        signup.setBounds(120, 225, 160, 32);
        back.setBounds(305, 225, 80, 32);
        home.setBounds(360, 15, 100, 30);

        signup.addActionListener(e -> {
            // Kinukuha yung username and password then itatanggal yung extra white spaces
            String u = userField.getText().trim();
            String p = new String(passField.getPassword()).trim();

            // Kapag walang laman yung mga fields, may lalabas na message
            if (u.isEmpty() || p.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill out all fields");
                return;
            }

            // Kapag nageexist na yung username, may lalabas na message na meron na ganong username
            if (isUsernameExists(u)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Username already exists. Please choose another.",
                        "Duplicate Account",
                        JOptionPane.WARNING_MESSAGE
                );
                userField.requestFocus();
                return;
            }

            // Kung valid at unique, i-insert sa database
            insertGuest(u, p);
        });

        // Babalik lang sa login page
        back.addActionListener(e -> {
            new GuestLogin();
            dispose();
        });

        home.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                Home homePage = new Home();
                homePage.setVisible(true);
                GuestSignUp.this.dispose();
            }
        });

        getContentPane().setBackground(new Color(0, 97, 181));
        usernameLabel.setForeground(Color.WHITE);
        passwordLabel.setForeground(Color.WHITE);

        add(usernameLabel);
        add(userField);
        add(passwordLabel);
        add(passField);
        add(signup);
        add(back);
        add(home);

        setVisible(true);
    }

    private Connection getConnection() {
        // Database connection
        Connection con = null;
        try {
            con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/accountdb",
                    "root",
                    "082406Sean"
            );
            System.out.println("Database connected");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return con;
    }

    private boolean isUsernameExists(String username) {
        // SQL query, tinitignan lang kung may record na may parehong username
        String sql = "SELECT 1 FROM accounttbl WHERE username = ?";

        try (Connection con = getConnection(); PreparedStatement pst = con.prepareStatement(sql)) {

            // I-set yung username sa query
            pst.setString(1, username);
            // Kapag may nahanap, ibig sabihin existing na yung username, so babalik ng true
            return pst.executeQuery().next();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error. " + e.getMessage());
            return true;
        }
    }

    private void insertGuest(String username, String password) {
        // Iinsert yung username and password sa database
        String sql = "INSERT INTO accounttbl (username, password) VALUES (?, ?)";

        try (Connection con = getConnection(); PreparedStatement pst = con.prepareStatement(sql)) {

            // I-set yung values ng username at password sa query
            pst.setString(1, username);
            pst.setString(2, password);
            pst.executeUpdate();

            // Ipakita sa user na successful yung account creation
            JOptionPane.showMessageDialog(this, "Account created successfully");

            // Pagkatapos successful, buksan yung Login page at isara yung Sign Up window
            new GuestLogin().setVisible(true);
            this.dispose();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
