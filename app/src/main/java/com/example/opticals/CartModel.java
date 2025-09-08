package com.example.opticals;

public class CartModel {
    private String name;
    private int price;
    private String imageUrl;
    private int quantity;
    private String status;
    private long timestamp;

    public CartModel() {
        // Default constructor required for Firestore
    }

    public CartModel(String name, int price, String imageUrl, int quantity, String status,long timestamp) {
        this.name = name;
        this.price = price;
        this.imageUrl = imageUrl;
        this.quantity = quantity;
        this.status = status;        this.timestamp = timestamp;
    }

    public String getName() {
        return name;
    }

    public int getPrice() {
        return price;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getStatus() {
        return status;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public void setStatus(String status) {
        this.status = status;
    }
    public int getTotalPrice() {
        return price * quantity;
    }
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }



}
