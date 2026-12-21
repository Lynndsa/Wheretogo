package com.example.wheretogobackend;

import com.example.wheretogobackend.controller.ProfileController;
import com.example.wheretogobackend.exception.RegistrationExceptionHandler;
import com.example.wheretogobackend.service.ProfileService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Locale;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ProfileValidationTest {

    private static final String PROFILE_URL = "/api/profile/me";

    private final ProfileService service = mock(ProfileService.class);

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        // Имитация авторизованного пользователя
        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "RS256")
                .subject("1")
                .build();

        SecurityContextHolder.getContext()
                .setAuthentication(new JwtAuthenticationToken(jwt));

        mvc = MockMvcBuilders
                .standaloneSetup(new ProfileController(service))
                .setCustomArgumentResolvers(
                        new AuthenticationPrincipalArgumentResolver()
                )
                .setControllerAdvice(new RegistrationExceptionHandler())
                .build();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private String profile(
            String login,
            String name,
            String lastname,
            String surname,
            String phone,
            String email
    ) {
        return """
                {
                    "login":"%s",
                    "name":"%s",
                    "lastname":"%s",
                    "surname":"%s",
                    "phonenumber":"%s",
                    "email":"%s"
                }
                """.formatted(
                login, name, lastname, surname, phone, email
        );
    }

    // Проверка отклонения некорректных значений
    @Test
    void rejectsInvalidFieldsBeforeCallingService() throws Exception {

        String[] fields = {
                "login", "name", "lastname",
                "surname", "phonenumber", "email"
        };

        String valid = profile(
                "alice", "Alice", "", "",
                "79001234567", "a@example.org"
        );

        for (String field : fields) {
            String invalid = valid.replace(
                    "\"" + field + "\":\"",
                    "\"" + field + "\":\"" + "a".repeat(151)
            );

            mvc.perform(put(PROFILE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalid))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value(
                            "INVALID_" + field.toUpperCase(Locale.ROOT)
                    ))
                    .andExpect(jsonPath("$.message").isNotEmpty());
        }

        verifyNoInteractions(service);
    }

    // Проверка пустых обязательных полей
    @Test
    void rejectsEmptyRequiredFields() throws Exception {

        mvc.perform(put(PROFILE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("EMPTY_FIELD"))
                .andExpect(jsonPath("$.message").isNotEmpty());

        verifyNoInteractions(service);
    }

    // Проверка допустимых границ и форматов телефона
    @Test
    void acceptsBoundariesAndPhoneFormats() throws Exception {

        String[] phones = {
                "79001234567",
                "89001234567",
                "+79001234567"
        };

        for (String phone : phones) {
            String body = profile(
                    "a".repeat(20),
                    "b".repeat(20),
                    "c".repeat(50),
                    "d".repeat(50),
                    phone,
                    "a@example.org"
            );

            mvc.perform(put(PROFILE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isOk());
        }

        verify(service, times(3)).updateProfile(eq(1L), any());
    }
}