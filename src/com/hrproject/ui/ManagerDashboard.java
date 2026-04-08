package com.hrproject.ui;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import net.proteanit.sql.DbUtils;
import javax.swing.JTable;
import java.io.File;
import java.io.FileWriter;
import javax.swing.JFileChooser;


import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.general.DefaultPieDataset;
import org.jfree.chart.plot.PiePlot;
import java.awt.Color;




public class ManagerDashboard extends javax.swing.JFrame {
    // ================== LEAVE REPORT METHOD ==================
public void loadLeaveReport(String statusFilter) {
    try {
        Connection conn = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/hr_system", 
            "root", 
            "Miano200//"
        );

        String query;

        if (statusFilter.equals("All")) {
            query = "SELECT * FROM leave_requests";
        } else {
            query = "SELECT * FROM leave_requests WHERE status = ?";
        }

        PreparedStatement pst = conn.prepareStatement(query);

        if (!statusFilter.equals("All")) {
            pst.setString(1, statusFilter);
        }

        ResultSet rs = pst.executeQuery();

        // DISPLAY DATA IN TABLE
        tblLeave.setModel(DbUtils.resultSetToTableModel(rs));

    } catch (Exception e) {
        e.printStackTrace();
    }
}
    private void searchEmployee() {
    String keyword = txtSearch.getText();

    String[] columns = {"ID", "First Name", "Last Name", "Status"};
    DefaultTableModel model = new DefaultTableModel(columns, 0);

    try {
        Connection con = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/hr_system", "root", "Miano200//"
        );

        String sql = "SELECT * FROM employee WHERE first_name LIKE ? OR last_name LIKE ?";
        PreparedStatement pst = con.prepareStatement(sql);

        pst.setString(1, "%" + keyword + "%");
        pst.setString(2, "%" + keyword + "%");

        ResultSet rs = pst.executeQuery();

        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getInt("emp_id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("status")
            });
        }

        tblEmployees.setModel(model);
        con.close();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, e.getMessage());
    }
}
    
    private void loadStats() {
    try {
        Connection conn = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/hr_system", "root", "Miano200//");

        // Total Employees
        String empSql = "SELECT COUNT(*) FROM employee";
        PreparedStatement pst1 = conn.prepareStatement(empSql);
        ResultSet rs1 = pst1.executeQuery();
        if (rs1.next()) {
            lblTotalEmployees.setText("Employees: " + rs1.getInt(1));
        }

        // Total Leave Requests
        String leaveSql = "SELECT COUNT(*) FROM leave_requests";
        PreparedStatement pst2 = conn.prepareStatement(leaveSql);
        ResultSet rs2 = pst2.executeQuery();
        if (rs2.next()) {
            lblTotalLeaves.setText("Leaves: " + rs2.getInt(1));
        }

        // Pending Leaves
        String pendingSql = "SELECT COUNT(*) FROM leave_requests WHERE status='Pending'";
        PreparedStatement pst3 = conn.prepareStatement(pendingSql);
        ResultSet rs3 = pst3.executeQuery();
        if (rs3.next()) {
            lblPendingLeaves.setText("Pending: " + rs3.getInt(1));
        }

        conn.close();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, e.getMessage());
    }
}
    
    
   
    private void filterLeave(String status) {
    try {
        Connection conn = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/hr_system", "root", "Miano200//");

        String sql = "SELECT lr.id, e.first_name, e.last_name, lr.reason, lr.status " +
                     "FROM leave_requests lr " +
                     "LEFT JOIN employee e ON lr.emp_id = e.emp_id " +
                     "WHERE lr.status = ?";

        PreparedStatement pst = conn.prepareStatement(sql);
        pst.setString(1, status);

        ResultSet rs = pst.executeQuery();

        DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Employee Name", "Reason", "Status"}, 0);

        while (rs.next()) {
            // 🔥 FIX null names
String fname = rs.getString("first_name");
String lname = rs.getString("last_name");

String fullName;

// if employee missing
if (fname == null || lname == null) {
    fullName = "Unknown Employee";   // 🔥 fallback
} else {
    fullName = fname + " " + lname;
}
// 🔥 FIX null names




model.addRow(new Object[]{
    rs.getInt("id"),
    fullName,
    rs.getString("reason"),
    rs.getString("status")
});


        }

        tblLeave.setModel(model);

        conn.close();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, e.getMessage());
    }
}
    private void loadLeaveRequests() {
        
    try {
        Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/hr_system", "root", "Miano200//");
        System.out.println("Loading leave requests...");

       String sql = "SELECT lr.id, e.first_name, e.last_name, lr.reason, lr.status " +
             "FROM leave_requests lr " +
             "LEFT JOIN employee e ON lr.emp_id = e.emp_id";
        

PreparedStatement pst = conn.prepareStatement(sql);
ResultSet rs = pst.executeQuery();

DefaultTableModel model = new DefaultTableModel(
    new String[]{"ID", "Employee Name", "Reason", "Status"}, 0);
while (rs.next()) {
    System.out.println("Found leave request ID: " + rs.getInt("id"));
    // 🔥 FIX null names
String fname = rs.getString("first_name");
String lname = rs.getString("last_name");

String fullName;

// if employee missing
if (fname == null || lname == null) {
    fullName = "Unknown Employee";   // 🔥 fallback
} else {
    fullName = fname + " " + lname;
}

model.addRow(new Object[]{
    rs.getInt("id"),
    fullName,   // 🔥 use fixed name
    rs.getString("reason"),
    rs.getString("status")
});
}


        tblLeave.setModel(model);

        conn.close();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, e.getMessage());
    }
}

   
  public ManagerDashboard() {
    initComponents();
    loadLeaveReport("All");
loadStats();        
loadLeaveRequests();

loadTable();




    
}

  

