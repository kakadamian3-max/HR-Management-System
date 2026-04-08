package models;

import java.sql.Date;  // ← REQUIRED

/**
 * Leave record model for tracking employee leave requests and approvals.
 */
public class LeaveRecord {
    private Long id;
    private Long employeeId;
    private String employeeName;
    private Date startDate;      // ← java.sql.Date
    private Date endDate;        // ← java.sql.Date
    private String leaveType;
    private String status;
    private String comments;

    public LeaveRecord() {}

    // Constructor
    public LeaveRecord(Long id, Long employeeId, String employeeName, 
                      Date startDate, Date endDate, 
                      String leaveType, String status, String comments) {
        this.id = id;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.startDate = startDate;
        this.endDate = endDate;
        this.leaveType = leaveType;
        this.status = status;
        this.comments = comments;
    }

    // Getters
    public Long getId() { return id; }
    public Long getEmployeeId() { return employeeId; }
    public String getEmployeeName() { return employeeName; }
    public Date getStartDate() { return startDate; }           // ← FIXED
    public Date getEndDate() { return endDate; }               // ← FIXED
    public String getLeaveType() { return leaveType; }
    public String getStatus() { return status; }
    public String getComments() { return comments; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setEmployeeId(Long employeeId) { this.employeeId = employeeId; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
    public void setStartDate(Date startDate) { this.startDate = startDate; }    // ← FIXED
    public void setEndDate(Date endDate) { this.endDate = endDate; }            // ← FIXED
    public void setLeaveType(String leaveType) { this.leaveType = leaveType; }
    public void setStatus(String status) { this.status = status; }
    public void setComments(String comments) { this.comments = comments; }

    public int getTotalDays() {
        if (startDate == null || endDate == null) return 0;
        return (int) ((endDate.getTime() - startDate.getTime()) / (1000 * 60 * 60 * 24)) + 1;
    }

    @Override
    public String toString() {
        return String.format("%s - %s (%d days) [%s]", employeeName, 
                leaveType, getTotalDays(), status);
    }
}