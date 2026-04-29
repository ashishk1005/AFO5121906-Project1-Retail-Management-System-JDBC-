package com.retail;

import com.retail.model.User;
import com.retail.service.AuthService;
import com.retail.ui.AdminMenu;
import com.retail.ui.ManagerMenu;
import com.retail.ui.StaffMenu;
import com.retail.util.ConsoleIO;

import java.sql.SQLException;

/**
 * Entry point for the Multi-Branch Retail Management System.
 *
 * <pre>
 *   javac (see build.sh) -> java -cp ... com.retail.Main
 * </pre>
 */
public class Main {

    public static void main(String[] args) {
        AuthService auth = new AuthService();

        System.out.println("======================================================");
        System.out.println("   Multi-Branch Retail Management System  (JDBC)");
        System.out.println("======================================================");

        while (true) {
            ConsoleIO.title("LOGIN");
            String user = ConsoleIO.readLine("Username (or 'exit'): ");
            if (user.equalsIgnoreCase("exit")) break;
            String pwd  = ConsoleIO.readLine("Password: ");

            User u;
            try {
                u = auth.login(user, pwd);
            } catch (SQLException ex) {
                System.out.println("DB error: " + ex.getMessage());
                continue;
            }
            if (u == null) {
                System.out.println("Invalid credentials.");
                continue;
            }
            System.out.println("Welcome, " + u.getFullName() + " (" + u.getRole() + ")");

            switch (u.getRole()) {
                case ADMIN   -> new AdminMenu().show();
                case MANAGER -> new ManagerMenu(auth).show();
                case STAFF   -> new StaffMenu(auth).show();
            }
            auth.logout();
        }

        System.out.println("Goodbye.");
    }
}
