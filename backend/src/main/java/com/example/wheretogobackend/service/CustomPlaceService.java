package com.example.wheretogobackend.service;

import com.example.wheretogobackend.mysql.entity.CustomPlaceEntity;
import com.example.wheretogobackend.mysql.repository.CustomPlaceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomPlaceService {

    private final CustomPlaceRepository customPlaceRepository;

    // получение всех сохраненны[ мест
    public List<CustomPlaceEntity> getAllPlaces() {
        return customPlaceRepository.findAll();
    }



}