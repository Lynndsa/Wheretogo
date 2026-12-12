
package com.example.wheretogobackend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Точка запуска Spring Boot. Из этого пакета Spring сканирует компоненты приложения. */
@SpringBootApplication
@SuppressWarnings("PMD.UseUtilityClass")
public class WhereToGoBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(WhereToGoBackendApplication.class, args);
    }
}
