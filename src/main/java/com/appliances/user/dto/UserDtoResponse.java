package com.appliances.user.dto;

import com.appliances.user.model.Role;
import lombok.Data;

@Data
public class UserDtoResponse {
    private Long id;
    private String name;
    private String email;
    private Role role;
}
