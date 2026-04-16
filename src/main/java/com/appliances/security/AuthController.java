package com.appliances.security;

import com.appliances.security.dto.AuthRequest;
import com.appliances.security.dto.AuthResponse;
import com.appliances.security.dto.RegisterRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.Map;

@RestController
@RequestMapping("api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody AuthRequest req) {

        AuthResponse authResponse = authService.login(req);
        if (authResponse == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Invalid credentials"));
        }

        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE,
                generateCookie(authResponse.getRefreshToken()).toString()).body(Map.of("accessToken", authResponse.getJwtToken()));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {
        AuthResponse authResponse = authService.register(req);

        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE,
                generateCookie(authResponse.getRefreshToken()).toString()).body(Map.of("accessToken", authResponse.getJwtToken()));
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@CookieValue(value = "refreshToken", required = false) String token) {
        if (token == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Refresh token missing"));
        }

        AuthResponse authResponse = authService.refreshToken(token);
        if (authResponse == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Invalid refresh token"));
        }

        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE,
                generateCookie(authResponse.getRefreshToken()).toString()).body(Map.of("accessToken", authResponse.getJwtToken()));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(
            @CookieValue(value = "refreshToken", required = false) String token) {

        if (token != null) {
            authService.logout(token);

            return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE,
                    generateCookie("").toString()).body(Map.of("message", "Logged out"));
        }

        return ResponseEntity.ok().build();
    }

    private ResponseCookie generateCookie(String refreshToken) {
        Duration expires = refreshToken.isBlank() ? Duration.ZERO : Duration.ofDays(7);

        return ResponseCookie.from("refreshToken", refreshToken)
                .httpOnly(true)
                .sameSite("Lax")
                .secure(false)
                .path("/api/auth")
                .maxAge(expires)
                .build();
    }
}


