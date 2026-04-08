/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.hrproject.ui;

/**
 *
 * @author USER
 */
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import com.hrproject.ui.AddEmployee;

public class DashboardFrame extends JFrame {
    
    private JPanel mainPanel;
    private JButton addEmployeeBtn, viewEmployeesBtn, logoutBtn;

    public DashboardFrame() {
        setTitle("HR Management Dashboard");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // center the window

        initComponents();
    }

    private void initComponents() {
        
        mainPanel = new JPanel();
        mainPanel.setLayout(new FlowLayout());

        addEmployeeBtn = new JButton("Add Employee");
        viewEmployeesBtn = new JButton("View Employees");
        logoutBtn = new JButton("Logout");

        mainPanel.add(addEmployeeBtn);
        mainPanel.add(viewEmployeesBtn);
        mainPanel.add(logoutBtn);

        add(mainPanel);

        // Button actions
        addEmployeeBtn.addActionListener(e -> openAddEmployee());
        viewEmployeesBtn.addActionListener(e -> openViewEmployees());
        logoutBtn.addActionListener(e -> logout());
    }

    private void openAddEmployee() {
        new AddEmployee().setVisible(true);
    }

    private void openViewEmployees() {
        // Placeholder: you can implement ViewEmployees frame later
        JOptionPane.showMessageDialog(this, "View Employees clicked");
    }

    private void logout() {
        dispose(); // close dashboard
        new LoginFrame().setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new DashboardFrame().setVisible(true);
        });
    }
}