package com.retail.model;

import java.math.BigDecimal;

public class Product {
    private int id;
    private String sku;
    private String name;
    private String category;
    private BigDecimal price;

    public Product() { }

    public Product(int id, String sku, String name, String category, BigDecimal price) {
        this.id = id;
        this.sku = sku;
        this.name = name;
        this.category = category;
        this.price = price;
    }

    public int        getId()       { return id; }
    public String     getSku()      { return sku; }
    public String     getName()     { return name; }
    public String     getCategory() { return category; }
    public BigDecimal getPrice()    { return price; }

    public void setId(int id)                      { this.id = id; }
    public void setSku(String sku)                 { this.sku = sku; }
    public void setName(String name)               { this.name = name; }
    public void setCategory(String c)              { this.category = c; }
    public void setPrice(BigDecimal p)             { this.price = p; }

    @Override
    public String toString() {
        return String.format("[%d] %-10s %-25s %-12s ₹%s",
                id, sku, name, category == null ? "-" : category, price);
    }
}
