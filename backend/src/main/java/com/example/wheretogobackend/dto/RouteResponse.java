package com.example.wheretogobackend.dto;

import java.util.List;

public record RouteResponse(
        Integer idRoute,
        String name,
        String description,
        boolean publicRoute,
        List<RoutePlaceDto> places
) {}
