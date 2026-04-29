package com.retail.ui;

import com.retail.dao.*;
import com.retail.model.*;
import com.retail.service.AuthService;
import com.retail.util.ConsoleIO;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;

/** Branch manager view — scoped to the current user's branch. */
public class ManagerMenu {

    private final InventoryDAO inventoryDAO = new InventoryDAO();
    private final TransferDAO  transferDAO  = new TransferDAO();
    private final EmployeeDAO  employeeDAO  = new EmployeeDAO();
    private final ReportDAO    reportDAO    = new ReportDAO();
    private final BranchDAO    branchDAO    = new BranchDAO();

    private final AuthService auth;
    private final SalesUI     salesUI;

    public ManagerMenu(AuthService auth) {
        this.auth = auth;
        this.salesUI = new SalesUI(auth);
    }

    public void show() {
        Integer branchId = auth.currentUser().getBranchId();
        if (branchId == null) {
            System.out.println("Manager has no branch assigned.");
            return;
        }
        while (true) {
            ConsoleIO.title("MANAGER MENU  (Branch #" + branchId + ")");
            System.out.println("1) View branch inventory");
            System.out.println("2) Restock single product");
            System.out.println("3) Stock transfer (to another branch)");
            System.out.println("4) New sale / billing");
            System.out.println("5) Employees in my branch");
            System.out.println("6) Add employee");
            System.out.println("7) Today's revenue (this branch)");
            System.out.println("0) Logout");
            int ch = ConsoleIO.readInt("> ");
            try {
                switch (ch) {
                    case 1 -> inventoryDAO.listByBranch(branchId).forEach(System.out::println);
                    case 2 -> {
                        int pid = ConsoleIO.readInt("Product id: ");
                        int qty = ConsoleIO.readInt("Quantity to add: ");
                        inventoryDAO.upsertStock(branchId, pid, qty);
                        System.out.println("Stock added.");
                    }
                    case 3 -> doTransfer(branchId);
                    case 4 -> salesUI.newSale(branchId);
                    case 5 -> employeeDAO.listByBranch(branchId).forEach(System.out::println);
                    case 6 -> addEmployee(branchId);
                    case 7 -> System.out.println("Today's revenue: ₹" + reportDAO.todayRevenue(branchId));
                    case 0 -> { return; }
                    default -> System.out.println("  ! Invalid");
                }
                ConsoleIO.pause();
            } catch (SQLException ex) {
                System.out.println("DB error: " + ex.getMessage());
                ConsoleIO.pause();
            }
        }
    }

    private void doTransfer(int fromBranch) throws SQLException {
        ConsoleIO.title("STOCK TRANSFER");
        System.out.println("Available branches:");
        for (Branch b : branchDAO.findAll()) {
            if (b.getId() != fromBranch) System.out.println(b);
        }
        int toBranch = ConsoleIO.readInt("Destination branch id: ");
        int pid      = ConsoleIO.readInt("Product id: ");
        int qty      = ConsoleIO.readInt("Quantity: ");
        String notes = ConsoleIO.readLine("Notes (optional): ");
        try {
            long id = transferDAO.transfer(fromBranch, toBranch, pid, qty,
                    auth.currentUser().getId(), notes);
            System.out.println("Transfer #" + id + " complete.");
        } catch (IllegalArgumentException ex) {
            System.out.println("Invalid transfer: " + ex.getMessage());
        }
    }

    private void addEmployee(int branchId) throws SQLException {
        Employee e = new Employee();
        e.setBranchId(branchId);
        e.setName  (ConsoleIO.readLine("Employee name: "));
        e.setRole  (ConsoleIO.readLine("Role: "));
        e.setSalary(ConsoleIO.readDecimal("Salary: "));
        e.setHiredOn(Date.valueOf(java.time.LocalDate.now()));
        int id = employeeDAO.add(e);
        System.out.println("Created employee #" + id);
    }
}
