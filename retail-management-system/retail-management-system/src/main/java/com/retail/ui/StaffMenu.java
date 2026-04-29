package com.retail.ui;

import com.retail.dao.InventoryDAO;
import com.retail.service.AuthService;
import com.retail.util.ConsoleIO;

import java.sql.SQLException;

/** Cashier / store-staff view — limited to viewing inventory & creating sales. */
public class StaffMenu {

    private final InventoryDAO inventoryDAO = new InventoryDAO();
    private final SalesUI      salesUI;
    private final AuthService  auth;

    public StaffMenu(AuthService auth) {
        this.auth    = auth;
        this.salesUI = new SalesUI(auth);
    }

    public void show() {
        Integer branchId = auth.currentUser().getBranchId();
        if (branchId == null) {
            System.out.println("Staff has no branch assigned.");
            return;
        }
        while (true) {
            ConsoleIO.title("STAFF MENU  (Branch #" + branchId + ")");
            System.out.println("1) New sale / billing");
            System.out.println("2) View branch inventory");
            System.out.println("0) Logout");
            int ch = ConsoleIO.readInt("> ");
            try {
                switch (ch) {
                    case 1 -> salesUI.newSale(branchId);
                    case 2 -> inventoryDAO.listByBranch(branchId).forEach(System.out::println);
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
}
