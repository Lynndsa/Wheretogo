package com.example.wheretogobackend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;

/** Связывает URL с префиксом /audio/ с каталогом аудиогидов на сервере. */
@Configuration
public class AudioConfig implements WebMvcConfigurer {

    @Value("${app.audio.directory:audio}")
    private String audioDirectory;

    @Override
    public void addResourceHandlers(
            ResourceHandlerRegistry registry) {

        String location = Path.of(audioDirectory)
                .toAbsolutePath()
                .normalize()
                .toUri()
                .toString();

        // Завершающий слеш нужен Spring для разрешения имён файлов относительно каталога.
        if (!location.endsWith("/")) {
            location += "/";
        }

        registry.addResourceHandler("/audio/**")
                .addResourceLocations(location);
    }
}