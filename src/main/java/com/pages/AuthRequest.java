package com.pages;

public class AuthRequest {
    private String email;
    private String password;
    private String name;

    // Конструктор для входа (логин/пароль)
    public AuthRequest(String email, String password) {
        this.email = email;
        this.password = password;
    }

    // Конструктор для регистрации (все поля)
    public AuthRequest(String email, String password, String name) {
        this.email = email;
        this.password = password;
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
