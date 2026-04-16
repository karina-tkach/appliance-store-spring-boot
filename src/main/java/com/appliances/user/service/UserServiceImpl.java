package com.appliances.user.service;

import com.appliances.exception.not_found.UserNotFoundException;
import com.appliances.exception.validation.UserValidationException;
import com.appliances.user.dto.UserDtoRequest;
import com.appliances.user.dto.UserDtoResponse;
import com.appliances.user.model.Role;
import com.appliances.user.model.User;
import com.appliances.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserDtoResponse createEmployee(UserDtoRequest dto) {
        if (userRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new UserValidationException("User with such email already exists");
        }

        if (dto.getPassword() == null) {
            throw new UserValidationException("Password is mandatory");
        }

        User user = modelMapper.map(dto, User.class);
        user.setId(null);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRole(Role.ROLE_EMPLOYEE);
        User saved = userRepository.saveAndFlush(user);

        return modelMapper.map(saved, UserDtoResponse.class);
    }

    @Override
    public UserDtoResponse updateUserById(Long id, UserDtoRequest dto) {
        User saved = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException("User with such id not found"));

        Role currentRole = saved.getRole();
        Role newRole = dto.getRole();

        if (newRole == null) {
            throw new UserValidationException("Role is mandatory");
        }

        if (isAdmin(currentRole) && !isAdmin(newRole)) {
            throw new UserValidationException("Cannot change role of ADMIN");
        }

        if (!isAdmin(currentRole) && isAdmin(newRole)) {
            throw new UserValidationException("Cannot promote to ADMIN");
        }

        if (!saved.getEmail().equals(dto.getEmail())
                && userRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new UserValidationException("User with such email already exists");
        }

        User user = modelMapper.map(dto, User.class);
        user.setId(id);
        if (dto.getPassword() != null) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        else {
            user.setPassword(saved.getPassword());
        }

        User updated = userRepository.saveAndFlush(user);

        return modelMapper.map(updated, UserDtoResponse.class);
    }

    @Override
    public void deleteUserById(Long id) {
        User saved = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException("User not found"));
        if (saved.getRole().equals(Role.ROLE_ADMIN)) {
            throw new UserValidationException("Cannot delete user with role ADMIN");
        }
        userRepository.deleteById(id);
    }

    @Override
    public List<UserDtoResponse> getUsersWithPagination(Role role, int pageNumber, int limit) {
        Specification<User> spec = createSpecification(role);

        Pageable pageable = PageRequest.of(pageNumber-1, limit, Sort.by("id").ascending());

        return userRepository.findAll(spec, pageable).getContent()
                .stream()
                .map(m -> modelMapper.map(m, UserDtoResponse.class))
                .toList();
    }

    @Override
    public long getUsersRowsCount(Role role) {
        Specification<User> spec = createSpecification(role);

        return userRepository.count(spec);
    }

    @Override
    public UserDtoResponse getUserById(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException("User not found"));
        return modelMapper.map(user, UserDtoResponse.class);
    }

    @Override
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email).orElseThrow(() -> new UserNotFoundException("User with such email not found"));
    }

    private Specification<User> createSpecification(Role role) {
        return Specification.where((root, query, criteriaBuilder) -> {
            if (role == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("role"), role);
        });
    }

    private boolean isAdmin(Role role) {
        return role == Role.ROLE_ADMIN;
    }
}
