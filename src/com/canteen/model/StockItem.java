package com.canteen.model;

public class StockItem {
    private int id;
    private String name;
    private int quantity;

    public StockItem(int id, String name, int quantity) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getQuantity() { return quantity; }

    @Override
    public String toString() {
        return name + " - Qty: " + quantity;
    }
}