public void loadTable() {
    String[] columns = {"ID", "First Name", "Last Name", "Status"};
    DefaultTableModel model = new DefaultTableModel(columns, 0);

    try {
        java.sql.Connection con = java.sql.DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/hr_system", "root", "Miano200//"
        );

        String sql = "SELECT * FROM employee";
        java.sql.Statement stmt = con.createStatement();
        java.sql.ResultSet rs = stmt.executeQuery(sql);

        while (rs.next()) {
            Object[] row = {
                rs.getInt("emp_id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("status")
            };
            model.addRow(row);
        }

        tblEmployees.setModel(model);

        con.close();

    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
    }
} 

    

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(new Runnable() {
        public void run() {
            new ManagerDashboard().setVisible(true);
        }
    });
       
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        btnPending = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblLeave = new javax.swing.JTable();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblEmployees = new javax.swing.JTable();
        btnEdit = new javax.swing.JButton();
        lblTotalEmployees = new javax.swing.JLabel();
        btnApprove = new javax.swing.JButton();
        btnRefresh = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        txtSearch = new javax.swing.JTextField();
        btnReject = new javax.swing.JButton();
        lblPendingLeaves = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        lblTotalLeaves = new javax.swing.JLabel();
        btnLogout = new javax.swing.JButton();
        btnSearch = new javax.swing.JButton();
        btnAddEmployee = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        statusComboBox = new javax.swing.JComboBox<>();
        btnGenerateReport = new javax.swing.JButton();
        btnPrintReport = new javax.swing.JButton();
        btnExport = new javax.swing.JButton();
        btnViewCharts = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        btnPending.setText("Pending");
        btnPending.addActionListener(this::btnPendingActionPerformed);

        tblLeave.setBorder(new javax.swing.border.MatteBorder(null));
        tblLeave.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane2.setViewportView(tblLeave);

        tblEmployees.setBorder(new javax.swing.border.MatteBorder(null));
        tblEmployees.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "ID", "First Name", "Last Name", "Status"
            }
        ));
        jScrollPane1.setViewportView(tblEmployees);

        btnEdit.setText("Edit");
        btnEdit.addActionListener(this::btnEditActionPerformed);

        lblTotalEmployees.setText("Total Employees");

        btnApprove.setText("Approve");
        btnApprove.addActionListener(this::btnApproveActionPerformed);

        btnRefresh.setText("Refresh");
        btnRefresh.addActionListener(this::btnRefreshActionPerformed);

        jLabel1.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        jLabel1.setText("Manager Dashboard");

        txtSearch.addActionListener(this::txtSearchActionPerformed);

        btnReject.setText("Reject");
        btnReject.addActionListener(this::btnRejectActionPerformed);

        lblPendingLeaves.setText("Pending Leaves ");

        jLabel3.setText("Leave Requests");

        jLabel2.setText("Employee List");

        lblTotalLeaves.setText("Total Leave Requests");

        btnLogout.setText("Log Out ");
        btnLogout.addActionListener(this::btnLogoutActionPerformed);

        btnSearch.setText("Search");
        btnSearch.addActionListener(this::btnSearchActionPerformed);

        btnAddEmployee.setText("Add Employee");
        btnAddEmployee.addActionListener(this::btnAddEmployeeActionPerformed);

        btnDelete.setText("Delete");
        btnDelete.addActionListener(this::btnDeleteActionPerformed);

        statusComboBox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Approved", "Pending", "Rejected" }));

        btnGenerateReport.setText("Generate Report");
        btnGenerateReport.addActionListener(this::btnGenerateReportActionPerformed);

        btnPrintReport.setText("Print Report");
        btnPrintReport.addActionListener(this::btnPrintReportActionPerformed);

        btnExport.setText("Export to Excel");
        btnExport.addActionListener(this::btnExportActionPerformed);

        btnViewCharts.setText("View Charts");
        btnViewCharts.addActionListener(this::btnViewChartsActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnViewCharts)
                        .addGap(148, 148, 148))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(202, 202, 202)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(lblTotalEmployees)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(28, 28, 28)
                                .addComponent(btnSearch)))
                        .addGap(145, 145, 145)))
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(statusComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnGenerateReport))
                .addGap(65, 65, 65)
                .addComponent(btnPrintReport)
                .addGap(68, 68, 68)
                .addComponent(btnExport)
                .addGap(150, 150, 150))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(272, 272, 272)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel3)
                .addGap(248, 248, 248))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 342, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(btnAddEmployee, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(btnDelete, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(btnLogout))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnRefresh)
                            .addComponent(btnEdit, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 330, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(btnApprove)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnPending)
                        .addGap(45, 45, 45)
                        .addComponent(btnReject)))
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(518, 518, 518)
                        .addComponent(lblTotalLeaves)
                        .addGap(169, 169, 169)
                        .addComponent(lblPendingLeaves))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(477, 477, 477)
                        .addComponent(jLabel1)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jLabel1)
                .addGap(50, 50, 50)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTotalEmployees, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblTotalLeaves)
                    .addComponent(lblPendingLeaves))
                .addGap(33, 33, 33)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(jLabel3))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 87, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSearch)
                    .addComponent(txtSearch, javax.swing.GroupLayout.DEFAULT_SIZE, 27, Short.MAX_VALUE))
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnEdit, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnAddEmployee, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnDelete, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(29, 29, 29))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(248, 248, 248)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnPending, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnApprove, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnReject))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnRefresh, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnLogout, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addComponent(statusComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGenerateReport)
                    .addComponent(btnPrintReport)
                    .addComponent(btnExport)
                    .addComponent(btnViewCharts))
                .addGap(301, 301, 301))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(110, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        System.out.println("Refresh clicked!");
    loadTable();
    loadLeaveRequests(); // 🔥 add this
    loadStats();
   
    JOptionPane.showMessageDialog(this, "Table refreshed!");
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
    int confirm = JOptionPane.showConfirmDialog(
        this,
        "Do you want to log out?",
        "Confirm Logout",
        JOptionPane.YES_NO_OPTION
    );

    if (confirm == JOptionPane.YES_OPTION) {
        new LoginFrame().setVisible(true); // go to login
        this.dispose(); // close dashboard
    }    // TODO add your handling code here:
    }//GEN-LAST:event_btnLogoutActionPerformed

    private void btnAddEmployeeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddEmployeeActionPerformed
