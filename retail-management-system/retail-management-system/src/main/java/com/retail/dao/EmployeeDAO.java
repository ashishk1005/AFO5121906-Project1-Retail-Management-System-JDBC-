package com.retail.dao;

import com.retail.db.DBConnection;
import com.retail.model.Employee;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {

    public int add(Employee e) throws SQLException {
        String sql = "INSERT INTO employees (branch_id, user_id, name, role, salary, hired_on) " +
                     "VALUES (?,?,?,?,?,?)";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, e.getBranchId());
            if (e.getUserId() == null) ps.setNull(2, Types.INTEGER);
            else ps.setInt(2, e.getUserId());
            ps.setString(3, e.getName());
            ps.setString(4, e.getRole());
            ps.setBigDecimal(5, e.getSalary());
            ps.setDate(6, e.getHiredOn());
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) {
                if (k.next()) return k.getInt(1);
            }
        }
        return -1;
    }

    public boolean delete(int employeeId) throws SQLException {
        String sql = "DELETE FROM employees WHERE employee_id=?";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, employeeId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Employee> listByBranch(int branchId) throws SQLException {
        String sql = "SELECT * FROM employees WHERE branch_id=? ORDER BY name";
        List<Employee> out = new ArrayList<>();
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, branchId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(map(rs));
            }
        }
        return out;
    }

    public List<Employee> listAll() throws SQLException {
        String sql = "SELECT * FROM employees ORDER BY branch_id, name";
        List<Employee> out = new ArrayList<>();
        try (Connection c = DBConnection.get();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) out.add(map(rs));
        }
        return out;
    }

    private Employee map(ResultSet rs) throws SQLException {
        int uid = rs.getInt("user_id");
        Integer userId = rs.wasNull() ? null : uid;
        return new Employee(
                rs.getInt("employee_id"),
                rs.getInt("branch_id"),
                userId,
                rs.getString("name"),
                rs.getString("role"),
                rs.getBigDecimal("salary"),
                rs.getDate("hired_on"));
    }
}
