package com.example.wheretogobackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record RouteCreateRequest(
        @NotBlank @Size(max = 100) String name,
        String description,
        Boolean publicRoute,
        List<Long> placeIds          // id из custom_places, порядок = порядок в маршруте
) {}

