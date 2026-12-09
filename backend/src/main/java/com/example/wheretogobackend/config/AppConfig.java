package com.example.wheretogobackend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class AppConfig {

    // Создание и настройка WebClient для выполнения HTTP-запросов
    @Bean
    public WebClient webClient() {

        // Настройка стратегий обмена данными
        ExchangeStrategies strategies = ExchangeStrategies.builder()

                // Настройка параметров обработки получаемых данных
                .codecs(configurer -> configurer.defaultCodecs()

                        // Увеличение максимального размера данных в памяти до 8 МБ
                        // Необходимо для обработки ответов большого объёма
                        .maxInMemorySize(8 * 1024 * 1024))

                .build();

        // Создание WebClient с заданными настройками
        return WebClient.builder()
                .exchangeStrategies(strategies)
                .build();
    }

    // Создание компонента для шифрования и проверки паролей
    @Bean
    public PasswordEncoder passwordEncoder() {

        // Использование алгоритма BCrypt для безопасного хеширования паролей
        return new BCryptPasswordEncoder();
    }
}