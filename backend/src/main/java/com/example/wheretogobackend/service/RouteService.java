package com.example.wheretogobackend.service;

import com.example.wheretogobackend.dto.RouteCreateRequest;
import com.example.wheretogobackend.dto.RoutePlaceDto;
import com.example.wheretogobackend.dto.RouteResponse;
import com.example.wheretogobackend.dto.RouteUpdateRequest;
import com.example.wheretogobackend.mysql.entity.RouteEntity;
import com.example.wheretogobackend.mysql.repository.RoutePlaceRepository;
import com.example.wheretogobackend.mysql.repository.RouteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;


import java.util.List;


/** Управляет маршрутами и проверяет права на просмотр и изменение. */
@Service
@RequiredArgsConstructor
public class RouteService {

    private final RouteRepository routeRepository;
    private final RoutePlaceRepository routePlaceRepository;
    private final RoutePlaceService routePlaceService;

    @Transactional
    public RouteResponse create(Long userId, RouteCreateRequest req) {
        RouteEntity route = new RouteEntity();
        route.setIdUser(userId);
        route.setName(req.name());
        route.setDescription(req.description());
        route.setPublicRoute(Boolean.TRUE.equals(req.publicRoute()));
        // Сначала получаем идентификатор маршрута, чтобы связать с ним остановки.
        route = routeRepository.save(route);

        if (req.placeIds() != null) {
            routePlaceService.addAll(route.getIdRoute(), req.placeIds());
        }
        return toResponse(route);
    }

    @Transactional(readOnly = true)
    public List<RouteResponse> getMyRoutes(Long userId) {
        return routeRepository.findByIdUser(userId).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<RouteResponse> getPublicRoutes() {
        return routeRepository.findByPublicRouteTrue().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public RouteResponse getById(Long userId, Integer idRoute) {
        RouteEntity route = findRoute(idRoute);
        // Для просмотра закрытого маршрута требуется совпадение с владельцем.
        if (!route.getPublicRoute() && !route.getIdUser().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Нет доступа к маршруту");
        }
        return toResponse(route);
    }

    @Transactional
    public RouteResponse update(Long userId, Integer idRoute, RouteUpdateRequest req) {
        RouteEntity route = findOwnedRoute(userId, idRoute);
        route.setName(req.name());
        route.setDescription(req.description());
        route.setPublicRoute(Boolean.TRUE.equals(req.publicRoute()));
        return toResponse(routeRepository.save(route));
    }

    @Transactional
    public void delete(Long userId, Integer idRoute) {
        routeRepository.delete(findOwnedRoute(userId, idRoute));
    }

    /** Проверяет право владельца на изменение или удаление даже для публичного маршрута. */
    public RouteEntity findOwnedRoute(Long userId, Integer idRoute) {
        RouteEntity route = findRoute(idRoute);
        if (!route.getIdUser().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Это не ваш маршрут");
        }
        return route;
    }

    public RouteResponse toResponse(RouteEntity r) {
        // Порядок остановок берём из сохранённых позиций, а не из идентификаторов мест.
        List<RoutePlaceDto> places = routePlaceRepository
                .findByIdIdRouteOrderByPositionAsc(r.getIdRoute()).stream()
                .map(p -> new RoutePlaceDto(p.getId().getIdCustomPlace(), p.getPosition()))
                .toList();
        return new RouteResponse(r.getIdRoute(), r.getName(), r.getDescription(),
                Boolean.TRUE.equals(r.getPublicRoute()), places);
    }

    private RouteEntity findRoute(Integer idRoute) {
        return routeRepository.findById(idRoute)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Маршрут не найден"));
    }
}
