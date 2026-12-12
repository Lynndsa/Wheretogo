package com.example.wheretogobackend.mysql.repository;



import com.example.wheretogobackend.mysql.entity.CompletedRoute;
import com.example.wheretogobackend.mysql.entity.CompletedRouteId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Выбирает пройденные маршруты пользователя и позволяет получить их количество без загрузки списка. */
@Repository
public interface CompletedRouteRepository
        extends JpaRepository<CompletedRoute, CompletedRouteId> {

    List<CompletedRoute> findAllById_IdUser(Long idUser);

    long countById_IdUser(Long idUser);
}
