package com.appliances.user.service;

import com.appliances.user.dto.UserDtoRequest;
import com.appliances.user.dto.UserDtoResponse;
import com.appliances.user.model.Role;
import com.appliances.user.model.User;

import java.util.List;

public interface UserService {
    UserDtoResponse createEmployee(UserDtoRequest dto);
    UserDtoResponse updateUserById(Long id, UserDtoRequest dto);
    void deleteUserById(Long id);
    List<UserDtoResponse> getUsersWithPagination(Role role, int pageNumber, int limit);
    long getUsersRowsCount(Role role);
    UserDtoResponse getUserById(Long id);
    User getUserByEmail(String email);
}
