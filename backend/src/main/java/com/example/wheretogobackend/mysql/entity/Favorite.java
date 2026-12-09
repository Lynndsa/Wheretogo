package com.example.wheretogobackend.mysql.entity;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;

@Getter
@Entity
@Table(name = "favorites")
public class Favorite {

    @EmbeddedId
    private FavoriteId id;

    public Favorite(FavoriteId id) { this.id = id; }

    public Favorite() {
    }
}
