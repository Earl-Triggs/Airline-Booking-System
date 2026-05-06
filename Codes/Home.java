package finals;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Home extends JFrame {

    public static void main(String[] args) {
        new Home();
    }

    public Home() {
        setTitle("Aero Pacifica Airlines - Home");
        setSize(750, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);

        // Import yung picture background
        ImageIcon bgIcon = new ImageIcon(
                getClass().getResource("/images/background2.jpg")
        );

        // Background Image
        Image bgImage = bgIcon.getImage().getScaledInstance(
                750,
                700,
                Image.SCALE_SMOOTH
        );

        // Import yung picture background
        ImageIcon logoIcon = new ImageIcon(
                getClass().getResource("/images/logo.png")
        );

        // Logo Image
        Image logoImage = logoIcon.getImage().getScaledInstance(
                250,
                250,
                Image.SCALE_SMOOTH
        );

        JLabel logoLabel = new JLabel(new ImageIcon(logoImage));

        JLabel background = new JLabel(new ImageIcon(bgImage));
        JButton loginButton = new JButton("Login/Signup");
        JLabel title = new JLabel("Aero Pacifica Airlines");
        JLabel titleshadow = new JLabel("Aero Pacifica Airlines");
        JLabel tagline = new JLabel("Your wings across");
        JLabel tagline2 = new JLabel("the Pacific");
        JLabel shadow = new JLabel("Your wings across");
        JLabel shadow2 = new JLabel("the Pacific");

        loginButton.setBounds(560, 20, 150, 30);
        title.setBounds(200, 85, 1000, 50);
        titleshadow.setBounds(202, 87, 1000, 50);
        tagline.setBounds(22, 223, 1000, 100);
        shadow.setBounds(20, 220, 1000, 100);
        tagline2.setBounds(32, 293, 1000, 100);
        shadow2.setBounds(30, 290, 1000, 100);
        background.setBounds(0, 0, 750, 700);
        logoLabel.setBounds(40, 40, 160, 160);

        Font loginFont = new Font("SF UI Display", Font.PLAIN, 16);
        Font taglineFont = new Font("SF UI Display", Font.PLAIN, 60);
        Font titleFont = new Font("SF UI Display", Font.PLAIN, 45);

        loginButton.setFont(loginFont);
        title.setFont(titleFont);
        titleshadow.setFont(titleFont);
        tagline.setFont(taglineFont);
        tagline2.setFont(taglineFont);
        shadow.setFont(taglineFont);
        shadow2.setFont(taglineFont);

        title.setForeground(Color.WHITE);
        titleshadow.setForeground(Color.BLACK);
        tagline.setForeground(Color.BLACK);
        shadow.setForeground(Color.WHITE);
        tagline2.setForeground(Color.BLACK);
        shadow2.setForeground(Color.WHITE);

        loginButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                Login next = new Login();
                next.setVisible(true);
                Home.this.dispose();
            }
        });

        background.add(logoLabel);
        background.add(title);
        background.add(titleshadow);
        background.add(loginButton);
        background.add(shadow);
        background.add(shadow2);
        background.add(tagline);
        background.add(tagline2);

        add(background);

        setVisible(true);
    }
}
