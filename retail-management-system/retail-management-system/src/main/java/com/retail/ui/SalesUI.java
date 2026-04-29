package com.retail.ui;

import com.retail.dao.ProductDAO;
import com.retail.dao.SaleDAO;
import com.retail.model.Product;
import com.retail.model.Sale;
import com.retail.model.SaleItem;
import com.retail.service.AuthService;
import com.retail.util.ConsoleIO;

import java.sql.SQLException;

/** Common billing / new-sale flow used by both Manager & Staff menus. */
public class SalesUI {

    private final ProductDAO productDAO = new ProductDAO();
    private final SaleDAO    saleDAO    = new SaleDAO();
    private final AuthService auth;

    public SalesUI(AuthService auth) { this.auth = auth; }

    public void newSale(int branchId) throws SQLException {
        ConsoleIO.title("NEW SALE  (Branch #" + branchId + ")");
        Sale sale = new Sale();
        sale.setBranchId(branchId);
        sale.setUserId(auth.currentUser() != null ? auth.currentUser().getId() : null);

        while (true) {
            String line = ConsoleIO.readLine(
                    "Add line (productId qty), 'list' to view products, 'done' to checkout: ");
            if (line.equalsIgnoreCase("done")) break;
            if (line.equalsIgnoreCase("list")) {
                productDAO.findAll().forEach(System.out::println);
                continue;
            }
            String[] parts = line.split("\\s+");
            if (parts.length != 2) { System.out.println("  ! Format: <productId> <qty>"); continue; }
            try {
                int pid = Integer.parseInt(parts[0]);
                int qty = Integer.parseInt(parts[1]);
                Product p = productDAO.findById(pid);
                if (p == null) { System.out.println("  ! No such product"); continue; }
                sale.addItem(new SaleItem(pid, qty, p.getPrice()));
                System.out.printf("  + %dx %s @ ₹%s   (running total ₹%s)%n",
                        qty, p.getName(), p.getPrice(), sale.getTotalAmount());
            } catch (NumberFormatException ex) {
                System.out.println("  ! Numbers only");
            }
        }

        if (sale.getItems().isEmpty()) {
            System.out.println("Cancelled — no items.");
            return;
        }

        try {
            long saleId = saleDAO.createSale(sale);
            System.out.println("\n=================== RECEIPT ===================");
            System.out.println("Sale #" + saleId + "  (Branch " + branchId + ")");
            for (SaleItem it : sale.getItems()) {
                Product p = productDAO.findById(it.getProductId());
                System.out.printf("  %-25s %d x ₹%-8s = ₹%s%n",
                        p == null ? "?" : p.getName(),
                        it.getQuantity(), it.getUnitPrice(), it.lineTotal());
            }
            System.out.println("-----------------------------------------------");
            System.out.println("TOTAL: ₹" + sale.getTotalAmount());
            System.out.println("===============================================");
        } catch (SQLException ex) {
            System.out.println("Sale failed and was rolled back: " + ex.getMessage());
        }
    }
}
