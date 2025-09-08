package com.example.opticals;

public class OrderModel {
    private String productName;
    private int quantity;
    private int totalPrice;
    private String imageUrl;
    private String status;
    private long timestamp;

    public OrderModel() {
        // Required empty constructor for Firestore
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getTotalPrice() {
        return totalPrice;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getStatus() {
        return status;
    }

    public long getTimestamp() {
        return timestamp;
    }

}
