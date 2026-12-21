package com.example.wheretogobackend.controller;


import com.example.wheretogobackend.service.CompletedRouteService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/completed-routes")
public class CompletedRouteController {

    private final CompletedRouteService service;

    public CompletedRouteController(
            CompletedRouteService service
    ) {
        this.service = service;
    }

    /**
     * Отметить маршрут пройденным.
     */
    @PutMapping("/{idRoute}")
    public ResponseEntity<Void> completeRoute(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Integer idRoute
    ) {
        Long userId = Long.valueOf(jwt.getSubject());
        service.completeRoute(userId, idRoute);

        return ResponseEntity.noContent().build();
    }

    /**
     * Отменить прохождение маршрута.
     */
    @DeleteMapping("/{idRoute}")
    public ResponseEntity<Void> uncompleteRoute(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Integer idRoute
    ) {
        Long userId = Long.valueOf(jwt.getSubject());
        service.uncompleteRoute(userId, idRoute);

        return ResponseEntity.noContent().build();
    }

    /**
     * Проверить прохождение маршрута.
     */
    @GetMapping("/{idRoute}")
    public ResponseEntity<Boolean> isCompleted(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Integer idRoute
    ) {
        Long userId = Long.valueOf(jwt.getSubject());
        return ResponseEntity.ok(
                service.isCompleted(userId, idRoute)
        );
    }

    /**
     * Получить все ID пройденных маршрутов.
     */
    @GetMapping
    public ResponseEntity<List<Integer>> getCompletedRoutes(
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long userId = Long.valueOf(jwt.getSubject());
        return ResponseEntity.ok(
                service.getCompletedRouteIds(userId)
        );
    }

    /**
     * Получить количество пройденных маршрутов.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> getCompletedRoutesCount(
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long userId = Long.valueOf(jwt.getSubject());
        return ResponseEntity.ok(
                service.getCompletedRoutesCount(userId)
        );
    }
}
