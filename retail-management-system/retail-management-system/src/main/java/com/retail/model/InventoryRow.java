package com.retail.model;

public class InventoryRow {
    private int branchId;
    private String branchName;
    private int productId;
    private String productName;
    private int quantity;

    public InventoryRow(int branchId, String branchName,
                        int productId, String productName, int quantity) {
        this.branchId = branchId;
        this.branchName = branchName;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
    }

    public int    getBranchId()    { return branchId; }
    public String getBranchName()  { return branchName; }
    public int    getProductId()   { return productId; }
    public String getProductName() { return productName; }
    public int    getQuantity()    { return quantity; }

    @Override
    public String toString() {
        return String.format("Branch %-15s | Product %-25s | Qty: %d",
                branchName, productName, quantity);
    }
}
