package com.yourdomain;

import com.yourdomain.dao.DatabaseInitializer;
import com.yourdomain.dao.UserDao;
import com.yourdomain.ui.Authentication;

import java.sql.SQLException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try {
            new DatabaseInitializer().initialize();
            System.out.println("Database initialized successfully.");

            UserDao userDao = new UserDao();
            try (Scanner scanner = new Scanner(System.in)) {
                if (!userDao.hasApprovedAdmin()) {
                    createFirstAdmin(userDao, scanner);
                }
                new Authentication(userDao, scanner).start();
            }
        } catch (SQLException e) {
            System.err.println("Unable to initialize or access the database: " + e.getMessage());
        }
    }

    /** Without this, nobody could approve the first account. */
    private static void createFirstAdmin(UserDao userDao, Scanner scanner) throws SQLException {
        System.out.println("\nNo administrator yet. Create the first admin account.");
        while (true) {
            System.out.print("Admin username: ");
            String username = scanner.nextLine().trim();
            System.out.print("Admin password: ");
            String password = scanner.nextLine();
            if (username.isBlank() || password.isBlank()) {
                System.out.println("Username and password are required.");
            } else if (!userDao.register(username, password, "ADMIN")) {
                System.out.println("That username already exists.");
            } else {
                int userId = userDao.authenticate(username, password).orElseThrow().userId();
                userDao.approveUser(userId);
                System.out.println("Admin account created.");
                return;
            }
        }
    }
}
