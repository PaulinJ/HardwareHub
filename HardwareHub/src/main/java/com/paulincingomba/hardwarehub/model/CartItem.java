package com.paulincingomba.hardwarehub.model;


public class CartItem {

    private int itemId;
    private String name;
    private String color;
    private String description;
    private double price;
    private int quantity;
    private double subtotal;

    public CartItem() {
    }

    public CartItem(int itemId, String name, String color,
            String description, double price, int quantity) {
        this.itemId = itemId;
        this.name = name;
        this.color = color;
        this.description = description;
        this.price = price;
        this.quantity = quantity;
        this.subtotal = price * quantity;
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

    public int getQuantity() {
        return quantity;
    }

    public double getSubtotal() {
        return subtotal;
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
        this.subtotal = v * this.quantity;
    }

    public void setQuantity(int v) {
        this.quantity = v;
        this.subtotal = v * this.price;
    }

    public void setSubtotal(double v) {
        this.subtotal = v;
    }
}
