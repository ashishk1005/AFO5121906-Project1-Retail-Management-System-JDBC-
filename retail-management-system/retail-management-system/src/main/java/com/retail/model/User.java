package com.retail.model;

public class User {

    public enum Role { ADMIN, MANAGER, STAFF }

    private int id;
    private String username;
    private String fullName;
    private Role role;
    private Integer branchId;     // nullable for ADMIN
    private boolean active;

    public User() { }

    public User(int id, String username, String fullName,
                Role role, Integer branchId, boolean active) {
        this.id = id;
        this.username = username;
        this.fullName = fullName;
        this.role = role;
        this.branchId = branchId;
        this.active = active;
    }

    public int     getId()       { return id; }
    public String  getUsername() { return username; }
    public String  getFullName() { return fullName; }
    public Role    getRole()     { return role; }
    public Integer getBranchId() { return branchId; }
    public boolean isActive()    { return active; }

    public void setId(int id)               { this.id = id; }
    public void setUsername(String u)       { this.username = u; }
    public void setFullName(String n)       { this.fullName = n; }
    public void setRole(Role r)             { this.role = r; }
    public void setBranchId(Integer b)      { this.branchId = b; }
    public void setActive(boolean a)        { this.active = a; }

    @Override
    public String toString() {
        return String.format("%s (%s) - %s",
                username, role, branchId == null ? "ALL" : "Branch " + branchId);
    }
}
