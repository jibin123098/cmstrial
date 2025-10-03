package com.canteen.model;

public class Staff extends User {
    public Staff(int id, String name, String username) {
        super(id, name, username, "STAFF");
    }

    @Override
    public String getHomeDescription() {
        return "Staff: " + name;
    }
}

