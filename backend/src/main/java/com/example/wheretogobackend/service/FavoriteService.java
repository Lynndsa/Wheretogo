package com.example.wheretogobackend.service;

import com.example.wheretogobackend.mysql.entity.Favorite;
import com.example.wheretogobackend.mysql.entity.FavoriteId;
import com.example.wheretogobackend.mysql.repository.FavoriteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
// Сервисный класс для работы с избранными местами пользователя
@Service
public class FavoriteService {

    private final FavoriteRepository repository;

    public FavoriteService(FavoriteRepository repository) {
        this.repository = repository;
    }

    //Получение всех избранных мест пользователя
    @Transactional(readOnly = true)
    public List<Long> getFavoriteCustomPlaceIds(Long userId) {
        return repository.findByIdIdUser(userId).stream()
                .map(f -> f.getId().getIdCustomPlace())
                .toList();
    }
    //Добавление израбнного места
    @Transactional
    public void add(Long userId, Long idCustomPlace) {
        FavoriteId id = new FavoriteId(userId, idCustomPlace);
        if (!repository.existsById(id)) {
            repository.save(new Favorite(id));
        }
    }
    //Удаление места из избранного
    @Transactional
    public void remove(Long userId, Long idCustomPlace) {
        FavoriteId id = new FavoriteId(userId, idCustomPlace);
        if (repository.existsById(id)) {
            repository.deleteById(id);
        }
    }
}