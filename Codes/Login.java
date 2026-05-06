package finals;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Login extends JFrame {

    public static void main(String[] args) {
        new Login();
    }

    
    // Dito naman is puro buttons and label lang naman so madali lang intindihin
    public Login() {
        setTitle("Aero Pacifica Airlines - Login/Signup");
        setSize(450, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);

        Font buttonFont = new Font("SF UI Display", Font.PLAIN, 18);

        // Gumagawa ng JLabel na may text na "Please login/signup as" at naka-center yung text sa label
        JLabel please = new JLabel("Please login/signup as", SwingConstants.CENTER);
        JButton admin = new JButton("Admin");
        JButton guest = new JButton("Guest");
        JButton home = new JButton("Home");

        please.setFont(buttonFont);
        admin.setFont(buttonFont);
        guest.setFont(buttonFont);
        home.setFont(buttonFont);

        please.setBounds(70, 75, 300, 30);
        admin.setBounds(95, 120, 120, 40);
        guest.setBounds(235, 120, 120, 40);
        home.setBounds(315, 15, 100, 30);

        admin.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                AdminLogin adminLogin = new AdminLogin();
                adminLogin.setVisible(true);
                Login.this.dispose();
            }
        });

        guest.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                GuestLogin guest = new GuestLogin();
                guest.setVisible(true);
                Login.this.dispose();
            }
        });

        home.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                Home homePage = new Home();
                homePage.setVisible(true);
                Login.this.dispose();
            }
        });

        please.setForeground(Color.WHITE);
        getContentPane().setBackground(new Color(0, 97, 181));

        add(please);
        add(admin);
        add(guest);
        add(home);

        setVisible(true);
    }
}
