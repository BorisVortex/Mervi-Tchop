package com.vortex.mervitchop.models;

public class CartItem {
    private String dishId;
    private String dishName;
    private String dishImageUrl;
    private double dishPrice;
    private int quantity;
    private String note;

    public CartItem() {
    }

    public CartItem(Dish dish, int quantity) {
        this.dishId = dish.getId();
        this.dishName = dish.getName();
        this.dishImageUrl = dish.getImageUrl();
        this.dishPrice = dish.getPrice();
        this.quantity = quantity;
    }

    public double getSubTotal() {
        return dishPrice * quantity;
    }

    // Getters & Setters
    public String getDishId() {
        return dishId;
    }

    public void setDishId(String dishId) {
        this.dishId = dishId;
    }

    public String getDishName() {
        return dishName;
    }

    public void setDishName(String dishName) {
        this.dishName = dishName;
    }

    public String getDishImageUrl() {
        return dishImageUrl;
    }

    public void setDishImageUrl(String dishImageUrl) {
        this.dishImageUrl = dishImageUrl;
    }

    public double getDishPrice() {
        return dishPrice;
    }

    public void setDishPrice(double dishPrice) {
        this.dishPrice = dishPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
