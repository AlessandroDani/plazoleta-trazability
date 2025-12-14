package com.pragma.powerup.infrastructure.configuration;

import com.pragma.powerup.domain.api.ITrazabilidadServicePort;
import com.pragma.powerup.domain.spi.ITrazabilidadPersistencePort;
import com.pragma.powerup.domain.usecase.TrazabilidadUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class BeanConfiguration {

    @Bean
    public ITrazabilidadServicePort trazabilidadServicePort(ITrazabilidadPersistencePort trazabilidadPersistencePort) {
        return new TrazabilidadUseCase(trazabilidadPersistencePort);
    }
}