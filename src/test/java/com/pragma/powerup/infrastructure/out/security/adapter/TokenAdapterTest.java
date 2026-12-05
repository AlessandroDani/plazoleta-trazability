package com.pragma.powerup.infrastructure.out.security.adapter;

import com.pragma.powerup.domain.model.RoleEnum;
import com.pragma.powerup.infrastructure.out.security.config.CustomUserDetails;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class TokenAdapterTest {

    private final TokenAdapter tokenAdapter = new TokenAdapter();

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void readsUserIdAndRoleFromAuthenticatedUser() {
        authenticate(8L, "ROLE_CLIENTE");

        assertEquals(8L, tokenAdapter.getUserId());
        assertEquals(RoleEnum.CLIENT, tokenAdapter.getUserRole());
    }

    @Test
    void mapsEmployeeRoleFromToken() {
        authenticate(4L, "ROLE_EMPLEADO");

        assertEquals(RoleEnum.EMPLOYEE, tokenAdapter.getUserRole());
    }

    @Test
    void returnsNullWhenThereIsNoAuthenticatedUser() {
        assertNull(tokenAdapter.getUserId());
        assertNull(tokenAdapter.getUserRole());
    }

    @Test
    void returnsNullRoleWhenRoleIsUnknown() {
        authenticate(8L, "ROLE_DESCONOCIDO");

        assertNull(tokenAdapter.getUserRole());
    }

    private void authenticate(Long id, String roleName) {
        List<GrantedAuthority> authorities = Collections.singletonList(new SimpleGrantedAuthority(roleName));
        CustomUserDetails user = new CustomUserDetails("usuario@mail.com", "", authorities, id, roleName);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(user, null, authorities));
    }
}
