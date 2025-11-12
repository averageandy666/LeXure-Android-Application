package com.example.lexurefrontend;

public class Friend {
    private final int ID;
    private final String fullname;
    private final String role;

    public Friend(int ID, String fullname, String role) {
        this.ID = ID;
        this.fullname = fullname;
        this.role = role;
    }

    public int getID() { return this.ID; }
    public String getFullname() { return this.fullname; }
    public String getRole() { return this.role; }
}
