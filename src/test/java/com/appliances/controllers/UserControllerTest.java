package com.appliances.controllers;

import com.appliances.exception.not_found.UserNotFoundException;
import com.appliances.exception.validation.UserValidationException;
import com.appliances.user.controller.UserController;
import com.appliances.user.dto.UserDtoRequest;
import com.appliances.user.dto.UserDtoResponse;
import com.appliances.user.model.Role;
import com.appliances.user.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
class UserControllerTest extends BaseControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    private UserDtoResponse userResponse;
    private UserDtoRequest userRequest;

    @BeforeEach
    void setup() {
        userRequest = new UserDtoRequest();
        userRequest.setName("User");
        userRequest.setEmail("user@example.com");
        userRequest.setPassword("Password1");
        userRequest.setRole(Role.ROLE_EMPLOYEE);

        userResponse = new UserDtoResponse();
        userResponse.setId(1L);
        userResponse.setName("User");
        userResponse.setEmail("user@example.com");
        userResponse.setRole(Role.ROLE_EMPLOYEE);
    }

    @Test
    void getAllUsers_success_returnsPaginatedData() throws Exception {
        when(userService.getUsersWithPagination(null, 1, 10)).thenReturn(List.of(userResponse));
        when(userService.getUsersRowsCount(null)).thenReturn(1L);

        mockMvc.perform(get("/api/users")
                        .param("page", "1")
                        .param("pageSize", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(1))
                .andExpect(jsonPath("$.currentPage").value(1))
                .andExpect(jsonPath("$.pageSize").value(10))
                .andExpect(jsonPath("$.totalPages").value(1));
    }

    @Test
    void getUser_success() throws Exception {
        when(userService.getUserById(1L)).thenReturn(userResponse);

        mockMvc.perform(get("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("user@example.com"));
    }

    @Test
    void getUser_notFound_returns404() throws Exception {
        when(userService.getUserById(1L)).thenThrow(new UserNotFoundException("User not found"));

        mockMvc.perform(get("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void createEmployee_success() throws Exception {
        when(userService.createEmployee(any(UserDtoRequest.class))).thenReturn(userResponse);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("user@example.com"));
    }

    @Test
    void createEmployee_duplicateEmail_returns400() throws Exception {
        when(userService.createEmployee(any(UserDtoRequest.class)))
                .thenThrow(new UserValidationException("User with such email already exists"));

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateUser_success() throws Exception {
        when(userService.updateUserById(eq(1L), any(UserDtoRequest.class))).thenReturn(userResponse);

        mockMvc.perform(put("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("user@example.com"));
    }

    @Test
    void updateUser_userNotFound_returns404() throws Exception {
        when(userService.updateUserById(eq(1L), any(UserDtoRequest.class)))
                .thenThrow(new UserNotFoundException("User not found"));

        mockMvc.perform(put("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userRequest)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteUser_success() throws Exception {
        doNothing().when(userService).deleteUserById(1L);

        mockMvc.perform(delete("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("User with id 1 was successfully deleted"));
    }

    @Test
    void deleteUser_userNotFound_returns404() throws Exception {
        doThrow(new UserNotFoundException("User not found")).when(userService).deleteUserById(1L);

        mockMvc.perform(delete("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteUser_adminUser_returns400() throws Exception {
        doThrow(new UserValidationException("Cannot delete user with role ADMIN")).when(userService).deleteUserById(1L);

        mockMvc.perform(delete("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

}
