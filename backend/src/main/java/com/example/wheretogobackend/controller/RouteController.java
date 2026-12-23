package com.example.wheretogobackend.controller;

import com.example.wheretogobackend.dto.RouteCreateRequest;
import com.example.wheretogobackend.dto.RouteResponse;
import com.example.wheretogobackend.dto.RouteUpdateRequest;
import com.example.wheretogobackend.service.RoutePlaceService;
import com.example.wheretogobackend.service.RouteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Обрабатывает запросы к маршрутам и их остановкам. Порядок мест изменяется отдельным запросом. */
@RestController
@RequestMapping("/api/routes")
@RequiredArgsConstructor
public class RouteController {

    private final RouteService routeService;
    private final RoutePlaceService routePlaceService;

    @PostMapping
    public RouteResponse create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody RouteCreateRequest req) {
        Long userId = Long.valueOf(jwt.getSubject());
        return routeService.create(userId, req);
    }

    @GetMapping("/my")
    public List<RouteResponse> my(@AuthenticationPrincipal Jwt jwt) {
        Long userId = Long.valueOf(jwt.getSubject());
        return routeService.getMyRoutes(userId);
    }

    @GetMapping("/public")
    public List<RouteResponse> publicRoutes() {
        return routeService.getPublicRoutes();
    }

    @GetMapping("/{idRoute}")
    public RouteResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable Integer idRoute) {
        Long userId = Long.valueOf(jwt.getSubject());
        return routeService.getById(userId, idRoute);
    }

    @PutMapping("/{idRoute}")
    public RouteResponse update(@AuthenticationPrincipal Jwt jwt, @PathVariable Integer idRoute,
                                @Valid @RequestBody RouteUpdateRequest req) {
        Long userId = Long.valueOf(jwt.getSubject());
        return routeService.update(userId, idRoute, req);
    }

    @DeleteMapping("/{idRoute}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal Jwt jwt, @PathVariable Integer idRoute) {
        Long userId = Long.valueOf(jwt.getSubject());
        routeService.delete(userId, idRoute);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{idRoute}/places/{idCustomPlace}")
    public RouteResponse addPlace(@AuthenticationPrincipal Jwt jwt, @PathVariable Integer idRoute,
                                  @PathVariable Long idCustomPlace) {
        Long userId = Long.valueOf(jwt.getSubject());
        routePlaceService.addPlace(userId, idRoute, idCustomPlace);
        return routeService.getById(userId, idRoute);
    }

    @DeleteMapping("/{idRoute}/places/{idCustomPlace}")
    public RouteResponse removePlace(@AuthenticationPrincipal Jwt jwt, @PathVariable Integer idRoute,
                                     @PathVariable Long idCustomPlace) {
        Long userId = Long.valueOf(jwt.getSubject());
        routePlaceService.removePlace(userId, idRoute, idCustomPlace);
        return routeService.getById(userId, idRoute);
    }

    @PutMapping("/{idRoute}/places/order")
    public RouteResponse reorder(@AuthenticationPrincipal Jwt jwt, @PathVariable Integer idRoute,
                                 @RequestBody List<Long> orderedPlaceIds) {
        Long userId = Long.valueOf(jwt.getSubject());
        routePlaceService.reorder(userId, idRoute, orderedPlaceIds);
        return routeService.getById(userId, idRoute);
    }
}
