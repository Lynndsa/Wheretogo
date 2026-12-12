package com.example.wheretogobackend.mysql.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;


/** Ключ из идентификаторов маршрута и места исключает повтор одного места в маршруте. */
@Embeddable
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@EqualsAndHashCode
public class RoutePlaceId implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Column(name = "id_route")
    private Integer idRoute;

    @Column(name = "id_custom_place")
    private Long idCustomPlace;
}
