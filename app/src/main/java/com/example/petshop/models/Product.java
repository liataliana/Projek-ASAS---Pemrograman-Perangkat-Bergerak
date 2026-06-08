package com.example.petshop.models;

public class Product {
    private int id;
    private String name;
    private int price;
    private String category;
    private String description;
    private String image;

    public Product(int id, String name, int price, String category, String description, String image) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.category = category;
        this.description = description;
        this.image = image;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getPrice() { return price; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public String getImage() { return image; }
}