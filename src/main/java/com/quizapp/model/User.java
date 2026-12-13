package com.quizapp.model;

public abstract class User {
    private final String name;

    protected User(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name cannot be empty.");
        this.name = name.trim();
    }

    public String getName() { return name; }
    public abstract String getRole();
}
