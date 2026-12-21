
package com.example.wheretogobackend.controller;

import com.example.wheretogobackend.dto.ProfileResponse;
import com.example.wheretogobackend.dto.ProfileUpdateRequest;
import com.example.wheretogobackend.service.ProfileService;
import com.example.wheretogobackend.exception.RegistrationException;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    // Получение профиля по ID
    @GetMapping("/{idUser}")
    public ResponseEntity<ProfileResponse> getProfile(
            @PathVariable Long idUser
    ) {
        return ResponseEntity.ok(
                profileService.getProfile(idUser)
        );
    }

    // Обновление профиля по ID
    @PutMapping("/{idUser}")
    public ResponseEntity<ProfileResponse> updateProfile(
            @PathVariable Long idUser,
            @Valid @RequestBody ProfileUpdateRequest request,
            BindingResult validation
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
        return ResponseEntity.ok(
                profileService.updateProfile(idUser, request)
        );
    }
}
