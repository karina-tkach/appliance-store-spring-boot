package com.appliances.user.model;

import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;

@Getter
public enum Role implements GrantedAuthority {
    ROLE_ADMIN("ADMIN"),
    ROLE_CLIENT("CLIENT"),
    ROLE_EMPLOYEE("EMPLOYEE");
    private final String name;

    Role(String name) {
        this.name = name;
    }

    @Override
    public String getAuthority() {
        return this.name();
    }
}
