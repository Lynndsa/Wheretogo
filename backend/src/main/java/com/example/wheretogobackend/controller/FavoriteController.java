package com.example.wheretogobackend.controller;

import com.example.wheretogobackend.service.FavoriteService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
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
    @GetMapping
    public List<Long> getFavorites(
            // Получаем JWT токен
            @AuthenticationPrincipal Jwt jwt) {

        Long userId = Long.valueOf(jwt.getSubject());
        // Получение списка избранного у пользоветеля с текущим ID
        return service.getFavoriteCustomPlaceIds(userId);
    }

    // Добавление пользовательского места в избранное
    @PostMapping("/{customPlaceId}")
    public ResponseEntity<Void> add(

            @AuthenticationPrincipal Jwt jwt,

            // Получаем ID места, которое необходимо добавить в избранное
            @PathVariable Long customPlaceId) {

        Long userId = Long.valueOf(jwt.getSubject());

        // Добавления места в избранное
        service.add(userId, customPlaceId);
        return ResponseEntity.ok().build();
    }

    // Удаление пользовательского места из избранного
    @DeleteMapping("/{customPlaceId}")
    public ResponseEntity<Void> remove(

            @AuthenticationPrincipal Jwt jwt,

            // Получаем ID места, которое необходимо удалить из избранного
            @PathVariable Long customPlaceId) {

        Long userId = Long.valueOf(jwt.getSubject());

        // Удаление места из избранного
        service.remove(userId, customPlaceId);
        return ResponseEntity.ok().build();
    }
}