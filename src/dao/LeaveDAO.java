package dao;

import models.LeaveRecord;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * H2 DAO for leave records management.
 */
public class LeaveDAO {
    private static final String DB_URL = "jdbc:h2:~/hrdb;DB_CLOSE_DELAY=-1";
    private static final String DB_USER = "sa";
    private static final String DB_PASS = "";

    public LeaveDAO() {
        initLeavesTable();
    }

    private void initLeavesTable() {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            String createTable = "CREATE TABLE IF NOT EXISTS leaves (" +
                "id IDENTITY PRIMARY KEY," +
                "employee_id BIGINT," +
                "employee_name VARCHAR(100)," +
                "start_date DATE," +
                "end_date DATE," +
                "leave_type VARCHAR(50)," +
                "status VARCHAR(20) DEFAULT 'Pending'," +
                "comments VARCHAR(255)" +
                ")";
            try (Statement stmt = conn.createStatement()) {
                stmt.execute(createTable);
            }
        } catch (SQLException e) {
            System.err.println("Leaves table error: " + e.getMessage());
        }
    }

    public void addLeave(LeaveRecord leave) {
        String sql = "INSERT INTO leaves (employee_id, employee_name, start_date, end_date, leave_type, status, comments) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setLong(1, leave.getEmployeeId());
            pstmt.setString(2, leave.getEmployeeName());
            pstmt.setDate(3, leave.getStartDate());     // ✅ FIXED
            pstmt.setDate(4, leave.getEndDate());       // ✅ FIXED
            pstmt.setString(5, leave.getLeaveType());
            pstmt.setString(6, leave.getStatus());
            pstmt.setString(7, leave.getComments());
            
            pstmt.executeUpdate();
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                leave.setId(rs.getLong(1));
            }
        } catch (SQLException e) {
            System.err.println("Add leave error: " + e.getMessage());
        }
    }

    public List<LeaveRecord> getAllLeaves() {
        List<LeaveRecord> leaves = new ArrayList<>();
        String sql = "SELECT * FROM leaves ORDER BY start_date DESC";
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                LeaveRecord leave = new LeaveRecord();
                leave.setId(rs.getLong("id"));
                leave.setEmployeeId(rs.getLong("employee_id"));
                leave.setEmployeeName(rs.getString("employee_name"));
                leave.setStartDate(rs.getDate("start_date"));
                leave.setEndDate(rs.getDate("end_date"));
                leave.setLeaveType(rs.getString("leave_type"));
                leave.setStatus(rs.getString("status"));
                leave.setComments(rs.getString("comments"));
                leaves.add(leave);
            }
        } catch (SQLException e) {
            System.err.println("Get leaves error: " + e.getMessage());
        }
        return leaves;
    }

    public void updateLeaveStatus(Long id, String status, String comments) {
        String sql = "UPDATE leaves SET status = ?, comments = ? WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setString(2, comments);
            pstmt.setLong(3, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Update leave error: " + e.getMessage());
        }
    }
}