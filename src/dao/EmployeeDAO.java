package dao;

import models.Employee;
import java.sql.*;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

/**
 * H2 Database DAO for Employee operations.
 * Creates ~/hrdb.mv.db file automatically.
 */
public class EmployeeDAO {
    private static final String DB_URL = "jdbc:h2:~/hrdb;DB_CLOSE_DELAY=-1";
    private static final String DB_USER = "sa";
    private static final String DB_PASS = "";

    public EmployeeDAO() {
        initDatabase();
    }

    private void initDatabase() {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            String createTable = """
                CREATE TABLE IF NOT EXISTS employees (
                    id IDENTITY PRIMARY KEY,
                    first_name VARCHAR(50) NOT NULL,
                    last_name VARCHAR(50) NOT NULL,
                    email VARCHAR(100) UNIQUE NOT NULL,
                    phone VARCHAR(20),
                    department VARCHAR(50),
                    position VARCHAR(50),
                    salary DECIMAL(10,2),
                    hire_date DATE,
                    active BOOLEAN DEFAULT true
                )""";
            
            try (Statement stmt = conn.createStatement()) {
                stmt.execute(createTable);
                
                // Insert sample data if table is empty
                String checkCount = "SELECT COUNT(*) FROM employees";
                ResultSet rs = stmt.executeQuery(checkCount);
                rs.next();
                if (rs.getInt(1) == 0) {
                    insertSampleData(conn);
                }
            }
        } catch (SQLException e) {
            System.err.println("Database init error: " + e.getMessage());
        }
    }

    private void insertSampleData(Connection conn) throws SQLException {
        String sampleData = """
            INSERT INTO employees (first_name, last_name, email, phone, department, 
                                  position, salary, hire_date, active) VALUES
            ('John', 'Doe', 'john.doe@company.com', '555-0101', 'IT', 'Developer', 75000.00, '2023-01-15', true),
            ('Jane', 'Smith', 'jane.smith@company.com', '555-0102', 'HR', 'Manager', 85000.00, '2022-06-01', true),
            ('Bob', 'Johnson', 'bob.johnson@company.com', '555-0103', 'Sales', 'Rep', 65000.00, '2023-03-20', true)
        """;
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sampleData);
            System.out.println("Sample employee data inserted.");
        }
    }

    public void addEmployee(Employee employee) {
        String sql = "INSERT INTO employees (first_name, last_name, email, phone, department, position, salary, hire_date, active) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, employee.getFirstName());
            pstmt.setString(2, employee.getLastName());
            pstmt.setString(3, employee.getEmail());
            pstmt.setString(4, employee.getPhone());
            pstmt.setString(5, employee.getDepartment());
            pstmt.setString(6, employee.getPosition());
            pstmt.setDouble(7, employee.getSalary());
            pstmt.setDate(8, new Date(employee.getHireDate().getYear() - 1900, 
                         employee.getHireDate().getMonthValue() - 1, 
                         employee.getHireDate().getDayOfMonth()));
            pstmt.setBoolean(9, employee.isActive());
            
            pstmt.executeUpdate();
            
            // Get generated ID
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                employee.setId(rs.getLong(1));
            }
        } catch (SQLException e) {
            System.err.println("Add employee error: " + e.getMessage());
        }
    }

    public List<Employee> getAllEmployees() {
        List<Employee> employees = new ArrayList<>();
        String sql = "SELECT * FROM employees ORDER BY last_name, first_name";
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Employee emp = new Employee();
                emp.setId(rs.getLong("id"));
                emp.setFirstName(rs.getString("first_name"));
                emp.setLastName(rs.getString("last_name"));
                emp.setEmail(rs.getString("email"));
                emp.setPhone(rs.getString("phone"));
                emp.setDepartment(rs.getString("department"));
                emp.setPosition(rs.getString("position"));
                emp.setSalary(rs.getDouble("salary"));
                emp.setHireDate(rs.getDate("hire_date").toLocalDate());
                emp.setActive(rs.getBoolean("active"));
                employees.add(emp);
            }
        } catch (SQLException e) {
            System.err.println("Get employees error: " + e.getMessage());
        }
        return employees;
    }

    public Employee getEmployeeById(Long id) {
        String sql = "SELECT * FROM employees WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Employee emp = new Employee();
                    emp.setId(rs.getLong("id"));
                    emp.setFirstName(rs.getString("first_name"));
                    emp.setLastName(rs.getString("last_name"));
                    emp.setEmail(rs.getString("email"));
                    emp.setPhone(rs.getString("phone"));
                    emp.setDepartment(rs.getString("department"));
                    emp.setPosition(rs.getString("position"));
                    emp.setSalary(rs.getDouble("salary"));
                    emp.setHireDate(rs.getDate("hire_date").toLocalDate());
                    emp.setActive(rs.getBoolean("active"));
                    return emp;
                }
            }
        } catch (SQLException e) {
            System.err.println("Get employee error: " + e.getMessage());
        }
        return null;
    }

    public void updateEmployee(Employee employee) {
        String sql = "UPDATE employees SET first_name=?, last_name=?, email=?, phone=?, department=?, position=?, salary=?, hire_date=?, active=? WHERE id=?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, employee.getFirstName());
            pstmt.setString(2, employee.getLastName());
            pstmt.setString(3, employee.getEmail());
            pstmt.setString(4, employee.getPhone());
            pstmt.setString(5, employee.getDepartment());
            pstmt.setString(6, employee.getPosition());
            pstmt.setDouble(7, employee.getSalary());
            pstmt.setDate(8, Date.valueOf(employee.getHireDate()));
            pstmt.setBoolean(9, employee.isActive());
            pstmt.setLong(10, employee.getId());
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Update employee error: " + e.getMessage());
        }
    }

    public void deleteEmployee(Long id) {
        String sql = "DELETE FROM employees WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Delete employee error: " + e.getMessage());
        }
    }
}