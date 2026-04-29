package com.retail.dao;

import com.retail.db.DBConnection;
import com.retail.model.Product;
import com.retail.model.Sale;
import com.retail.model.SaleItem;

import java.math.BigDecimal;
import java.sql.*;
import java.util.List;

/**
 * Persists a complete {@link Sale} (header + items) in a single ACID
 * transaction with row-level locking on inventory to prevent over-selling
 * under concurrency.
 */
public class SaleDAO {

    private final InventoryDAO inventoryDAO = new InventoryDAO();

    /**
     * Creates a sale.
     * <ol>
     *   <li>Begin transaction.</li>
     *   <li>For every line: lock inventory row, verify stock, decrement.</li>
     *   <li>Insert sale header.</li>
     *   <li>Batch-insert sale_items.</li>
     *   <li>Update sale.total_amount, commit.</li>
     * </ol>
     */
    public long createSale(Sale sale) throws SQLException {
        try (Connection c = DBConnection.get()) {
            c.setAutoCommit(false);
            c.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            try {
                // 1) Lock + decrement inventory
                BigDecimal total = BigDecimal.ZERO;
                for (SaleItem it : sale.getItems()) {
                    int stock = inventoryDAO.lockAndGetStock(c, sale.getBranchId(), it.getProductId());
                    if (stock < 0) {
                        throw new SQLException("Product " + it.getProductId() +
                                " not stocked in branch " + sale.getBranchId());
                    }
                    if (stock < it.getQuantity()) {
                        throw new SQLException("Insufficient stock for product " +
                                it.getProductId() + " (have " + stock +
                                ", need " + it.getQuantity() + ")");
                    }
                    inventoryDAO.adjustStock(c, sale.getBranchId(),
                            it.getProductId(), -it.getQuantity());
                    total = total.add(it.lineTotal());
                }

                // 2) Insert header
                long saleId;
                String ins = "INSERT INTO sales (branch_id, user_id, total_amount) VALUES (?,?,?)";
                try (PreparedStatement ps = c.prepareStatement(ins, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, sale.getBranchId());
                    if (sale.getUserId() == null) ps.setNull(2, Types.INTEGER);
                    else ps.setInt(2, sale.getUserId());
                    ps.setBigDecimal(3, total);
                    ps.executeUpdate();
                    try (ResultSet k = ps.getGeneratedKeys()) {
                        if (!k.next()) throw new SQLException("No sale_id generated");
                        saleId = k.getLong(1);
                    }
                }
                sale.setId(saleId);
                sale.setTotalAmount(total);

                // 3) Batch insert lines
                String insLine = "INSERT INTO sale_items (sale_id, product_id, quantity, unit_price) " +
                                 "VALUES (?,?,?,?)";
                try (PreparedStatement ps = c.prepareStatement(insLine)) {
                    for (SaleItem it : sale.getItems()) {
                        ps.setLong(1, saleId);
                        ps.setInt(2, it.getProductId());
                        ps.setInt(3, it.getQuantity());
                        ps.setBigDecimal(4, it.getUnitPrice());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                c.commit();
                return saleId;
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    public BigDecimal totalSalesForBranch(int branchId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(total_amount),0) FROM sales WHERE branch_id=?";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, branchId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getBigDecimal(1);
            }
        }
        return BigDecimal.ZERO;
    }

    public BigDecimal grandTotalSales() throws SQLException {
        String sql = "SELECT COALESCE(SUM(total_amount),0) FROM sales";
        try (Connection c = DBConnection.get();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getBigDecimal(1);
        }
        return BigDecimal.ZERO;
    }
}
