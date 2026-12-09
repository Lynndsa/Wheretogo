package com.example.wheretogobackend.service;

import com.example.wheretogobackend.dto.RouteCreateRequest;
import com.example.wheretogobackend.dto.RoutePlaceDto;
import com.example.wheretogobackend.dto.RouteResponse;
import com.example.wheretogobackend.dto.RouteUpdateRequest;
import com.example.wheretogobackend.mysql.entity.RouteEntity;
import com.example.wheretogobackend.mysql.entity.RoutePlace;
import com.example.wheretogobackend.mysql.entity.RoutePlaceId;
import com.example.wheretogobackend.mysql.repository.CustomPlaceRepository;
import com.example.wheretogobackend.mysql.repository.RoutePlaceRepository;
import com.example.wheretogobackend.mysql.repository.RouteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RouteService {

    private final RouteRepository routeRepository;
    private final RoutePlaceRepository routePlaceRepository;
    private final CustomPlaceRepository customPlaceRepository; // ваш репозиторий custom_places

    @Transactional
    public RouteResponse create(Long userId, RouteCreateRequest req) {
        RouteEntity route = new RouteEntity();
        route.setIdUser(userId);
        route.setName(req.name());
        route.setDescription(req.description());
        route.setPublicRoute(Boolean.TRUE.equals(req.publicRoute()));
        route = routeRepository.save(route);          // сначала сохраняем, получаем id

        if (req.placeIds() != null) {
            int pos = 1;
            for (Long placeId : req.placeIds()) {
                checkPlaceExists(placeId);
                routePlaceRepository.save(new RoutePlace(route.getIdRoute(), placeId, pos++));
            }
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
        RouteEntity route = findOwnedRoute(userId, idRoute);
        routeRepository.delete(route);                // места удалятся каскадом в БД
    }

    @Transactional
    public RouteResponse addPlace(Long userId, Integer idRoute, Long idCustomPlace) {
        RouteEntity route = findOwnedRoute(userId, idRoute);
        checkPlaceExists(idCustomPlace);
        if (routePlaceRepository.existsById(new RoutePlaceId(idRoute, idCustomPlace))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Место уже есть в маршруте");
        }
        int next = routePlaceRepository.findMaxPosition(idRoute) + 1;
        routePlaceRepository.save(new RoutePlace(idRoute, idCustomPlace, next));
        return toResponse(route);
    }

    @Transactional
    public RouteResponse removePlace(Long userId, Integer idRoute, Long idCustomPlace) {
        RouteEntity route = findOwnedRoute(userId, idRoute);
        routePlaceRepository.deleteById(new RoutePlaceId(idRoute, idCustomPlace));
        // перенумеруем позиции, чтобы не было дыр
        List<RoutePlace> places = routePlaceRepository.findByIdIdRouteOrderByPositionAsc(idRoute);
        int pos = 1;
        for (RoutePlace p : places) p.setPosition(pos++);
        routePlaceRepository.saveAll(places);
        return toResponse(route);
    }

    /** Новый порядок: список id мест в нужной последовательности */
    @Transactional
    public RouteResponse reorder(Long userId, Integer idRoute, List<Long> orderedPlaceIds) {
        RouteEntity route = findOwnedRoute(userId, idRoute);
        List<RoutePlace> places = routePlaceRepository.findByIdIdRouteOrderByPositionAsc(idRoute);

        Set<Long> current = places.stream().map(p -> p.getId().getIdCustomPlace()).collect(Collectors.toSet());
        if (!current.equals(new HashSet<>(orderedPlaceIds)) || orderedPlaceIds.size() != places.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Список мест не совпадает с маршрутом");
        }
        Map<Long, RoutePlace> byId = places.stream()
                .collect(Collectors.toMap(p -> p.getId().getIdCustomPlace(), p -> p));
        int pos = 1;
        for (Long id : orderedPlaceIds) byId.get(id).setPosition(pos++);
        routePlaceRepository.saveAll(places);
        return toResponse(route);
    }

    // ---------- helpers ----------

    private RouteEntity findRoute(Integer idRoute) {
        return routeRepository.findById(idRoute)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Маршрут не найден"));
    }

    private RouteEntity findOwnedRoute(Long userId, Integer idRoute) {
        RouteEntity route = findRoute(idRoute);
        if (!route.getIdUser().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Это не ваш маршрут");
        }
        return route;
    }

    private void checkPlaceExists(Long idCustomPlace) {
        if (!customPlaceRepository.existsById(idCustomPlace)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Место " + idCustomPlace + " не найдено");
        }
    }

    private RouteResponse toResponse(RouteEntity r) {
        List<RoutePlaceDto> places = routePlaceRepository
                .findByIdIdRouteOrderByPositionAsc(r.getIdRoute()).stream()
                .map(p -> new RoutePlaceDto(p.getId().getIdCustomPlace(), p.getPosition()))
                .toList();
        return new RouteResponse(r.getIdRoute(), r.getName(), r.getDescription(),
                Boolean.TRUE.equals(r.getPublicRoute()), places);
    }
}
