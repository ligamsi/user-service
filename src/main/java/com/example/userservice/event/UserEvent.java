package com.example.userservice.event;

public record UserEvent(
        String email,
        Operation operation
) {
    public enum Operation {
        CREATED,
        DELETED
    }
}