/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.hrproject.ui;

/**
 *
 * @author USER
 */
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import java.awt.GridLayout;

public class AddEmployeeFrame extends JFrame {

    private JLabel lblId, lblName, lblDept, lblPosition, lblSalary;
    private JTextField txtId, txtName, txtDept, txtPosition, txtSalary;
    private JButton btnSave, btnCancel;

    public AddEmployeeFrame() {
        setTitle("Add New Employee");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        lblId = new JLabel("Employee ID:");
        lblName = new JLabel("Name:");
        lblDept = new JLabel("Department:");
        lblPosition = new JLabel("Position:");
        lblSalary = new JLabel("Salary:");

        txtId = new JTextField(15);
        txtName = new JTextField(15);
        txtDept = new JTextField(15);
        txtPosition = new JTextField(15);
        txtSalary = new JTextField(15);

        btnSave = new JButton("Save");
        btnCancel = new JButton("Cancel");

        JPanel panel = new JPanel(new GridLayout(6,2,10,10));
        panel.add(lblId); panel.add(txtId);
        panel.add(lblName); panel.add(txtName);
        panel.add(lblDept); panel.add(txtDept);
        panel.add(lblPosition); panel.add(txtPosition);
        panel.add(lblSalary); panel.add(txtSalary);
        panel.add(btnSave); panel.add(btnCancel);

        add(panel);

        btnSave.addActionListener(e -> saveEmployee());
        btnCancel.addActionListener(e -> dispose());
    }

    private void saveEmployee() {
        
        String id = txtId.getText();
        String name = txtName.getText();
        String dept = txtDept.getText();
        String position = txtPosition.getText();
        String salary = txtSalary.getText();

        JOptionPane.showMessageDialog(this,
            "Employee Added:\nID: "+id+
            "\nName: "+name+
            "\nDept: "+dept+
            "\nPosition: "+position+
            "\nSalary: "+salary);

        // Clear fields
        txtId.setText(""); txtName.setText("");
        txtDept.setText(""); txtPosition.setText(""); txtSalary.setText("");
    }
}