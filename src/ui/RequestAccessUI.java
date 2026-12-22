package ui;

import db.DBConnection;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class RequestAccessUI extends JFrame {

    JTextField txtEmpId;
    JTextField txtMobile;

    public RequestAccessUI() {

        setTitle("Request New Access");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(null);

        JLabel lblTitle = new JLabel("Request New Access");
        lblTitle.setFont(new Font("Poppins", Font.BOLD, 22));
        lblTitle.setBounds(90, 20, 250, 30);
        add(lblTitle);

        JLabel lblEmpId = new JLabel("Employee ID");
        lblEmpId.setFont(new Font("Poppins", Font.PLAIN, 14));
        lblEmpId.setBounds(50, 80, 120, 20);
        add(lblEmpId);

        txtEmpId = new JTextField();
        txtEmpId.setBounds(50, 105, 280, 30);
        add(txtEmpId);

        JLabel lblMobile = new JLabel("Mobile No");
        lblMobile.setFont(new Font("Poppins", Font.PLAIN, 14));
        lblMobile.setBounds(50, 145, 120, 20);
        add(lblMobile);

        txtMobile = new JTextField();
        txtMobile.setBounds(50, 170, 280, 30);
        add(txtMobile);

        JButton btnSend = new JButton("SEND");
        btnSend.setBounds(50, 215, 280, 35);
        btnSend.setBackground(Color.decode("#1F1F1F"));
        btnSend.setForeground(Color.WHITE);
        btnSend.setFont(new Font("Space Grotesk", Font.BOLD, 14));
        btnSend.addActionListener(e -> sendRequest());
        add(btnSend);

        setVisible(true);
    }

    private void sendRequest() {
        String empId = txtEmpId.getText();
        String mobile = txtMobile.getText();

        if (empId.isEmpty() || mobile.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {

            String sql = "INSERT INTO access_requests(employee_id, mobile_no) VALUES (?,?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, empId);
            ps.setString(2, mobile);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Request Sent Successfully");
            dispose(); // close popup

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error sending request");
        }
    }
}
