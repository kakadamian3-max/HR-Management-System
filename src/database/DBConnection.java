package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.DriverManager;
import javax.swing.JOptionPane;

public class DBConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/hr_system";
    private static final String USER = "root";
    private static final String PASSWORD = "Miano200//";

 public static Connection getConnection() {
    try {
        Class.forName("com.mysql.cj.jdbc.Driver");

        Connection con = DriverManager.getConnection(
            URL,
            USER,
            PASSWORD
        );

        System.out.println("✅ Connected to DB");
        return con;

    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(null, "DB ERROR: " + e.getMessage());
        return null;
    }
}
}