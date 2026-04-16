package com.appliances.user.controller;

import com.appliances.user.dto.UserDtoRequest;
import com.appliances.user.dto.UserDtoResponse;
import com.appliances.user.model.Role;
import com.appliances.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllUsers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Role role) {

        List<UserDtoResponse> userDtoResponses = userService
                .getUsersWithPagination(role, page, pageSize);
        long rows = userService.getUsersRowsCount(role);

        Map<String, Object> response = new HashMap<>();
        response.put("data", userDtoResponses);
        response.put("currentPage", page);
        response.put("pageSize", pageSize);
        response.put("totalPages", (long) Math.ceil(rows / (float) pageSize));

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDtoResponse> getUser(
            @PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @PostMapping
    public ResponseEntity<UserDtoResponse> createEmployee(@Valid @RequestBody UserDtoRequest dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createEmployee(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserDtoResponse> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserDtoRequest dto) {
        return ResponseEntity.ok(userService.updateUserById(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        userService.deleteUserById(id);
        return ResponseEntity.ok(Map.of("message", String.format("User with id %d was successfully deleted", id)));
    }
}
