package com.example.wheretogobackend.mysql.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "completed_routes")
public class CompletedRoute {

    @EmbeddedId
    private CompletedRouteId id;

    @Column(name = "completed_at", nullable = false)
    private LocalDateTime completedAt;

    public CompletedRoute() {
    }

    public CompletedRoute(CompletedRouteId id) {
        this.id = id;
        this.completedAt = LocalDateTime.now();
    }

    public CompletedRouteId getId() {
        return id;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }
}