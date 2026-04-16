package com.appliances.services;

import com.appliances.exception.validation.UserValidationException;
import com.appliances.security.AuthService;
import com.appliances.security.dto.AuthRequest;
import com.appliances.security.dto.AuthResponse;
import com.appliances.security.dto.RegisterRequest;
import com.appliances.security.jwt.JwtService;
import com.appliances.security.refresh_token.RefreshToken;
import com.appliances.security.refresh_token.RefreshTokenRepository;
import com.appliances.user.model.Role;
import com.appliances.user.model.User;
import com.appliances.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Date;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    private User user;
    private AuthRequest authRequest;

    @BeforeEach
    void setup() {
        user = new User();
        user.setId(1L);
        user.setEmail("user@example.com");
        user.setName("Test User");
        user.setPassword("encodedPassword");
        user.setRole(Role.ROLE_CLIENT);

        authRequest = new AuthRequest("user@example.com", "password");
    }

    @Test
    void login_success_returnsAuthResponse() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(null);
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(jwtService.generateAccessToken(user)).thenReturn("jwt-token");
        when(jwtService.generateRefreshToken(user)).thenReturn("refresh-token");
        when(jwtService.extractExpiration("refresh-token")).thenReturn(Date.from(Instant.now().plusSeconds(3600)));

        AuthResponse response = authService.login(authRequest);

        assertNotNull(response);
        assertEquals("jwt-token", response.getJwtToken());
        assertEquals("refresh-token", response.getRefreshToken());

        verify(refreshTokenRepository).deleteByUser(user);
        verify(refreshTokenRepository).saveAndFlush(any(RefreshToken.class));
    }

    @Test
    void login_badCredentials_returnsNull() {
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("bad creds"));

        AuthResponse response = authService.login(authRequest);

        assertNull(response);
    }

    @Test
    void register_success_createsAndLogsInUser() {
        RegisterRequest req = new RegisterRequest("New User", "new@example.com", "password");

        when(userRepository.findByEmail("new@example.com"))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(user));

        when(passwordEncoder.encode("password")).thenReturn("encodedPassword");

        when(jwtService.generateAccessToken(user)).thenReturn("jwt");
        when(jwtService.generateRefreshToken(user)).thenReturn("refresh");
        when(jwtService.extractExpiration("refresh")).thenReturn(java.util.Date.from(Instant.now().plusSeconds(3600)));

        AuthResponse response = authService.register(req);

        assertNotNull(response);
        assertEquals("jwt", response.getJwtToken());
        assertEquals("refresh", response.getRefreshToken());

        verify(userRepository).saveAndFlush(any(User.class));
    }


    @Test
    void register_existingEmail_throwsException() {
        RegisterRequest req = new RegisterRequest("User", "user@example.com", "password");

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));

        assertThrows(UserValidationException.class, () -> authService.register(req));
    }

    @Test
    void refreshToken_validToken_returnsNewTokens() {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setToken("old-refresh");
        refreshToken.setExpiryDate(Instant.now().plusSeconds(3600));

        when(refreshTokenRepository.findByToken("old-refresh")).thenReturn(Optional.of(refreshToken));
        when(jwtService.generateAccessToken(user)).thenReturn("new-jwt");
        when(jwtService.generateRefreshToken(user)).thenReturn("new-refresh");
        when(jwtService.extractExpiration("new-refresh")).thenReturn(Date.from(Instant.now().plusSeconds(3600)));

        AuthResponse response = authService.refreshToken("old-refresh");

        assertNotNull(response);
        assertEquals("new-jwt", response.getJwtToken());
        assertEquals("new-refresh", response.getRefreshToken());

        verify(refreshTokenRepository).save(refreshToken);
    }

    @Test
    void refreshToken_expiredToken_returnsNull() {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setToken("old-refresh");
        refreshToken.setExpiryDate(Instant.now().minusSeconds(10));

        when(refreshTokenRepository.findByToken("old-refresh")).thenReturn(Optional.of(refreshToken));

        AuthResponse response = authService.refreshToken("old-refresh");

        assertNull(response);
        verify(refreshTokenRepository).delete(refreshToken);
    }

    @Test
    void refreshToken_notFound_returnsNull() {
        when(refreshTokenRepository.findByToken("notfound")).thenReturn(Optional.empty());

        AuthResponse response = authService.refreshToken("notfound");

        assertNull(response);
    }

    @Test
    void logout_existingToken_deletesToken() {
        RefreshToken token = new RefreshToken();
        token.setToken("token");
        token.setUser(user);

        when(refreshTokenRepository.findByToken("token")).thenReturn(Optional.of(token));

        authService.logout("token");

        verify(refreshTokenRepository).delete(token);
    }

    @Test
    void logout_nonExistingToken_doesNothing() {
        when(refreshTokenRepository.findByToken("token")).thenReturn(Optional.empty());

        assertDoesNotThrow(() -> authService.logout("token"));

        verify(refreshTokenRepository, never()).delete(any());
    }
}
