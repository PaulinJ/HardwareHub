package com.paulincingomba.hardwarehub.model;

/*
Item:represents one row in the items table. Called Items.java in the
 deliverable requirements.
 When ItemsResource returns a List<Item>, JSON Binding automatically converts
 it to a JSON array
 The JSP viewall.jsp loops over this array to build the HTML table.
 */
public class Item {

    private int itemId;
    private String name;
    private String color;
    private String description;
    private double price;
    private boolean available;

    public Item() {
    }

    public Item(int itemId, String name, String color,
            String description, double price, boolean available) {
        this.itemId = itemId;
        this.name = name;
        this.color = color;
        this.description = description;
        this.price = price;
        this.available = available;
    }

    public int getItemId() {
        return itemId;
    }

    public String getName() {
        return name;
    }

    public String getColor() {
        return color;
    }

    public String getDescription() {
        return description;
    }

    public double getPrice() {
        return price;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setItemId(int v) {
        this.itemId = v;
    }

    public void setName(String v) {
        this.name = v;
    }

    public void setColor(String v) {
        this.color = v;
    }

    public void setDescription(String v) {
        this.description = v;
    }

    public void setPrice(double v) {
        this.price = v;
    }

    public void setAvailable(boolean v) {
        this.available = v;
    }
}
