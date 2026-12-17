package com.yourdomain.ui;

import com.yourdomain.dao.ActivityLogDao;
import com.yourdomain.dao.UserDao;
import com.yourdomain.model.User;

import java.sql.SQLException;
import java.util.Scanner;

abstract class RoleMenu {
    protected final UserDao userDao;
    protected final Scanner scanner;
    protected final User user;
    protected final ActivityLogDao logDao = new ActivityLogDao();

    protected RoleMenu(UserDao userDao, Scanner scanner, User user) {
        this.userDao = userDao;
        this.scanner = scanner;
        this.user = user;
    }

    protected void waitForReturn() {
        System.out.println("Press Enter to return to the main authentication menu.");
        scanner.nextLine();
        logLogout();
    }

    protected void logLogout() {
        logSafely("LOGOUT", "User left the role menu.");
    }

    /** A logging failure is reported but does not undo or hide the completed action. */
    protected void logSafely(String actionType, String description) {
        try {
            logDao.logAction(user.userId(), actionType, description);
        } catch (SQLException e) {
            System.out.println("Could not record activity: " + e.getMessage());
        }
    }
}
