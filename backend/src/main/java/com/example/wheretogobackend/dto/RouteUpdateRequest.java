package com.example.wheretogobackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Изменяет название, описание и видимость маршрута, сохраняя состав остановок. */
public record RouteUpdateRequest(
        @NotBlank @Size(max = 100) String name,
        String description,
        Boolean publicRoute
) {}
