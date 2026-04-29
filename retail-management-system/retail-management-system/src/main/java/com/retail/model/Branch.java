package com.retail.model;

public class Branch {
    private int id;
    private String name;
    private String location;
    private String phone;

    public Branch() { }

    public Branch(int id, String name, String location, String phone) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.phone = phone;
    }

    public int    getId()       { return id; }
    public String getName()     { return name; }
    public String getLocation() { return location; }
    public String getPhone()    { return phone; }

    public void setId(int id)               { this.id = id; }
    public void setName(String name)        { this.name = name; }
    public void setLocation(String loc)     { this.location = loc; }
    public void setPhone(String phone)      { this.phone = phone; }

    @Override
    public String toString() {
        return String.format("[%d] %-15s | %-25s | %s",
                id, name, location, phone == null ? "-" : phone);
    }
}
