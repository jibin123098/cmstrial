package com.canteen.model;

public class OrderItem {
    private int id;
    private int menuItemId;
    private String menuItemName;
    private int quantity;
    private double price;
    public OrderItem(int menuItemId, String menuItemName, int qty, double price){
        this.menuItemId = menuItemId; this.menuItemName = menuItemName; this.quantity = qty; this.price = price;
    }
    public int getMenuItemId(){ return menuItemId; }
    public int getQuantity(){ return quantity; }
    public double getPrice(){ return price; }
    public String getMenuItemName(){ return menuItemName; }
}
