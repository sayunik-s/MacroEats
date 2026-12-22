package ui;

import service.LoginService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;

public class LoginUI extends JFrame {

    JTextField txtUser;
    JPasswordField txtPass;

    //slideshow fields
    private JLabel slideshowLabel;
    private String[] imagePaths = {
            "/pics/macro.jpg",
            "/pics/macro1.jpg",
            "/pics/macro2.jpg",
    };
    private int currentIndex = 0;

    public LoginUI() {

        setIconImage(getEmptyIcon());
        setSize(1100, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(1, 2));

        //LEFT SLIDESHOW
        JPanel left = new JPanel(new BorderLayout());
        slideshowLabel = new JLabel();
        slideshowLabel.setHorizontalAlignment(JLabel.CENTER);
        left.add(slideshowLabel, BorderLayout.CENTER);
        startSlideshow();

        //RIGHT PANEL
        JPanel right = new JPanel(null);

        JLabel lblLogin = new JLabel("Login");
        lblLogin.setFont(new Font("Poppins", Font.BOLD, 35));
        lblLogin.setBounds(150, 105, 200, 40);
        right.add(lblLogin);

        JLabel lblWelcome = new JLabel("Welcome Back!");
        lblWelcome.setFont(new Font("Space Grotesk", Font.PLAIN, 20));
        lblWelcome.setBounds(150, 150, 200, 20);
        lblWelcome.setForeground(Color.decode("#6E6C6C"));
        right.add(lblWelcome);

        JLabel lblUser = new JLabel("Username");
        lblUser.setBounds(150, 215, 100, 25);
        lblUser.setFont(new Font("Poppins",Font.PLAIN,17));
        lblUser.setForeground(Color.BLACK);
        right.add(lblUser);

        txtUser = new JTextField();
        txtUser.setBounds(150, 240, 260, 30);
        txtUser.setFont(new Font("Space Grotesk", Font.PLAIN, 15));
        txtUser.setForeground(Color.BLACK);
        right.add(txtUser);

        JLabel lblPass = new JLabel("Password");
        lblPass.setBounds(150, 285, 100, 25);
        lblPass.setFont(new Font("Poppins",Font.PLAIN,17));
        lblPass.setForeground(Color.BLACK);
        right.add(lblPass);

        txtPass = new JPasswordField();
        txtPass.setBounds(150, 310, 260, 30);
        txtPass.setFont(new Font("Space Grotesk", Font.PLAIN, 15));
        txtPass.setForeground(Color.BLACK);
        txtPass.setEchoChar('•');
        right.add(txtPass);

        JCheckBox chkShowPass = new JCheckBox("Show Password");
        chkShowPass.setBounds(150, 345, 150, 20);
        chkShowPass.setFont(new Font("Space Grotesk", Font.PLAIN, 12));
        chkShowPass.setForeground(Color.decode("#6E6C6C"));
        chkShowPass.setOpaque(false);
        right.add(chkShowPass);

        chkShowPass.addActionListener(e -> {
            if (chkShowPass.isSelected()) {
                txtPass.setEchoChar((char) 0);
            } else {
                txtPass.setEchoChar('•');
            }
        });

        JButton btnLogin = new JButton("LOGIN");
        btnLogin.setBounds(150, 375, 260, 40);
        btnLogin.setFont(new Font("Space Grotesk", Font.BOLD, 15));
        btnLogin.setBackground(Color.decode("#1F1F1F"));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.addActionListener(e -> login());
        right.add(btnLogin);

        JLabel lblText = new JLabel("Don't have an account?");
        lblText.setBounds(150, 425, 200, 20);
        lblText.setFont(new Font("Poppins",Font.PLAIN,15));
        lblText.setForeground(Color.BLACK);
        right.add(lblText);

        JButton btnRequest = new JButton("REQUEST");
        btnRequest.setBounds(150, 455, 260, 40);
        btnRequest.setFont(new Font("Space Grotesk", Font.BOLD, 15));
        btnRequest.setBackground(Color.decode("#1F1F1F"));
        btnRequest.setForeground(Color.WHITE);
        right.add(btnRequest);
        add(left);
        add(right);

        btnRequest.addActionListener(e -> new RequestAccessUI());

        setVisible(true);
    }

    private void startSlideshow() {
        updateImage(); // show first image

        Timer timer = new Timer(2000, (ActionEvent e) -> {
            currentIndex = (currentIndex + 1) % imagePaths.length;
            updateImage();
        });
        timer.start();
    }

    private void updateImage() {
        ImageIcon icon = new ImageIcon(getClass().getResource(imagePaths[currentIndex]));
        Image img = icon.getImage().getScaledInstance(550, 650, Image.SCALE_SMOOTH);
        slideshowLabel.setIcon(new ImageIcon(img));
    }

    private void login() {
        String user = txtUser.getText();
        String pass = new String(txtPass.getPassword());

        if (LoginService.validate(user, pass)) {
            JOptionPane.showMessageDialog(this, "Login Success");
            new DashboardUI();
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Invalid Username or Password");
        }
    }

    private Image getEmptyIcon() {
        return new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
    }
}
