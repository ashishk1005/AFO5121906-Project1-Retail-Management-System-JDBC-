package com.retail.dao;

import com.retail.db.DBConnection;

import java.sql.*;

/**
 * Atomic stock transfer between two branches.
 * <p>
 * Uses a single transaction with row-level locking on both inventory rows
 * (locks acquired in branch_id order to avoid deadlocks).
 */
public class TransferDAO {

    private final InventoryDAO inventoryDAO = new InventoryDAO();

    public long transfer(int fromBranchId, int toBranchId, int productId,
                         int qty, Integer userId, String notes) throws SQLException {
        if (fromBranchId == toBranchId)
            throw new IllegalArgumentException("Source and destination branches must differ");
        if (qty <= 0)
            throw new IllegalArgumentException("Quantity must be positive");

        try (Connection c = DBConnection.get()) {
            c.setAutoCommit(false);
            c.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            try {
                // Lock rows in deterministic order to avoid deadlocks
                int firstBranch  = Math.min(fromBranchId, toBranchId);
                int secondBranch = Math.max(fromBranchId, toBranchId);
                inventoryDAO.lockAndGetStock(c, firstBranch,  productId);
                inventoryDAO.lockAndGetStock(c, secondBranch, productId);

                int srcQty = inventoryDAO.lockAndGetStock(c, fromBranchId, productId);
                if (srcQty < 0)
                    throw new SQLException("Source branch has no inventory record for product " + productId);
                if (srcQty < qty)
                    throw new SQLException("Insufficient stock at source (have " + srcQty + ", need " + qty + ")");

                inventoryDAO.adjustStock(c, fromBranchId, productId, -qty);
                inventoryDAO.adjustStock(c, toBranchId,   productId, +qty);

                long transferId;
                String sql = "INSERT INTO stock_transfers " +
                        "(from_branch_id, to_branch_id, product_id, quantity, transferred_by, notes) " +
                        "VALUES (?,?,?,?,?,?)";
                try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, fromBranchId);
                    ps.setInt(2, toBranchId);
                    ps.setInt(3, productId);
                    ps.setInt(4, qty);
                    if (userId == null) ps.setNull(5, Types.INTEGER);
                    else ps.setInt(5, userId);
                    ps.setString(6, notes);
                    ps.executeUpdate();
                    try (ResultSet k = ps.getGeneratedKeys()) {
                        if (!k.next()) throw new SQLException("No transfer_id generated");
                        transferId = k.getLong(1);
                    }
                }

                c.commit();
                return transferId;
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }
}