new AddEmployeeForm(this).setVisible(true);        // TODO add your handling code here:
    }//GEN-LAST:event_btnAddEmployeeActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
    
    int selectedRow = tblEmployees.getSelectedRow();

    // ❌ No row selected
    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(this, "Please select a row to delete!");
        return;
    }

    // Get ID from table (column 0)
    int empId = Integer.parseInt(tblEmployees.getValueAt(selectedRow, 0).toString());

    // Confirm delete
    int confirm = JOptionPane.showConfirmDialog(
        this,
        "Are you sure you want to delete this employee?",
        "Confirm Delete",
        JOptionPane.YES_NO_OPTION
    );

    if (confirm == JOptionPane.YES_OPTION) {
        try {
            java.sql.Connection con = java.sql.DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/hr_system", "root", "Miano200//"
            );

            String sql = "DELETE FROM employee WHERE emp_id = ?";
            java.sql.PreparedStatement pst = con.prepareStatement(sql);

            pst.setInt(1, empId);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Employee deleted successfully!");

            loadTable(); // 🔥 refresh table

            con.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
    // TODO add your handling code here:
    }//GEN-LAST:event_btnDeleteActionPerformed

    private void btnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditActionPerformed
 {
    int selectedRow = tblEmployees.getSelectedRow();

    // ❌ No selection
    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(this, "Please select a row to edit!");
        return;
    }

    // Get data from table
    int empId = Integer.parseInt(tblEmployees.getValueAt(selectedRow, 0).toString());
    String firstName = tblEmployees.getValueAt(selectedRow, 1).toString();
    String lastName = tblEmployees.getValueAt(selectedRow, 2).toString();
    String status = tblEmployees.getValueAt(selectedRow, 3).toString();

    // Open form with data
    new AddEmployeeForm(this, empId, firstName, lastName, status).setVisible(true);
}        // TODO add your handling code here:
    }//GEN-LAST:event_btnEditActionPerformed

    private void btnApproveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnApproveActionPerformed
    int row = tblLeave.getSelectedRow();

    if (row == -1) {
        JOptionPane.showMessageDialog(this, "Select a request first!");
        return;
    }

    int id = (int) tblLeave.getValueAt(row, 0);

    try {
        Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/hr_system", "root", "Miano200//");

        String sql = "UPDATE leave_requests SET status='Approved' WHERE id=?";
        PreparedStatement pst = conn.prepareStatement(sql);
        pst.setInt(1, id);
        pst.executeUpdate();

        JOptionPane.showMessageDialog(this, "Approved successfully!");

        loadLeaveRequests(); // refresh table
        conn.close();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, e.getMessage());
    }
        // TODO add your handling code here:
    }//GEN-LAST:event_btnApproveActionPerformed

    private void btnRejectActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRejectActionPerformed
    int row = tblLeave.getSelectedRow();

    if (row == -1) {
        JOptionPane.showMessageDialog(this, "Select a request first!");
        return;
    }

    int id = (int) tblLeave.getValueAt(row, 0);

    try {
        Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/hr_system", "root", "Miano200//");

        String sql = "UPDATE leave_requests SET status='Rejected' WHERE id=?";
        PreparedStatement pst = conn.prepareStatement(sql);
        pst.setInt(1, id);
        pst.executeUpdate();

        JOptionPane.showMessageDialog(this, "Rejected!");

        loadLeaveRequests(); // refresh table
        conn.close();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, e.getMessage());
    }
        // TODO add your handling code here:
    }//GEN-LAST:event_btnRejectActionPerformed

    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
