package com.canteen.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Order {
    private int id;
    private int userId;
    private List<OrderItem> items = new ArrayList<>();
    private double total;
    private String status;
    private LocalDateTime createdAt;

    public Order(int id, int userId, String status) {
        this.id = id; this.userId = userId; this.status = status;
    }
    public void addItem(OrderItem it){ items.add(it); recalc(); }
    private void recalc(){
        total = items.stream().mapToDouble(i -> i.getPrice() * i.getQuantity()).sum();
    }
    public double getTotal(){ return total; }
    public List<OrderItem> getItems(){ return items; }
    public int getUserId(){ return userId; }
    public String getStatus(){ return status; }
    public void setStatus(String s){ status = s; }
    public int getId(){ return id; }
}
