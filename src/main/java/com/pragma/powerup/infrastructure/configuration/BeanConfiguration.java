package com.pragma.powerup.infrastructure.configuration;

import com.pragma.powerup.domain.api.ITraceabilityServicePort;
import com.pragma.powerup.domain.spi.ITokenPort;
import com.pragma.powerup.domain.spi.ITraceabilityPersistencePort;
import com.pragma.powerup.domain.usecase.TraceabilityUseCase;
import com.pragma.powerup.infrastructure.out.mongodb.adapter.TraceabilityMongodbAdapter;
import com.pragma.powerup.infrastructure.out.security.adapter.TokenAdapter;
import com.pragma.powerup.infrastructure.out.mongodb.mapper.ITraceabilityEntityMapper;
import com.pragma.powerup.infrastructure.out.mongodb.repository.ITraceabilityCustomRepository;
import com.pragma.powerup.infrastructure.out.mongodb.repository.ITraceabilityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class BeanConfiguration {
    private final ITraceabilityRepository traceabilityRepository;
    private final ITraceabilityCustomRepository  traceabilityCustomRepository;
    private final ITraceabilityEntityMapper traceabilityEntityMapper;

    @Bean
    public ITraceabilityServicePort trazabilidadServicePort(ITraceabilityPersistencePort traceabilityPersistencePort, ITokenPort tokenPort) {
        return new TraceabilityUseCase(traceabilityPersistencePort, tokenPort);
    }

    @Bean
    public ITraceabilityPersistencePort traceabilityPersistencePort() {
        return new TraceabilityMongodbAdapter(traceabilityRepository, traceabilityCustomRepository, traceabilityEntityMapper);
    }

    @Bean
    public ITokenPort tokenPort() {
        return new TokenAdapter();
    }
}