searchEmployee();
txtSearch.addKeyListener(new java.awt.event.KeyAdapter() {
    public void keyReleased(java.awt.event.KeyEvent evt) {
        searchEmployee();   // ✅ CALL CLEAN METHOD
    }
});
    }//GEN-LAST:event_btnSearchActionPerformed

    private void txtSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSearchActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSearchActionPerformed

    private void btnPendingActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPendingActionPerformed
 filterLeave("Pending");        // TODO add your handling code here:
    }//GEN-LAST:event_btnPendingActionPerformed

    private void btnGenerateReportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGenerateReportActionPerformed
String selectedStatus = statusComboBox.getSelectedItem().toString();
loadLeaveReport(selectedStatus);        // TODO add your handling code here:
    }//GEN-LAST:event_btnGenerateReportActionPerformed

    private void btnPrintReportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPrintReportActionPerformed
try {
        boolean printed = tblLeave.print(JTable.PrintMode.FIT_WIDTH,
    new java.text.MessageFormat("Leave Report"),
    new java.text.MessageFormat("Page {0}"));

        if (printed) {
            JOptionPane.showMessageDialog(this, "Report printed successfully!");
        } else {
            JOptionPane.showMessageDialog(this, "Printing cancelled.");
        }

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, e.getMessage());
    }
        // TODO add your handling code here:
    }//GEN-LAST:event_btnPrintReportActionPerformed

    private void btnExportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportActionPerformed
    try {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Report");

        int userSelection = fileChooser.showSaveDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();

            FileWriter fw = new FileWriter(fileToSave + ".csv");

            // Write column names
            for (int i = 0; i < tblLeave.getColumnCount(); i++) {
                fw.write(tblLeave.getColumnName(i) + ",");
            }
            fw.write("\n");

            // Write rows
            for (int i = 0; i < tblLeave.getRowCount(); i++) {
                for (int j = 0; j < tblLeave.getColumnCount(); j++) {
                    fw.write(tblLeave.getValueAt(i, j).toString() + ",");
                }
                fw.write("\n");
            }

            fw.close();

            JOptionPane.showMessageDialog(this, "Exported successfully!");

        }

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, e.getMessage());
    }
        // TODO add your handling code here:
    }//GEN-LAST:event_btnExportActionPerformed

    private void btnViewChartsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnViewChartsActionPerformed
 new ChartFrame().setVisible(true);        // TODO add your handling code here:
    }//GEN-LAST:event_btnViewChartsActionPerformed

   

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAddEmployee;
    private javax.swing.JButton btnApprove;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnEdit;
    private javax.swing.JButton btnExport;
    private javax.swing.JButton btnGenerateReport;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnPending;
    private javax.swing.JButton btnPrintReport;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnReject;
    private javax.swing.JButton btnSearch;
    private javax.swing.JButton btnViewCharts;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblPendingLeaves;
    private javax.swing.JLabel lblTotalEmployees;
    private javax.swing.JLabel lblTotalLeaves;
    private javax.swing.JComboBox<String> statusComboBox;
    private javax.swing.JTable tblEmployees;
    private javax.swing.JTable tblLeave;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables

}