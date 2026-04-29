package com.retail.dao;

import com.retail.db.DBConnection;
import com.retail.model.InventoryRow;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Inventory DAO.
 * <p>
 * Demonstrates: prepared statements, batch processing, row-level locking
 * (SELECT ... FOR UPDATE) for concurrency control.
 */
public class InventoryDAO {

    /** Insert / increase stock for a (branch, product) pair. */
    public void upsertStock(int branchId, int productId, int qty) throws SQLException {
        String sql = "INSERT INTO inventory (branch_id, product_id, quantity) " +
                     "VALUES (?,?,?) " +
                     "ON DUPLICATE KEY UPDATE quantity = quantity + VALUES(quantity)";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, branchId);
            ps.setInt(2, productId);
            ps.setInt(3, qty);
            ps.executeUpdate();
        }
    }

    /**
     * Bulk restock using JDBC batch processing.
     * @param branchId  target branch
     * @param productQty map of productId -> quantity to add
     */
    public int[] bulkRestock(int branchId, Map<Integer, Integer> productQty) throws SQLException {
        String sql = "INSERT INTO inventory (branch_id, product_id, quantity) " +
                     "VALUES (?,?,?) " +
                     "ON DUPLICATE KEY UPDATE quantity = quantity + VALUES(quantity)";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            c.setAutoCommit(false);
            try {
                for (var e : productQty.entrySet()) {
                    ps.setInt(1, branchId);
                    ps.setInt(2, e.getKey());
                    ps.setInt(3, e.getValue());
                    ps.addBatch();
                }
                int[] result = ps.executeBatch();
                c.commit();
                return result;
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    public int getStock(int branchId, int productId) throws SQLException {
        String sql = "SELECT quantity FROM inventory WHERE branch_id=? AND product_id=?";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, branchId);
            ps.setInt(2, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return 0;
    }

    /**
     * Locks the inventory row for the given (branch, product) using
     * {@code SELECT ... FOR UPDATE}. Caller MUST be in a transaction.
     */
    public int lockAndGetStock(Connection c, int branchId, int productId) throws SQLException {
        String sql = "SELECT quantity FROM inventory " +
                     "WHERE branch_id=? AND product_id=? FOR UPDATE";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, branchId);
            ps.setInt(2, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;          // row missing
    }

    /** Adjusts stock by {@code delta} (can be negative). Used inside transactions. */
    public void adjustStock(Connection c, int branchId, int productId, int delta) throws SQLException {
        String sql = "UPDATE inventory SET quantity = quantity + ? " +
                     "WHERE branch_id=? AND product_id=?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, delta);
            ps.setInt(2, branchId);
            ps.setInt(3, productId);
            int n = ps.executeUpdate();
            if (n == 0) {
                // create row if missing & delta is positive
                if (delta > 0) {
                    String ins = "INSERT INTO inventory (branch_id, product_id, quantity) VALUES (?,?,?)";
                    try (PreparedStatement p2 = c.prepareStatement(ins)) {
                        p2.setInt(1, branchId);
                        p2.setInt(2, productId);
                        p2.setInt(3, delta);
                        p2.executeUpdate();
                    }
                } else {
                    throw new SQLException(
                        "No inventory row to decrement for branch " + branchId +
                        ", product " + productId);
                }
            }
        }
    }

    public List<InventoryRow> listByBranch(int branchId) throws SQLException {
        String sql = """
                SELECT i.branch_id, b.name AS branch_name,
                       i.product_id, p.name AS product_name,
                       i.quantity
                FROM inventory i
                JOIN branches b ON b.branch_id  = i.branch_id
                JOIN products p ON p.product_id = i.product_id
                WHERE i.branch_id = ?
                ORDER BY p.name
                """;
        List<InventoryRow> out = new ArrayList<>();
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, branchId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(map(rs));
            }
        }
        return out;
    }

    public List<InventoryRow> listAll() throws SQLException {
        String sql = """
                SELECT i.branch_id, b.name AS branch_name,
                       i.product_id, p.name AS product_name,
                       i.quantity
                FROM inventory i
                JOIN branches b ON b.branch_id  = i.branch_id
                JOIN products p ON p.product_id = i.product_id
                ORDER BY b.name, p.name
                """;
        List<InventoryRow> out = new ArrayList<>();
        try (Connection c = DBConnection.get();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) out.add(map(rs));
        }
        return out;
    }

    public List<InventoryRow> findByProduct(int productId) throws SQLException {
        String sql = """
                SELECT i.branch_id, b.name AS branch_name,
                       i.product_id, p.name AS product_name,
                       i.quantity
                FROM inventory i
                JOIN branches b ON b.branch_id  = i.branch_id
                JOIN products p ON p.product_id = i.product_id
                WHERE i.product_id = ?
                ORDER BY b.name
                """;
        List<InventoryRow> out = new ArrayList<>();
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(map(rs));
            }
        }
        return out;
    }

    private InventoryRow map(ResultSet rs) throws SQLException {
        return new InventoryRow(
                rs.getInt("branch_id"),
                rs.getString("branch_name"),
                rs.getInt("product_id"),
                rs.getString("product_name"),
                rs.getInt("quantity"));
    }
}
