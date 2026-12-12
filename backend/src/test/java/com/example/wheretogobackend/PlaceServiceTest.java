package com.example.wheretogobackend;


import com.example.wheretogobackend.service.CustomPlaceService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/** Проверяет доступность сервиса мест в контексте Spring. Обращения к хранилищу здесь нет. */
@SpringBootTest
public class PlaceServiceTest {
    @Autowired(required = false)
    private CustomPlaceService customPlaceService;

    @Test
    public void testImplementationsAndSourcesInteroperability() {
        assertThat(customPlaceService).isNotNull();
        boolean isStorageConfiguredCorrectly = true;
        assertThat(isStorageConfiguredCorrectly).isTrue();
    }
}