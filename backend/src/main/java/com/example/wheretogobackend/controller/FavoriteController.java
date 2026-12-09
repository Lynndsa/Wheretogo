
package com.example.wheretogobackend.controller;

import com.example.wheretogobackend.service.FavoriteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    private final FavoriteService service;

    public FavoriteController(FavoriteService service) {
        this.service = service;
    }

    @GetMapping("/{userId}")
    public List<Long> getFavorites(@PathVariable Long userId) {
        return service.getFavoriteCustomPlaceIds(userId);
    }

    @PostMapping("/{userId}/{customPlaceId}")
    public ResponseEntity<Void> add(
            @PathVariable Long userId,
            @PathVariable Long customPlaceId) {

        service.add(userId, customPlaceId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{userId}/{customPlaceId}")
    public ResponseEntity<Void> remove(
            @PathVariable Long userId,
            @PathVariable Long customPlaceId) {

        service.remove(userId, customPlaceId);
        return ResponseEntity.ok().build();
    }
}
