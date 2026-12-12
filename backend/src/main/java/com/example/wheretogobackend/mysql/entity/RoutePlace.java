package com.example.wheretogobackend.mysql.entity;


import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Связывает маршрут с местом. При перестановке меняется позиция, а составной ключ сохраняется. */
@Entity
@Table(name = "route_places")
@Getter
@Setter
@NoArgsConstructor
public class RoutePlace {

   @EmbeddedId
   private RoutePlaceId id;

    @Column(nullable = false)
    private Integer position;

    public RoutePlace(Integer idRoute, Long idCustomPlace, Integer position) {
        this.id = new RoutePlaceId(idRoute, idCustomPlace);
        this.position = position;
    }
}
