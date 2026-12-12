package com.example.wheretogobackend.dto;

/** Позиция задаёт номер остановки в маршруте. Нумерация начинается с единицы. */
public record RoutePlaceDto(Long idCustomPlace, Integer position) {}
