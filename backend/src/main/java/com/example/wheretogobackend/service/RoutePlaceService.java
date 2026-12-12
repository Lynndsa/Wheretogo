package com.example.wheretogobackend.service;


import com.example.wheretogobackend.mysql.entity.RouteEntity;
import com.example.wheretogobackend.mysql.entity.RoutePlace;
import com.example.wheretogobackend.mysql.entity.RoutePlaceId;
import com.example.wheretogobackend.mysql.repository.RoutePlaceRepository;
import com.example.wheretogobackend.mysql.repository.RouteRepository;
import com.example.wheretogobackend.mysql.repository.CustomPlaceRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import lombok.RequiredArgsConstructor;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Управляет составом маршрута и поддерживает последовательную нумерацию остановок. */
@Service
@RequiredArgsConstructor
public class RoutePlaceService {

    private final RouteRepository routeRepository;
    private final RoutePlaceRepository routePlaceRepository;
    private final CustomPlaceRepository customPlaceRepository;

    @Transactional
    public void addAll(Integer idRoute, List<Long> placeIds) {
        int pos = 1;
        for (Long placeId : placeIds) {
            checkPlaceExists(placeId);
            routePlaceRepository.save(new RoutePlace(idRoute, placeId, pos++));
        }
    }

    @Transactional
    public void addPlace(Long userId, Integer idRoute, Long idCustomPlace) {
        checkOwner(userId, idRoute);
        checkPlaceExists(idCustomPlace);
        if (routePlaceRepository.existsById(new RoutePlaceId(idRoute, idCustomPlace))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Место уже есть в маршруте");
        }
        // Новое место добавляем в конец маршрута.
        int next = routePlaceRepository.findMaxPosition(idRoute) + 1;
        routePlaceRepository.save(new RoutePlace(idRoute, idCustomPlace, next));
    }

    @Transactional
    public void removePlace(Long userId, Integer idRoute, Long idCustomPlace) {
        checkOwner(userId, idRoute);
        routePlaceRepository.deleteById(new RoutePlaceId(idRoute, idCustomPlace));
        List<RoutePlace> places = routePlaceRepository.findByIdIdRouteOrderByPositionAsc(idRoute);
        int pos = 1;
        // После удаления сдвигаем оставшиеся позиции, чтобы в нумерации не было пропусков.
        for (RoutePlace p : places) {
            p.setPosition(pos++);
        }
        routePlaceRepository.saveAll(places);
    }

    @Transactional
    public void reorder(Long userId, Integer idRoute, List<Long> orderedPlaceIds) {
        checkOwner(userId, idRoute);
        List<RoutePlace> places = routePlaceRepository.findByIdIdRouteOrderByPositionAsc(idRoute);

        // При перестановке состав мест должен сохраниться. Проверка длины исключает лишние повторы.
        Set<Long> current = places.stream()
                .map(p -> p.getId().getIdCustomPlace())
                .collect(Collectors.toSet());
        if (!current.equals(new HashSet<>(orderedPlaceIds)) || orderedPlaceIds.size() != places.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Список мест не совпадает с маршрутом");
        }
        Map<Long, RoutePlace> byId = places.stream()
                .collect(Collectors.toMap(p -> p.getId().getIdCustomPlace(), p -> p));
        int pos = 1;
        for (Long id : orderedPlaceIds) {
            byId.get(id).setPosition(pos++);
        }
        routePlaceRepository.saveAll(places);
    }

    private void checkOwner(Long userId, Integer idRoute) {
        RouteEntity route = routeRepository.findById(idRoute)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Маршрут не найден"));
        if (!route.getIdUser().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Это не ваш маршрут");
        }
    }

    private void checkPlaceExists(Long idCustomPlace) {
        if (!customPlaceRepository.existsById(idCustomPlace)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Место " + idCustomPlace + " не найдено");
        }
    }
}
