
package com.example.wheretogobackend.mysql.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
// Класс для создания составного первичного ключа сущности Favorite
// @Embeddable позволяет встраивать данный класс в другую JPA-сущность
@Getter
@NoArgsConstructor
@SuppressWarnings("PMD.ImmutableField")
public class FavoriteId implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Column(name = "id_user")
    private Long idUser;

    @Column(name = "id_custom_place")
    private Long idCustomPlace;

    public FavoriteId(Long idUser, Long idCustomPlace) {
        this.idUser = idUser;
        this.idCustomPlace = idCustomPlace;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FavoriteId that)) return false;

        return Objects.equals(idUser, that.idUser)
                && Objects.equals(idCustomPlace, that.idCustomPlace);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idUser, idCustomPlace);
    }
}
