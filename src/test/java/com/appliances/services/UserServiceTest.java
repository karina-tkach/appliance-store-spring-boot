package com.appliances.services;

import com.appliances.exception.not_found.UserNotFoundException;
import com.appliances.exception.validation.UserValidationException;
import com.appliances.user.dto.UserDtoRequest;
import com.appliances.user.dto.UserDtoResponse;
import com.appliances.user.model.Role;
import com.appliances.user.model.User;
import com.appliances.user.repository.UserRepository;
import com.appliances.user.service.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock
    private UserRepository userRepository;

    @Spy
    private ModelMapper modelMapper = new ModelMapper();

    @Mock
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private User user;
    private UserDtoRequest userRequest;
    private UserDtoResponse userResponse;

    @BeforeEach
    void setup() {
        user = new User();
        user.setId(1L);
        user.setEmail("user@example.com");
        user.setPassword("encodedPassword");
        user.setRole(Role.ROLE_EMPLOYEE);

        userRequest = new UserDtoRequest();
        userRequest.setEmail("user@example.com");
        userRequest.setPassword("password");
        userRequest.setRole(Role.ROLE_EMPLOYEE);

        userResponse = new UserDtoResponse();
        userResponse.setId(1L);
        userResponse.setEmail("user@example.com");
        userResponse.setRole(Role.ROLE_EMPLOYEE);
    }

    @Test
    void createEmployee_success() {
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password")).thenReturn("encodedPassword");
        when(modelMapper.map(userRequest, User.class)).thenReturn(user);
        when(userRepository.saveAndFlush(any(User.class))).thenReturn(user);
        when(modelMapper.map(user, UserDtoResponse.class)).thenReturn(userResponse);

        UserDtoResponse result = userService.createEmployee(userRequest);

        assertNotNull(result);
        assertEquals("user@example.com", result.getEmail());
        assertEquals(Role.ROLE_EMPLOYEE, result.getRole());

        verify(userRepository).saveAndFlush(any(User.class));
    }

    @Test
    void createEmployee_duplicateEmail_throwsException() {
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));

        UserValidationException ex = assertThrows(UserValidationException.class,
                () -> userService.createEmployee(userRequest));
        assertEquals("User with such email already exists", ex.getMessage());
    }

    @Test
    void createEmployee_missingPassword_throwsException() {
        userRequest.setPassword(null);

        UserValidationException ex = assertThrows(UserValidationException.class,
                () -> userService.createEmployee(userRequest));
        assertEquals("Password is mandatory", ex.getMessage());
    }

    @Test
    void updateUserById_success_changesNonAdminUser() {
        UserDtoRequest updateRequest = new UserDtoRequest();
        updateRequest.setEmail("new@example.com");
        updateRequest.setPassword("newpass");
        updateRequest.setRole(Role.ROLE_EMPLOYEE);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.findByEmail("new@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("newpass")).thenReturn("encodedNew");
        when(modelMapper.map(updateRequest, User.class)).thenReturn(user);
        when(userRepository.saveAndFlush(any(User.class))).thenReturn(user);
        when(modelMapper.map(user, UserDtoResponse.class)).thenReturn(userResponse);

        UserDtoResponse result = userService.updateUserById(1L, updateRequest);

        assertNotNull(result);
        assertEquals("user@example.com", result.getEmail());
    }

    @Test
    void updateUserById_userNotFound_throwsException() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        UserNotFoundException ex = assertThrows(UserNotFoundException.class,
                () -> userService.updateUserById(1L, userRequest));
        assertEquals("User with such id not found", ex.getMessage());
    }

    @Test
    void updateUserById_nullRole_throwsException() {
        UserDtoRequest updateRequest = new UserDtoRequest();
        updateRequest.setEmail("user@example.com");
        updateRequest.setPassword("password");
        updateRequest.setRole(null);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserValidationException ex = assertThrows(UserValidationException.class,
                () -> userService.updateUserById(1L, updateRequest));
        assertEquals("Role is mandatory", ex.getMessage());
    }

    @Test
    void updateUserById_changeAdminRole_throwsException() {
        user.setRole(Role.ROLE_ADMIN);
        UserDtoRequest updateRequest = new UserDtoRequest();
        updateRequest.setEmail("user@example.com");
        updateRequest.setRole(Role.ROLE_EMPLOYEE);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserValidationException ex = assertThrows(UserValidationException.class,
                () -> userService.updateUserById(1L, updateRequest));
        assertEquals("Cannot change role of ADMIN", ex.getMessage());
    }

    @Test
    void updateUserById_promoteToAdmin_throwsException() {
        UserDtoRequest updateRequest = new UserDtoRequest();
        updateRequest.setEmail("user@example.com");
        updateRequest.setRole(Role.ROLE_ADMIN);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserValidationException ex = assertThrows(UserValidationException.class,
                () -> userService.updateUserById(1L, updateRequest));
        assertEquals("Cannot promote to ADMIN", ex.getMessage());
    }

    @Test
    void updateUserById_emailAlreadyExists_throwsException() {
        UserDtoRequest updateRequest = new UserDtoRequest();
        updateRequest.setEmail("other@example.com");
        updateRequest.setRole(Role.ROLE_EMPLOYEE);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.findByEmail("other@example.com")).thenReturn(Optional.of(new User()));

        UserValidationException ex = assertThrows(UserValidationException.class,
                () -> userService.updateUserById(1L, updateRequest));
        assertEquals("User with such email already exists", ex.getMessage());
    }

    @Test
    void deleteUserById_success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        doNothing().when(userRepository).deleteById(1L);

        userService.deleteUserById(1L);

        verify(userRepository).deleteById(1L);
    }

    @Test
    void deleteUserById_userNotFound_throwsException() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        UserNotFoundException ex = assertThrows(UserNotFoundException.class,
                () -> userService.deleteUserById(1L));
        assertEquals("User not found", ex.getMessage());
    }

    @Test
    void deleteUserById_adminUser_throwsException() {
        user.setRole(Role.ROLE_ADMIN);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserValidationException ex = assertThrows(UserValidationException.class,
                () -> userService.deleteUserById(1L));
        assertEquals("Cannot delete user with role ADMIN", ex.getMessage());
    }

    @Test
    void getUserById_success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(modelMapper.map(user, UserDtoResponse.class)).thenReturn(userResponse);

        UserDtoResponse dto = userService.getUserById(1L);
        assertEquals("user@example.com", dto.getEmail());
    }

    @Test
    void getUserById_notFound_throwsException() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.getUserById(1L));
    }

    @Test
    void getUserByEmail_success() {
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));

        User u = userService.getUserByEmail("user@example.com");
        assertEquals("user@example.com", u.getEmail());
    }

    @Test
    void getUserByEmail_notFound_throwsException() {
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.getUserByEmail("user@example.com"));
    }

    @Test
    void getUsersWithPagination_success() {
        List<User> users = List.of(user);
        Page<User> page = new PageImpl<>(users);
        when(userRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);
        when(modelMapper.map(user, UserDtoResponse.class)).thenReturn(userResponse);

        List<UserDtoResponse> result = userService.getUsersWithPagination(null, 1, 10);
        assertEquals(1, result.size());
    }

    @Test
    void getUsersRowsCount_success() {
        when(userRepository.count(any(Specification.class))).thenReturn(5L);

        long count = userService.getUsersRowsCount(null);
        assertEquals(5, count);
    }
}
