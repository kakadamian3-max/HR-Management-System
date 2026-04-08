/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.hrproject.ui;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;
import javax.swing.JOptionPane;

public class AddEmployee extends javax.swing.JFrame {

    // Database connection info
    private final String DB_URL = "jdbc:mysql://localhost:3306/hr_system";
    private final String DB_USER = "root";             
    private final String DB_PASSWORD = "Miano200//";  

    // GUI components
    private javax.swing.JButton btnSave;
    private javax.swing.JTextField txtEmpID;
    private javax.swing.JTextField txtFirstName;
    private javax.swing.JTextField txtLastName;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtPhone;
    private javax.swing.JTextField txtHireDate;
    private javax.swing.JTextField txtJobTitle;
    private javax.swing.JTextField txtSalary;

    // Constructor
    public AddEmployee() {
        initComponents();
    }

    // Save employee method
    private void saveEmployee() {
        String sql = "INSERT INTO employees (first_name, last_name, email, phone, hire_date, job_title, salary) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            // Set values from text fields
            pst.setString(1, txtFirstName.getText().trim());
            pst.setString(2, txtLastName.getText().trim());
            pst.setString(3, txtEmail.getText().trim());
            pst.setString(4, txtPhone.getText().trim());

            try {
                java.sql.Date hireDate = java.sql.Date.valueOf(txtHireDate.getText().trim());
                pst.setDate(5, hireDate);
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(this, "Hire date must be in yyyy-mm-dd format");
                return;
            }

            pst.setString(6, txtJobTitle.getText().trim());

            try {
                double salary = Double.parseDouble(txtSalary.getText().trim());
                pst.setDouble(7, salary);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Salary must be a valid number");
                return;
            }

            // Execute insert
            int affectedRows = pst.executeUpdate();

            if (affectedRows > 0) {
                // Retrieve auto-generated emp_id
                try (ResultSet rs = pst.getGeneratedKeys()) {
                    if (rs.next()) {
                        int generatedID = rs.getInt(1);
                        txtEmpID.setText(String.valueOf(generatedID));
                        JOptionPane.showMessageDialog(this, "Employee added successfully! ID: " + generatedID);
                    }
                }
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving employee: " + ex.getMessage());
        }
    }

    private void initComponents() {
        txtEmpID = new javax.swing.JTextField();
        txtEmpID.setEditable(false); // user cannot type, it's auto-generated
        txtFirstName = new javax.swing.JTextField();
        txtLastName = new javax.swing.JTextField();
        txtEmail = new javax.swing.JTextField();
        txtPhone = new javax.swing.JTextField();
        txtHireDate = new javax.swing.JTextField();
        txtJobTitle = new javax.swing.JTextField();
        txtSalary = new javax.swing.JTextField();
        btnSave = new javax.swing.JButton("Save Employee");

        btnSave.addActionListener(evt -> saveEmployee());

        javax.swing.JPanel panel = new javax.swing.JPanel();
        panel.setLayout(new java.awt.GridLayout(9, 2, 5, 5));

        panel.add(new javax.swing.JLabel("Employee ID:"));
        panel.add(txtEmpID);
        panel.add(new javax.swing.JLabel("First Name:"));
        panel.add(txtFirstName);
        panel.add(new javax.swing.JLabel("Last Name:"));
        panel.add(txtLastName);
        panel.add(new javax.swing.JLabel("Email:"));
        panel.add(txtEmail);
        panel.add(new javax.swing.JLabel("Phone:"));
        panel.add(txtPhone);
        panel.add(new javax.swing.JLabel("Hire Date (yyyy-mm-dd):"));
        panel.add(txtHireDate);
        panel.add(new javax.swing.JLabel("Job Title:"));
        panel.add(txtJobTitle);
        panel.add(new javax.swing.JLabel("Salary:"));
        panel.add(txtSalary);
        panel.add(btnSave);

        this.add(panel);
        this.pack();
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new AddEmployee().setVisible(true));
    }
}