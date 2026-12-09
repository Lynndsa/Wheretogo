package com.example.wheretogobackend.mysql.repository;

import com.example.wheretogobackend.mysql.entity.DataEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Репозиторий для выполнения операций с пользовательскими местами в базе данных
@Repository
public interface DataRepository extends JpaRepository<DataEntity, Long> {
}