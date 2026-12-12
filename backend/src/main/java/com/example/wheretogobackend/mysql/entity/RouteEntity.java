package com.example.wheretogobackend.mysql.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Хранит владельца, описание и видимость маршрута. Остановки хранятся отдельно в route_places. */
@Entity
@Table(name = "routes")
@Getter
@Setter
@NoArgsConstructor
public class RouteEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_route")
    private Integer idRoute;

    @Column(name = "id_user", nullable = false)
    private Long idUser;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "is_public", nullable = false)
    private Boolean publicRoute = false;

    @Column(columnDefinition = "TEXT")
    private String description;
}
