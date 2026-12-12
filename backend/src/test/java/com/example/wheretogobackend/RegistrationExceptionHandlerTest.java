package com.example.wheretogobackend;

import com.example.wheretogobackend.exception.RegistrationException;
import com.example.wheretogobackend.exception.RegistrationExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class RegistrationExceptionHandlerTest {
    @RestController
    static class RegistrationStub {
        @PostMapping("/register")
        void register() {
            throw new RegistrationException("PHONE_ERROR", "Phone already registered");
        }
    }

    @Test
    void duplicatePhoneReturnsFieldError() throws Exception {
        MockMvcBuilders.standaloneSetup(new RegistrationStub())
            .setControllerAdvice(new RegistrationExceptionHandler()).build()
            .perform(post("/register"))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("PHONE_ERROR"))
            .andExpect(jsonPath("$.message").value("Phone already registered"));
    }
}
