package com.example.wheretogobackend.dto;

import java.util.List;

/** Возвращает свойства маршрута и остановки в порядке прохождения. */
public record RouteResponse(
        Integer idRoute,
        String name,
        String description,
        boolean publicRoute,
        List<RoutePlaceDto> places
) {}
