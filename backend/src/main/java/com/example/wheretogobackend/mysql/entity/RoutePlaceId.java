package com.example.wheretogobackend.mysql.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;


@Embeddable
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@EqualsAndHashCode
public class RoutePlaceId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "id_route")
    private Integer idRoute;

    @Column(name = "id_custom_place")
    private Long idCustomPlace;
}
