package com.canteen.model;

public class MenuItem {
    private int id;
    private String name;
    private double price;
    private int stock;
      // New field

    // Updated constructor to include category
    public MenuItem(int id, String name, double price, int stock) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;

    }

    // Getters and setters
    public int getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    // New getters and se

    public void setName(String name) {
        this.name = name;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    @Override
    public String toString() {
        return name + " - ₹" + price + " (" + stock + " left)" ;
    }
}
