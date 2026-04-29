package com.retail.dao;

import com.retail.db.DBConnection;
import com.retail.model.Branch;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BranchDAO {

    public int add(Branch b) throws SQLException {
        String sql = "INSERT INTO branches (name, location, phone) VALUES (?,?,?)";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, b.getName());
            ps.setString(2, b.getLocation());
            ps.setString(3, b.getPhone());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return -1;
    }

    public boolean update(Branch b) throws SQLException {
        String sql = "UPDATE branches SET name=?, location=?, phone=? WHERE branch_id=?";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, b.getName());
            ps.setString(2, b.getLocation());
            ps.setString(3, b.getPhone());
            ps.setInt(4, b.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int branchId) throws SQLException {
        String sql = "DELETE FROM branches WHERE branch_id=?";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, branchId);
            return ps.executeUpdate() > 0;
        }
    }

    public Branch findById(int id) throws SQLException {
        String sql = "SELECT branch_id, name, location, phone FROM branches WHERE branch_id=?";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public List<Branch> findAll() throws SQLException {
        String sql = "SELECT branch_id, name, location, phone FROM branches ORDER BY branch_id";
        List<Branch> out = new ArrayList<>();
        try (Connection c = DBConnection.get();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) out.add(map(rs));
        }
        return out;
    }

    private Branch map(ResultSet rs) throws SQLException {
        return new Branch(
                rs.getInt("branch_id"),
                rs.getString("name"),
                rs.getString("location"),
                rs.getString("phone"));
    }
}
