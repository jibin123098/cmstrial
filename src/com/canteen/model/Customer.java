package com.canteen.model;

public class Customer extends User {
    public Customer(int id, String name, String username) {
        super(id, name, username, "CUSTOMER");
    }

    @Override
    public String getHomeDescription() {
        return "Customer: " + name;
    }
}
