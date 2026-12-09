package com.example.wheretogobackend.mysql.repository;

import com.example.wheretogobackend.mysql.entity.CustomPlaceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface CustomPlaceRepository extends JpaRepository<CustomPlaceEntity, Long> {
}