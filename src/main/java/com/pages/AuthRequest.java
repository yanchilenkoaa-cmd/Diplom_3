package com.pages;

public class AuthRequest {
    private String email;
    private String password;
    private String name;

    public AuthRequest(String email, String password) {
        this.email = email;
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }
    String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}

