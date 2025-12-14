package com.pragma.powerup.infrastructure.configuration;

import com.pragma.powerup.domain.api.ISmsServicesPort;
import com.pragma.powerup.domain.spi.ISmsGatewayPort;
import com.pragma.powerup.domain.usecase.SmsUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class BeanConfiguration {
    @Bean
    public ISmsServicesPort smsServicePort(ISmsGatewayPort smsGatewayPort) {
        return new SmsUseCase(smsGatewayPort);
    }

}