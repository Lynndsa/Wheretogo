package com.example.wheretogobackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RouteUpdateRequest(
        @NotBlank @Size(max = 100) String name,
        String description,
        Boolean publicRoute
) {}
