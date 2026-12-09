package com.example.wheretogobackend.controller;

import com.example.wheretogobackend.dto.RouteCreateRequest;
import com.example.wheretogobackend.dto.RouteResponse;
import com.example.wheretogobackend.dto.RouteUpdateRequest;
import com.example.wheretogobackend.service.RouteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/routes")
@RequiredArgsConstructor
public class RouteController {

    private final RouteService routeService;

    @PostMapping
    public RouteResponse create(@RequestParam Long userId, @Valid @RequestBody RouteCreateRequest req) {
        return routeService.create(userId, req);
    }

    @GetMapping("/my")
    public List<RouteResponse> my(@RequestParam Long userId) {
        return routeService.getMyRoutes(userId);
    }

    @GetMapping("/public")
    public List<RouteResponse> publicRoutes() {
        return routeService.getPublicRoutes();
    }

    @GetMapping("/{idRoute}")
    public RouteResponse get(@RequestParam Long userId, @PathVariable Integer idRoute) {
        return routeService.getById(userId, idRoute);
    }

    @PutMapping("/{idRoute}")
    public RouteResponse update(@RequestParam Long userId, @PathVariable Integer idRoute,
                                @Valid @RequestBody RouteUpdateRequest req) {
        return routeService.update(userId, idRoute, req);
    }

    @DeleteMapping("/{idRoute}")
    public ResponseEntity<Void> delete(@RequestParam Long userId, @PathVariable Integer idRoute) {
        routeService.delete(userId, idRoute);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{idRoute}/places/{idCustomPlace}")
    public RouteResponse addPlace(@RequestParam Long userId, @PathVariable Integer idRoute,
                                  @PathVariable Long idCustomPlace) {
        return routeService.addPlace(userId, idRoute, idCustomPlace);
    }

    @DeleteMapping("/{idRoute}/places/{idCustomPlace}")
    public RouteResponse removePlace(@RequestParam Long userId, @PathVariable Integer idRoute,
                                     @PathVariable Long idCustomPlace) {
        return routeService.removePlace(userId, idRoute, idCustomPlace);
    }

    @PutMapping("/{idRoute}/places/order")
    public RouteResponse reorder(@RequestParam Long userId, @PathVariable Integer idRoute,
                                 @RequestBody List<Long> orderedPlaceIds) {
        return routeService.reorder(userId, idRoute, orderedPlaceIds);
    }
}