package com.jobfit_ai_backend.corejava.model;

import java.time.LocalDateTime;

public class BaseEntity {

    private static int nextId = 1;

    private final int id;
    private final LocalDateTime createdAt;

    public BaseEntity() {
        this.id = nextId++;
        this.createdAt = LocalDateTime.now();
    }

    public int getId() {
        return id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}