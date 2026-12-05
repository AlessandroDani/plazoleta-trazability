package com.pragma.powerup.domain.spi;

import com.pragma.powerup.domain.model.RoleEnum;

public interface ITokenPort {
    Long getUserId();

    RoleEnum getUserRole();
}
