package com.vortex.mervitchop.models;

import com.google.firebase.firestore.DocumentId;

import java.util.Date;
import java.util.List;

public class Order {
    @DocumentId
    private String id;
    private String userId;
    private String userName;
    private String tableNumber;
    private List<CartItem> items;
    private double totalAmount;
    private String status; // "pending","confirmed","preparing","ready","delivered","cancelled"
    private String paymentStatus; // "unpaid","paid"
    private String paymentMethod; // "cash","mobile_money","card"
    private String notes;
    private Date createdAt;
    private Date updatedAt;
    private String orderNumber;

    public Order() {
    }

    public Order(String userId, String userName, String tableNumber,
                 List<CartItem> items, double totalAmount) {
        this.userId = userId;
        this.userName = userName;
        this.tableNumber = tableNumber;
        this.items = items;
        this.totalAmount = totalAmount;
        this.status = "pending";
        this.paymentStatus = "unpaid";
        this.createdAt = new Date();
        this.updatedAt = new Date();
        this.orderNumber = generateOrderNumber();
    }

    private String generateOrderNumber() {
        return "CMD-" + System.currentTimeMillis() % 100000;
    }

    public String getStatusLabel() {
        switch (status) {
            case "pending":
                return "En attente";
            case "confirmed":
                return "Confirmée";
            case "preparing":
                return "En préparation";
            case "ready":
                return "Prête";
            case "delivered":
                return "Livrée";
            case "cancelled":
                return "Annulée";
            default:
                return "Inconnue";
        }
    }

    public int getStatusColor() {
        switch (status) {
            case "pending":
                return 0xFFFFA000;
            case "confirmed":
                return 0xFF1976D2;
            case "preparing":
                return 0xFF7B1FA2;
            case "ready":
                return 0xFF388E3C;
            case "delivered":
                return 0xFF2E7D32;
            case "cancelled":
                return 0xFFD32F2F;
            default:
                return 0xFF9E9E9E;
        }
    }

    // Getters & Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getTableNumber() {
        return tableNumber;
    }

    public void setTableNumber(String tableNumber) {
        this.tableNumber = tableNumber;
    }

    public List<CartItem> getItems() {
        return items;
    }

    public void setItems(List<CartItem> items) {
        this.items = items;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
        this.updatedAt = new Date();
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public String getFormattedTotal() {
        return String.format("%,.0f FCFA", totalAmount);
    }
}