
package com.example.wheretogobackend.controller;

import com.example.wheretogobackend.dto.ProfileResponse;
import com.example.wheretogobackend.dto.ProfileUpdateRequest;
import com.example.wheretogobackend.service.ProfileService;
import com.example.wheretogobackend.exception.RegistrationException;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    // Получение профиля по jwt токену
    @GetMapping("/me")
    public ResponseEntity<ProfileResponse> getProfile(
            @AuthenticationPrincipal Jwt jwt
    ) {

        Long idUser = Long.valueOf(jwt.getSubject());

        return ResponseEntity.ok(
                profileService.getProfile(idUser)
        );
    }

    // Обновление профиля по jwt токену
    @PutMapping("/me")
    public ResponseEntity<ProfileResponse> updateProfile(
            @PathVariable Long idUser,
            @Valid @RequestBody ProfileUpdateRequest request,
            BindingResult validation
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody ProfileUpdateRequest request
    ) {
        var error = validation.getFieldErrors().stream()
                .filter(field -> "NotBlank".equals(field.getCode()))
                .findFirst().orElse(validation.getFieldError());
        if (error != null) {
            String code = "NotBlank".equals(error.getCode())
                    ? "EMPTY_FIELD"
                    : "INVALID_" + error.getField().toUpperCase(java.util.Locale.ROOT);
            throw new RegistrationException(code, "EMPTY_FIELD".equals(code)
                    ? "Заполните обязательные поля" : error.getDefaultMessage());
        }

        Long idUser = Long.valueOf(jwt.getSubject());

        return ResponseEntity.ok(
                profileService.updateProfile(idUser, request)
        );
    }
}
