package models;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Employee model class representing an employee record in the HR system.
 * Used by both in-memory and H2 database storage.
 */
public class Employee {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String department;
    private String position;
    private double salary;
    private LocalDate hireDate;
    private boolean active;

    // Default constructor (required for H2/JPA-like mapping)
    public Employee() {}

    // Constructor with all fields
    public Employee(Long id, String firstName, String lastName, String email, 
                   String phone, String department, String position, 
                   double salary, LocalDate hireDate, boolean active) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.department = department;
        this.position = position;
        this.salary = salary;
        this.hireDate = hireDate;
        this.active = active;
    }

    // Constructor without ID (for new employees - ID auto-generated)
    public Employee(String firstName, String lastName, String email, String phone, 
                   String department, String position, double salary, 
                   LocalDate hireDate, boolean active) {
        this(null, firstName, lastName, email, phone, department, position, 
             salary, hireDate, active);
    }

    // Required getters for H2 database and controllers
    public Long getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getDepartment() { return department; }
    public String getPosition() { return position; }
    public double getSalary() { return salary; }
    public LocalDate getHireDate() { return hireDate; }
    public boolean isActive() { return active; }

    // Required setters for database updates
    public void setId(Long id) { this.id = id; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setDepartment(String department) { this.department = department; }
    public void setPosition(String position) { this.position = position; }
    public void setSalary(double salary) { this.salary = salary; }
    public void setHireDate(LocalDate hireDate) { this.hireDate = hireDate; }
    public void setActive(boolean active) { this.active = active; }

    // Convenience methods
    public String getFullName() {
        return firstName + " " + lastName;
    }

    @Override
    public String toString() {
        return String.format("Employee{id=%d, name='%s %s', email='%s', dept='%s', salary=%.2f, active=%s}",
                id, firstName, lastName, email, department, salary, active);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Employee employee = (Employee) o;
        return Objects.equals(id, employee.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}