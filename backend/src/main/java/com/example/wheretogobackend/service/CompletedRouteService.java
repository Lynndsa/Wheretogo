package com.example.wheretogobackend.service;


import com.example.wheretogobackend.mysql.entity.CompletedRoute;
import com.example.wheretogobackend.mysql.entity.CompletedRouteId;
import com.example.wheretogobackend.mysql.repository.CompletedRouteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CompletedRouteService {

    private final CompletedRouteRepository repository;

    public CompletedRouteService(
            CompletedRouteRepository repository
    ) {
        this.repository = repository;
    }

    /**
     * Отмечает маршрут пройденным.
     */
    @Transactional
    public void completeRoute(Long idUser, Integer idRoute) {

        CompletedRouteId id =
                new CompletedRouteId(idUser, idRoute);

        if (!repository.existsById(id)) {
            repository.save(new CompletedRoute(id));
        }
    }

    /**
     * Отменяет отметку о прохождении маршрута.
     */
    @Transactional
    public void uncompleteRoute(Long idUser, Integer idRoute) {

        CompletedRouteId id =
                new CompletedRouteId(idUser, idRoute);

        repository.deleteById(id);
    }

    /**
     * Проверяет, пройден ли маршрут пользователем.
     */
    @Transactional(readOnly = true)
    public boolean isCompleted(Long idUser, Integer idRoute) {

        CompletedRouteId id =
                new CompletedRouteId(idUser, idRoute);

        return repository.existsById(id);
    }

    /**
     * Возвращает идентификаторы всех пройденных маршрутов.
     */
    @Transactional(readOnly = true)
    public List<Integer> getCompletedRouteIds(Long idUser) {

        return repository.findAllById_IdUser(idUser)
                .stream()
                .map(route -> route.getId().getIdRoute())
                .toList();
    }

    /**
     * Возвращает количество пройденных маршрутов.
     */
    @Transactional(readOnly = true)
    public long getCompletedRoutesCount(Long idUser) {

        return repository.countById_IdUser(idUser);
    }
}
