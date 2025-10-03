package com.canteen.model;

public abstract class User {
    protected int id;
    protected String name;
    protected String username;
    protected String role;

    public User(int id, String name, String username, String role) {
        this.id = id;
        this.name = name;
        this.username = username;
        this.role = role;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getUsername() { return username; }
    public String getRole() { return role; }

    public abstract String getHomeDescription();
}
