package com.example.wheretogobackend.mysql.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;

import java.time.LocalDateTime;

/** Хранит отметку о прохождении маршрута пользователем и время её создания. */
@Getter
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

}