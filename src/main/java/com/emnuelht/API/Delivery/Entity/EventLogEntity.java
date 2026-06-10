package com.emnuelht.API.Delivery.Entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;

@Entity
@Table(name = "event_log")
public class EventLogEntity {
    @Id
    @GeneratedValue
    @UuidGenerator
    private String id;

    private String eventType; // INFO, ERROR, WARN, SYSTEM, BUSINESS, etc
    private String source;    // Ex: "OrderService", "Scheduler", etc
    private String message;

    @Column(columnDefinition = "TEXT")
    private String details;

    private String userId;

    @CreationTimestamp
    private LocalDateTime createdAt;

    // Getters e setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
