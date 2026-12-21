package com.example.wheretogobackend;

import com.example.wheretogobackend.controller.ProfileController;
import com.example.wheretogobackend.exception.RegistrationExceptionHandler;
import com.example.wheretogobackend.service.ProfileService;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ProfileValidationTest {
    private final ProfileService service = mock(ProfileService.class);
    private final org.springframework.test.web.servlet.MockMvc mvc = MockMvcBuilders
            .standaloneSetup(new ProfileController(service))
            .setControllerAdvice(new RegistrationExceptionHandler()).build();

    private String profile(String login, String name, String last, String middle, String phone, String email) {
        return """
                {"login":"%s","name":"%s","lastname":"%s","surname":"%s","phonenumber":"%s","email":"%s"}
                """.formatted(login, name, last, middle, phone, email);
    }

    @Test
    void rejectsInvalidFieldsBeforeCallingService() throws Exception {
        String[] fields = {"login", "name", "lastname", "surname", "phonenumber", "email"};
        String valid = profile("alice", "Alice", "", "", "79001234567", "a@example.org");
        for (String field : fields) {
            String invalid = valid.replace("\"" + field + "\":\"", "\"" + field + "\":\"" + "a".repeat(151));
            mvc.perform(put("/api/profile/1").contentType(MediaType.APPLICATION_JSON).content(invalid))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("INVALID_" + field.toUpperCase(java.util.Locale.ROOT)))
                    .andExpect(jsonPath("$.message").isNotEmpty());
        }
        mvc.perform(put("/api/profile/1").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("EMPTY_FIELD"));
        verifyNoInteractions(service);
    }

    @Test
    void acceptsBoundariesAndBothPhoneFormats() throws Exception {
        for (String phone : new String[]{"79001234567", "+79001234567"}) {
            String body = profile("a".repeat(20), "b".repeat(20), "c".repeat(50), "d".repeat(50),
                    phone, "a@example.org");
            mvc.perform(put("/api/profile/1").contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isOk());
        }
        verify(service, times(2)).updateProfile(eq(1L), any());
    }
}
