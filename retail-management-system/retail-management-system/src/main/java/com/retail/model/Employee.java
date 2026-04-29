package com.retail.model;

import java.math.BigDecimal;
import java.sql.Date;

public class Employee {
    private int id;
    private int branchId;
    private Integer userId;
    private String name;
    private String role;
    private BigDecimal salary;
    private Date hiredOn;

    public Employee() { }

    public Employee(int id, int branchId, Integer userId, String name,
                    String role, BigDecimal salary, Date hiredOn) {
        this.id = id;
        this.branchId = branchId;
        this.userId = userId;
        this.name = name;
        this.role = role;
        this.salary = salary;
        this.hiredOn = hiredOn;
    }

    public int        getId()       { return id; }
    public int        getBranchId() { return branchId; }
    public Integer    getUserId()   { return userId; }
    public String     getName()     { return name; }
    public String     getRole()     { return role; }
    public BigDecimal getSalary()   { return salary; }
    public Date       getHiredOn()  { return hiredOn; }

    public void setId(int id)               { this.id = id; }
    public void setBranchId(int b)          { this.branchId = b; }
    public void setUserId(Integer u)        { this.userId = u; }
    public void setName(String n)           { this.name = n; }
    public void setRole(String r)           { this.role = r; }
    public void setSalary(BigDecimal s)     { this.salary = s; }
    public void setHiredOn(Date d)          { this.hiredOn = d; }

    @Override
    public String toString() {
        return String.format("[%d] %-20s | %-12s | Branch:%d | ₹%s | Hired:%s",
                id, name, role, branchId, salary, hiredOn);
    }
}
