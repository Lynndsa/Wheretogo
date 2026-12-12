package com.example.wheretogobackend.mysql.repository;

import com.example.wheretogobackend.mysql.entity.RouteEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Разделяет выборку маршрутов конкретного владельца и общедоступных маршрутов. */
public interface RouteRepository extends JpaRepository<RouteEntity, Integer> {
    List<RouteEntity> findByIdUser(Long idUser);
    List<RouteEntity> findByPublicRouteTrue();
}
