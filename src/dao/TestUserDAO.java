package dao;
import models.User;  
public class TestUserDAO {
    public static void main(String[] args) {
        UserDAO userDao = new UserDAO();
        User admin = userDao.authenticate("admin", "admin123");
        System.out.println("Admin login: " + admin);
        
        User wrong = userDao.authenticate("admin", "wrongpass");
        System.out.println("Wrong pass: " + wrong);
    }
}