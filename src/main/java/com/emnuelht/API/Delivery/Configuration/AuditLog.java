package com.emnuelht.API.Delivery.Configuration;

public class AuditLog {
    private final String userId;
    private final String action; // Ex: "TRANSACTION", "ERROR", "CONSULTA"
    private final String description;
    private final String details; // Pode ser JSON ou texto livre
    private final String status; // Ex: "SUCCESS", "FAILED"

    public AuditLog(String userId, String action, String description, String details, String status) {
        this.userId = userId;
        this.action = action;
        this.description = description;
        this.details = details;
        this.status = status;
    }

    // Getters e Setters
    @Override
    public String toString() {
        return String.format("User: %s | Action: %s | Status: %s | Desc: %s | Details: %s",
                userId, action, status, description, details);
    }
}
