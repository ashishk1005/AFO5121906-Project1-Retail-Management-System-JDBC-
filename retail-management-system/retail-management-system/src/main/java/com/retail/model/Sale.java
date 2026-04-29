package com.retail.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class Sale {
    private long id;
    private int branchId;
    private Integer userId;        // nullable
    private Timestamp saleDate;
    private BigDecimal totalAmount = BigDecimal.ZERO;
    private final List<SaleItem> items = new ArrayList<>();

    public long       getId()          { return id; }
    public int        getBranchId()    { return branchId; }
    public Integer    getUserId()      { return userId; }
    public Timestamp  getSaleDate()    { return saleDate; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public List<SaleItem> getItems()   { return items; }

    public void setId(long id)                       { this.id = id; }
    public void setBranchId(int branchId)            { this.branchId = branchId; }
    public void setUserId(Integer userId)            { this.userId = userId; }
    public void setSaleDate(Timestamp ts)            { this.saleDate = ts; }
    public void setTotalAmount(BigDecimal t)         { this.totalAmount = t; }

    public void addItem(SaleItem it) {
        items.add(it);
        totalAmount = totalAmount.add(it.lineTotal());
    }
}
