package com.example.wheretogobackend.mysql.entity;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;

//Класс для таблицы
@Getter
@Entity
@Table(name = "favorites")
public class Favorite {

    //Составной первичный ключ, поэтому используется отдельный класс для этого
    @EmbeddedId
    private FavoriteId id;

    public Favorite(FavoriteId id) { this.id = id; }

    public Favorite() {
    }
}
