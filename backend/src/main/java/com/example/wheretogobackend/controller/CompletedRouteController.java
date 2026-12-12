package com.example.wheretogobackend.controller;


import com.example.wheretogobackend.service.CompletedRouteService;
import org.springframework.http.ResponseEntity;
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
            @RequestParam Long idUser,
            @PathVariable Integer idRoute
    ) {
        service.completeRoute(idUser, idRoute);

        return ResponseEntity.noContent().build();
    }

    /**
     * Отменить прохождение маршрута.
     */
    @DeleteMapping("/{idRoute}")
    public ResponseEntity<Void> uncompleteRoute(
            @RequestParam Long idUser,
            @PathVariable Integer idRoute
    ) {
        service.uncompleteRoute(idUser, idRoute);

        return ResponseEntity.noContent().build();
    }

    /**
     * Проверить прохождение маршрута.
     */
    @GetMapping("/{idRoute}")
    public ResponseEntity<Boolean> isCompleted(
            @RequestParam Long idUser,
            @PathVariable Integer idRoute
    ) {
        return ResponseEntity.ok(
                service.isCompleted(idUser, idRoute)
        );
    }

    /**
     * Получить все ID пройденных маршрутов.
     */
    @GetMapping
    public ResponseEntity<List<Integer>> getCompletedRoutes(
            @RequestParam Long idUser
    ) {
        return ResponseEntity.ok(
                service.getCompletedRouteIds(idUser)
        );
    }

    /**
     * Получить количество пройденных маршрутов.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> getCompletedRoutesCount(
            @RequestParam Long idUser
    ) {
        return ResponseEntity.ok(
                service.getCompletedRoutesCount(idUser)
        );
    }
}
