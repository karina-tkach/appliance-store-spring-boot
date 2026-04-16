package com.appliances.controllers;
import com.appliances.security.AuthController;
import com.appliances.security.AuthService;
import com.appliances.security.dto.AuthRequest;
import com.appliances.security.dto.AuthResponse;
import com.appliances.security.dto.RegisterRequest;
import com.appliances.exception.validation.UserValidationException;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;


import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
class AuthControllerTest extends BaseControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    private AuthResponse authResponse;

    @BeforeEach
    void setup() {
        authResponse = new AuthResponse("jwt-token", "refresh-token");
    }

    @Test
    void login_success_returnsTokensAndCookie() throws Exception {
        AuthRequest req = new AuthRequest("user@example.com", "Password1");
        when(authService.login(any(AuthRequest.class))).thenReturn(authResponse);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(cookie().exists("refreshToken"))
                .andExpect(jsonPath("$.accessToken").value("jwt-token"));
    }

    @Test
    void login_invalidCredentials_returnsUnauthorized() throws Exception {
        AuthRequest req = new AuthRequest("user@example.com", "wrong");
        when(authService.login(req)).thenReturn(null);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid credentials"));
    }

    @Test
    void register_success_returnsTokensAndCookie() throws Exception {
        RegisterRequest req = new RegisterRequest("New User", "new@example.com", "Password1");
        when(authService.register(any(RegisterRequest.class))).thenReturn(authResponse);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(cookie().exists("refreshToken"))
                .andExpect(jsonPath("$.accessToken").value("jwt-token"));
    }

    @Test
    void register_existingUser_returnsValidationException() throws Exception {
        RegisterRequest req = new RegisterRequest("User", "exist@example.com", "Password1");
        when(authService.register(any(RegisterRequest.class))).thenThrow(new UserValidationException("User with such email already exists"));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("User with such email already exists"));
    }

    @Test
    void refreshToken_success_returnsNewTokensAndCookie() throws Exception {
        when(authService.refreshToken("refresh-token")).thenReturn(authResponse);

        mockMvc.perform(post("/api/auth/refresh")
                        .cookie(new Cookie("refreshToken", "refresh-token")))
                .andExpect(status().isOk())
                .andExpect(cookie().exists("refreshToken"))
                .andExpect(jsonPath("$.accessToken").value("jwt-token"));
    }

    @Test
    void refreshToken_missingToken_returnsUnauthorized() throws Exception {
        mockMvc.perform(post("/api/auth/refresh"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Refresh token missing"));
    }

    @Test
    void refreshToken_invalidToken_returnsUnauthorized() throws Exception {
        when(authService.refreshToken("bad-token")).thenReturn(null);

        mockMvc.perform(post("/api/auth/refresh")
                        .cookie(new Cookie("refreshToken", "bad-token")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid refresh token"));
    }

    @Test
    void logout_withToken_returnsLoggedOut() throws Exception {
        mockMvc.perform(post("/api/auth/logout")
                        .cookie(new Cookie("refreshToken", "refresh-token")))
                .andExpect(status().isOk())
                .andExpect(cookie().exists("refreshToken"))
                .andExpect(jsonPath("$.message").value("Logged out"));

        verify(authService).logout("refresh-token");
    }

    @Test
    void logout_withoutToken_returnsOk() throws Exception {
        mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isOk())
                .andExpect(cookie().doesNotExist("refreshToken"));
    }
}
