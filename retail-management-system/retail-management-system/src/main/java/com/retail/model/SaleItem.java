package com.retail.model;

import java.math.BigDecimal;

public class SaleItem {
    private long saleItemId;
    private long saleId;
    private int productId;
    private int quantity;
    private BigDecimal unitPrice;

    public SaleItem() { }

    public SaleItem(int productId, int quantity, BigDecimal unitPrice) {
        this.productId = productId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public BigDecimal lineTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public long       getSaleItemId() { return saleItemId; }
    public long       getSaleId()     { return saleId; }
    public int        getProductId()  { return productId; }
    public int        getQuantity()   { return quantity; }
    public BigDecimal getUnitPrice()  { return unitPrice; }

    public void setSaleItemId(long v)        { this.saleItemId = v; }
    public void setSaleId(long v)            { this.saleId = v; }
    public void setProductId(int v)          { this.productId = v; }
    public void setQuantity(int v)           { this.quantity = v; }
    public void setUnitPrice(BigDecimal v)   { this.unitPrice = v; }
}
