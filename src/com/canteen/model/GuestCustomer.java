package com.canteen.model;

public class GuestCustomer extends User {
    public GuestCustomer(int id) {
        super(id, "Guest", "guest", "CUSTOMER");
    }
    public GuestCustomer() {
        super(0, "Guest", "guest", "CUSTOMER");
    }
    @Override
    public String getHomeDescription() {
        return "Welcome, guest! Browse the menu and place orders.";
    }
}
