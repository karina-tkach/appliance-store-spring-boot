package com.appliances.security;

import com.appliances.security.dto.AuthRequest;
import com.appliances.security.dto.AuthResponse;
import com.appliances.security.dto.RegisterRequest;
import com.appliances.exception.validation.UserValidationException;
import com.appliances.security.jwt.JwtService;
import com.appliances.security.refresh_token.RefreshToken;
import com.appliances.security.refresh_token.RefreshTokenRepository;
import com.appliances.user.model.Role;
import com.appliances.user.model.User;
import com.appliances.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthResponse login(AuthRequest authRequest) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            authRequest.getUsername(),
                            authRequest.getPassword()
                    )
            );


            User userDetails = userRepository.findByEmail(authRequest.getUsername()).orElse(null);
            String jwt = jwtService.generateAccessToken(userDetails);
            String refreshToken = jwtService.generateRefreshToken(userDetails);

            RefreshToken token = new RefreshToken();
            token.setUser(userDetails);
            token.setExpiryDate(jwtService.extractExpiration(refreshToken).toInstant());
            token.setToken(refreshToken);

            refreshTokenRepository.deleteByUser(userDetails);
            refreshTokenRepository.saveAndFlush(token);

            return new AuthResponse(jwt, refreshToken);
        } catch (BadCredentialsException e) {
            return null;
        }

    }

    public AuthResponse register(RegisterRequest req) {
        if (userRepository.findByEmail(req.getEmail()).isPresent()) {
            throw new UserValidationException("User with such email already exists");
        }
        User user = new User();
        user.setName(req.getName());
        user.setEmail(req.getEmail());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setRole(Role.ROLE_CLIENT);

        userRepository.saveAndFlush(user);

        return login(new AuthRequest(req.getEmail(), req.getPassword()));
    }

    public AuthResponse refreshToken(String token) {
        Optional<RefreshToken> refreshTokenOpt =
                refreshTokenRepository.findByToken(token);

        if (refreshTokenOpt.isEmpty()) {
            return null;
        }

        RefreshToken refreshToken = refreshTokenOpt.get();

        if (refreshToken.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenRepository.delete(refreshToken);
            return null;
        }

        User userDetails = refreshToken.getUser();

        String newJwt = jwtService.generateAccessToken(userDetails);
        String newRefreshToken = jwtService.generateRefreshToken(userDetails);

        refreshToken.setToken(newRefreshToken);
        refreshToken.setExpiryDate(jwtService.extractExpiration(newRefreshToken).toInstant());

        refreshTokenRepository.save(refreshToken);

        return new AuthResponse(newJwt, newRefreshToken);
    }

    public void logout(String refreshToken) {
        refreshTokenRepository.findByToken(refreshToken)
                .ifPresent(refreshTokenRepository::delete);
    }
}
