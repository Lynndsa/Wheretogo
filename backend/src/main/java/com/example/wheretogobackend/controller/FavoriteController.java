package com.example.wheretogobackend.controller;

import com.example.wheretogobackend.service.FavoriteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    private final FavoriteService service;

    // Конструктор для внедрения зависимости FavoriteService
    public FavoriteController(FavoriteService service) {
        this.service = service;
    }

    // Получение списка ID пользовательских мест, добавленных в избранное
    @GetMapping("/{userId}")
    public List<Long> getFavorites(

            // Получаем ID пользователя
            @PathVariable Long userId) {

        // Получение списка избранного у пользоветеля с текущим ID
        return service.getFavoriteCustomPlaceIds(userId);
    }

    // Добавление пользовательского места в избранное
    @PostMapping("/{userId}/{customPlaceId}")
    public ResponseEntity<Void> add(

            // Получаем ID пользователя
            @PathVariable Long userId,

            // Получаем ID места, которое необходимо добавить в избранное
            @PathVariable Long customPlaceId) {

        // Добавления места в избранное
        service.add(userId, customPlaceId);
        return ResponseEntity.ok().build();
    }

    // Удаление пользовательского места из избранного
    @DeleteMapping("/{userId}/{customPlaceId}")
    public ResponseEntity<Void> remove(

            // Получаем ID пользователя из адреса запроса
            @PathVariable Long userId,

            // Получаем ID места, которое необходимо удалить из избранного
            @PathVariable Long customPlaceId) {

        // Удаление места из избранного
        service.remove(userId, customPlaceId);
        return ResponseEntity.ok().build();
    }
}