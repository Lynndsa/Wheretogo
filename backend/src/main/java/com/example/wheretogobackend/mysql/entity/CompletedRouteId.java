package com.example.wheretogobackend.mysql.entity;


import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

/** Пара идентификаторов пользователя и маршрута определяет единственную отметку о прохождении. */
@Getter
@Embeddable
public class CompletedRouteId implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Column(name = "id_user")
    private Long idUser;

    @Column(name = "id_route")
    private Integer idRoute;

    public CompletedRouteId() {
    }

    public CompletedRouteId(Long idUser, Integer idRoute) {
        this.idUser = idUser;
        this.idRoute = idRoute;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CompletedRouteId that)) return false;

        return Objects.equals(idUser, that.idUser)
                && Objects.equals(idRoute, that.idRoute);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idUser, idRoute);
    }
}
