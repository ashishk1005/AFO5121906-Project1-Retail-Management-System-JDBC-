package com.retail.dao;

import com.retail.db.DBConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Read-only analytical queries powering the reporting module. */
public class ReportDAO {

    public record BranchSales(int branchId, String branchName,
                              long billCount, BigDecimal totalRevenue) { }

    public record TopProduct(int productId, String productName,
                             long unitsSold, BigDecimal revenue) { }

    public record LowStock(int branchId, String branchName,
                           int productId, String productName, int quantity) { }

    /** Sales totals grouped by branch. */
    public List<BranchSales> branchWiseSales() throws SQLException {
        String sql = """
                SELECT b.branch_id, b.name,
                       COUNT(s.sale_id) AS bills,
                       COALESCE(SUM(s.total_amount),0) AS revenue
                FROM branches b
                LEFT JOIN sales s ON s.branch_id = b.branch_id
                GROUP BY b.branch_id, b.name
                ORDER BY revenue DESC
                """;
        List<BranchSales> out = new ArrayList<>();
        try (Connection c = DBConnection.get();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                out.add(new BranchSales(
                        rs.getInt("branch_id"),
                        rs.getString("name"),
                        rs.getLong("bills"),
                        rs.getBigDecimal("revenue")));
            }
        }
        return out;
    }

    public List<TopProduct> topSellingProducts(int limit) throws SQLException {
        String sql = """
                SELECT p.product_id, p.name,
                       COALESCE(SUM(si.quantity),0) AS units,
                       COALESCE(SUM(si.line_total),0) AS revenue
                FROM products p
                LEFT JOIN sale_items si ON si.product_id = p.product_id
                GROUP BY p.product_id, p.name
                ORDER BY units DESC
                LIMIT ?
                """;
        List<TopProduct> out = new ArrayList<>();
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new TopProduct(
                            rs.getInt("product_id"),
                            rs.getString("name"),
                            rs.getLong("units"),
                            rs.getBigDecimal("revenue")));
                }
            }
        }
        return out;
    }

    public List<LowStock> lowStockReport(int threshold) throws SQLException {
        String sql = """
                SELECT i.branch_id, b.name AS branch_name,
                       i.product_id, p.name AS product_name,
                       i.quantity
                FROM inventory i
                JOIN branches b ON b.branch_id  = i.branch_id
                JOIN products p ON p.product_id = i.product_id
                WHERE i.quantity <= ?
                ORDER BY i.quantity ASC, b.name
                """;
        List<LowStock> out = new ArrayList<>();
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, threshold);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new LowStock(
                            rs.getInt("branch_id"),
                            rs.getString("branch_name"),
                            rs.getInt("product_id"),
                            rs.getString("product_name"),
                            rs.getInt("quantity")));
                }
            }
        }
        return out;
    }

    public BigDecimal todayRevenue(int branchId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(total_amount),0) FROM sales " +
                     "WHERE branch_id=? AND DATE(sale_date)=CURDATE()";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, branchId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getBigDecimal(1);
            }
        }
        return BigDecimal.ZERO;
    }
}
