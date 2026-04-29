package com.retail.ui;

import com.retail.dao.*;
import com.retail.model.*;
import com.retail.util.ConsoleIO;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdminMenu {

    private final BranchDAO    branchDAO    = new BranchDAO();
    private final ProductDAO   productDAO   = new ProductDAO();
    private final InventoryDAO inventoryDAO = new InventoryDAO();
    private final UserDAO      userDAO      = new UserDAO();
    private final ReportDAO    reportDAO    = new ReportDAO();
    private final EmployeeDAO  employeeDAO  = new EmployeeDAO();

    public void show() {
        while (true) {
            ConsoleIO.title("ADMIN MENU");
            System.out.println("1) Branch management");
            System.out.println("2) Product / pricing management");
            System.out.println("3) Inventory across all branches");
            System.out.println("4) Bulk restock (batch)");
            System.out.println("5) User management");
            System.out.println("6) Reports & analytics");
            System.out.println("0) Logout");
            int ch = ConsoleIO.readInt("> ");
            try {
                switch (ch) {
                    case 1 -> branchMenu();
                    case 2 -> productMenu();
                    case 3 -> showAllInventory();
                    case 4 -> bulkRestock();
                    case 5 -> userMenu();
                    case 6 -> reportsMenu();
                    case 0 -> { return; }
                    default -> System.out.println("  ! Invalid option");
                }
            } catch (SQLException ex) {
                System.out.println("DB error: " + ex.getMessage());
            }
        }
    }

    // ------------------------------------------------------------------ branch
    private void branchMenu() throws SQLException {
        ConsoleIO.title("BRANCHES");
        System.out.println("1) List   2) Add   3) Update   4) Delete   0) Back");
        int ch = ConsoleIO.readInt("> ");
        switch (ch) {
            case 1 -> branchDAO.findAll().forEach(System.out::println);
            case 2 -> {
                Branch b = new Branch();
                b.setName    (ConsoleIO.readLine("Name: "));
                b.setLocation(ConsoleIO.readLine("Location: "));
                b.setPhone   (ConsoleIO.readLine("Phone: "));
                int id = branchDAO.add(b);
                System.out.println("Created branch #" + id);
            }
            case 3 -> {
                int id = ConsoleIO.readInt("Branch id to update: ");
                Branch existing = branchDAO.findById(id);
                if (existing == null) { System.out.println("Not found"); return; }
                existing.setName    (ConsoleIO.readLine("Name [" + existing.getName() + "]: "));
                existing.setLocation(ConsoleIO.readLine("Location [" + existing.getLocation() + "]: "));
                existing.setPhone   (ConsoleIO.readLine("Phone [" + existing.getPhone() + "]: "));
                System.out.println(branchDAO.update(existing) ? "Updated." : "Update failed.");
            }
            case 4 -> {
                int id = ConsoleIO.readInt("Branch id to delete: ");
                System.out.println(branchDAO.delete(id) ? "Deleted." : "Delete failed.");
            }
            default -> { }
        }
        ConsoleIO.pause();
    }

    // ------------------------------------------------------------------ product
    private void productMenu() throws SQLException {
        ConsoleIO.title("PRODUCTS");
        System.out.println("1) List  2) Add  3) Update price  4) Update product  5) Delete  6) Search  0) Back");
        int ch = ConsoleIO.readInt("> ");
        switch (ch) {
            case 1 -> productDAO.findAll().forEach(System.out::println);
            case 2 -> {
                Product p = new Product();
                p.setSku     (ConsoleIO.readLine("SKU: "));
                p.setName    (ConsoleIO.readLine("Name: "));
                p.setCategory(ConsoleIO.readLine("Category: "));
                p.setPrice   (ConsoleIO.readDecimal("Price: "));
                int id = productDAO.add(p);
                System.out.println("Created product #" + id);
            }
            case 3 -> {
                int id  = ConsoleIO.readInt("Product id: ");
                BigDecimal pr = ConsoleIO.readDecimal("New price: ");
                System.out.println(productDAO.updatePrice(id, pr) ? "Updated." : "Failed.");
            }
            case 4 -> {
                int id = ConsoleIO.readInt("Product id: ");
                Product existing = productDAO.findById(id);
                if (existing == null) { System.out.println("Not found"); return; }
                existing.setSku(ConsoleIO.readLine("SKU [" + existing.getSku() + "]: "));
                existing.setName(ConsoleIO.readLine("Name [" + existing.getName() + "]: "));
                existing.setCategory(ConsoleIO.readLine("Category [" + existing.getCategory() + "]: "));
                String priceStr = ConsoleIO.readLine("Price [" + existing.getPrice() + "]: ");
                if (!priceStr.isEmpty()) existing.setPrice(new BigDecimal(priceStr));
                System.out.println(productDAO.update(existing) ? "Updated." : "Failed.");
            }
            case 5 -> {
                int id = ConsoleIO.readInt("Product id: ");
                System.out.println(productDAO.delete(id) ? "Deleted." : "Failed.");
            }
            case 6 -> {
                String t = ConsoleIO.readLine("Search term: ");
                productDAO.search(t).forEach(System.out::println);
            }
            default -> { }
        }
        ConsoleIO.pause();
    }

    // ------------------------------------------------------------------ inventory
    private void showAllInventory() throws SQLException {
        ConsoleIO.title("INVENTORY (ALL BRANCHES)");
        inventoryDAO.listAll().forEach(System.out::println);
        ConsoleIO.pause();
    }

    /** Demonstrates JDBC batch processing. */
    private void bulkRestock() throws SQLException {
        ConsoleIO.title("BULK RESTOCK (BATCH)");
        int branchId = ConsoleIO.readInt("Target branch id: ");
        Map<Integer, Integer> map = new HashMap<>();
        System.out.println("Enter productId<space>qty per line. Blank line to finish.");
        while (true) {
            String line = ConsoleIO.readLine("> ");
            if (line.isEmpty()) break;
            String[] parts = line.split("\\s+");
            if (parts.length != 2) { System.out.println("  ! Format: <productId> <qty>"); continue; }
            try {
                map.put(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
            } catch (NumberFormatException e) {
                System.out.println("  ! Numbers only");
            }
        }
        if (map.isEmpty()) { System.out.println("Nothing to do."); return; }
        int[] result = inventoryDAO.bulkRestock(branchId, map);
        System.out.println("Batch executed. Rows affected per statement: " +
                java.util.Arrays.toString(result));
        ConsoleIO.pause();
    }

    // ------------------------------------------------------------------ users
    private void userMenu() throws SQLException {
        ConsoleIO.title("USERS");
        System.out.println("1) List  2) Add  3) Activate/Deactivate  0) Back");
        int ch = ConsoleIO.readInt("> ");
        switch (ch) {
            case 1 -> userDAO.listAll().forEach(System.out::println);
            case 2 -> {
                User u = new User();
                u.setUsername(ConsoleIO.readLine("Username: "));
                String pwd   = ConsoleIO.readLine("Password: ");
                u.setFullName(ConsoleIO.readLine("Full name: "));
                String role  = ConsoleIO.readLine("Role (ADMIN/MANAGER/STAFF): ").toUpperCase();
                u.setRole(User.Role.valueOf(role));
                if (u.getRole() != User.Role.ADMIN) {
                    u.setBranchId(ConsoleIO.readInt("Branch id: "));
                }
                u.setActive(true);
                int id = userDAO.add(u, pwd);
                System.out.println("Created user #" + id);
            }
            case 3 -> {
                int id    = ConsoleIO.readInt("User id: ");
                boolean a = ConsoleIO.readLine("Active? (y/n): ").equalsIgnoreCase("y");
                System.out.println(userDAO.setActive(id, a) ? "Updated." : "Failed.");
            }
            default -> { }
        }
        ConsoleIO.pause();
    }

    // ------------------------------------------------------------------ reports
    private void reportsMenu() throws SQLException {
        ConsoleIO.title("REPORTS");
        System.out.println("1) Branch-wise sales");
        System.out.println("2) Top-selling products");
        System.out.println("3) Low-stock report");
        System.out.println("4) Employees per branch");
        System.out.println("0) Back");
        int ch = ConsoleIO.readInt("> ");
        switch (ch) {
            case 1 -> {
                List<ReportDAO.BranchSales> rows = reportDAO.branchWiseSales();
                System.out.printf("%-4s %-15s %-8s %-12s%n", "ID", "Branch", "Bills", "Revenue");
                for (var r : rows) {
                    System.out.printf("%-4d %-15s %-8d ₹%-12s%n",
                            r.branchId(), r.branchName(), r.billCount(), r.totalRevenue());
                }
            }
            case 2 -> {
                int n = ConsoleIO.readIntOrDefault("How many products [10]: ", 10);
                System.out.printf("%-4s %-25s %-8s %-12s%n", "ID", "Name", "Units", "Revenue");
                for (var r : reportDAO.topSellingProducts(n)) {
                    System.out.printf("%-4d %-25s %-8d ₹%-12s%n",
                            r.productId(), r.productName(), r.unitsSold(), r.revenue());
                }
            }
            case 3 -> {
                int t = ConsoleIO.readIntOrDefault("Threshold [20]: ", 20);
                for (var r : reportDAO.lowStockReport(t)) {
                    System.out.printf("Branch %-15s | %-25s | Qty %d%n",
                            r.branchName(), r.productName(), r.quantity());
                }
            }
            case 4 -> employeeDAO.listAll().forEach(System.out::println);
            default -> { }
        }
        ConsoleIO.pause();
    }
}
