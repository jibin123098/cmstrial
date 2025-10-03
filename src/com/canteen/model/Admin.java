package com.canteen.model;

public class Admin extends User {
    public Admin(int id, String name, String username) {
        super(id, name, username, "ADMIN");
    }

    @Override
    public String getHomeDescription() {
        return "Admin: " + name;
    }
}
