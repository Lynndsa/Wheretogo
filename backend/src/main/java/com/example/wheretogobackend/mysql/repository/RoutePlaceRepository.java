package com.example.wheretogobackend.mysql.repository;

import com.example.wheretogobackend.mysql.entity.RoutePlace;
import com.example.wheretogobackend.mysql.entity.RoutePlaceId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/** Читает остановки по порядку и определяет последнюю позицию для добавления места. */
public interface RoutePlaceRepository extends JpaRepository<RoutePlace, RoutePlaceId> {

    List<RoutePlace> findByIdIdRouteOrderByPositionAsc(Integer idRoute);

    @Modifying
    @Query("delete from RoutePlace rp where rp.id.idRoute = :idRoute")
    void deleteAllByRoute(@Param("idRoute") Integer idRoute);

    @Query("select coalesce(max(rp.position), 0) from RoutePlace rp where rp.id.idRoute = :idRoute")
    int findMaxPosition(@Param("idRoute") Integer idRoute);
}
