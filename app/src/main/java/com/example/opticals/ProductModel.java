package com.example.opticals;
import java.io.Serializable;

public class ProductModel implements Serializable{
    private String name;
    private int price;
    private String imageUrl;
    private String category;
    private String description;
    private double rating;
    private String brand;

    public ProductModel() {} // Required for Firestore

    public ProductModel(String name, int price, String imageUrl, String category,String description, double rating, String brand) {
        this.name = name;
        this.price = price;
        this.imageUrl = imageUrl;
        this.category = category;
        this.description = description;
        this.rating = rating;
        this.brand = brand;
    }

    public String getName() { return name; }
    public int getPrice() { return price; }
    public String getImageUrl() { return imageUrl; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public double getRating() { return rating; }
    public String getBrand() { return brand; }
}
