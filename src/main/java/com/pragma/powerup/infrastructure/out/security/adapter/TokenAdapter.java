package com.pragma.powerup.infrastructure.out.security.adapter;

import com.pragma.powerup.domain.model.RoleEnum;
import com.pragma.powerup.domain.spi.ITokenPort;
import com.pragma.powerup.infrastructure.out.security.config.CustomUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Arrays;

public class TokenAdapter implements ITokenPort {

    private static final String ROLE_PREFIX = "ROLE_";

    @Override
    public Long getUserId() {
        CustomUserDetails user = getAuthenticatedUser();
        return user != null ? user.getId() : null;
    }

    @Override
    public RoleEnum getUserRole() {
        CustomUserDetails user = getAuthenticatedUser();
        if (user == null || user.getRoleName() == null) {
            return null;
        }
        String roleName = user.getRoleName().replace(ROLE_PREFIX, "");
        return Arrays.stream(RoleEnum.values())
                .filter(role -> role.getDbName().equals(roleName))
                .findFirst()
                .orElse(null);
    }

    private CustomUserDetails getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails)) {
            return null;
        }
        return (CustomUserDetails) authentication.getPrincipal();
    }
}
