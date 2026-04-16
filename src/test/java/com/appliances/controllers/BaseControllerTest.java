package com.appliances.controllers;

import com.appliances.config.SecurityConfig;
import com.appliances.security.jwt.JwtRequestFilter;
import com.appliances.security.jwt.JwtService;
import com.appliances.security.jwt.JwtUnauthorizedAuthenticationEntryPoint;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;

@WithMockUser(roles = "ADMIN")
@Import({SecurityConfig.class, JwtRequestFilter.class})
public abstract class BaseControllerTest {
    @MockBean
    private JwtService jwtService;

    @MockBean
    private UserDetailsService userDetailsService;

    @MockBean
    private JwtUnauthorizedAuthenticationEntryPoint unauthorizedAuthenticationEntryPoint;
}
