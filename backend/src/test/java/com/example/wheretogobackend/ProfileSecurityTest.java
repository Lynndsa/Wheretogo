package com.example.wheretogobackend;

import com.example.wheretogobackend.config.SecurityConfig;
import com.example.wheretogobackend.controller.ProfileController;
import com.example.wheretogobackend.service.ProfileService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request
        .SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request
        .MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result
        .MockMvcResultMatchers.status;

@WebMvcTest(ProfileController.class)
@Import(SecurityConfig.class)
class ProfileSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProfileService profileService;

    @MockBean
    private JwtDecoder jwtDecoder;

    @Test
    void anonymousUserCannotReadProfile() throws Exception {

        mockMvc.perform(get("/api/profile/me"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(profileService);
    }

    @Test
    void authenticatedUserCanReadOwnProfile()
            throws Exception {

        mockMvc.perform(
                get("/api/profile/me")
                        .with(jwt().jwt(
                                token -> token.subject("1")
                        ))
        ).andExpect(status().isOk());

        verify(profileService).getProfile(1L);
    }
}