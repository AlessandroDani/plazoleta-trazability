package com.pragma.powerup.infrastructure.out.security.config;

import com.pragma.powerup.domain.model.RoleEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class WebSecurityConfig {

    private final JwtFilter jwtFilter;
    private final CustomAccessDeniedHandler customAccessDeniedHandler;
    private static final String CLIENT = RoleEnum.CLIENT.getDbName();
    private static final String OWNER = RoleEnum.OWNER.getDbName();
    private static final String EMPLOYEE = RoleEnum.EMPLOYEE.getDbName();

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf().disable()
                .cors().and()
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS).and()
                .exceptionHandling()
                .accessDeniedHandler(customAccessDeniedHandler)
                .and()
                .authorizeRequests()
                .antMatchers(HttpMethod.POST, "/api/trazabilidad").hasAnyRole(CLIENT, EMPLOYEE)
                .antMatchers(HttpMethod.GET, "/api/trazabilidad/{id}").hasRole(CLIENT)
                .antMatchers(HttpMethod.GET, "/api/trazabilidad/empleados/ranking/{restaurantId}").hasRole(OWNER)
                .antMatchers(HttpMethod.GET, "/api/trazabilidad/eficiencia/pedidos/{restaurantId}").hasRole(OWNER)
                .antMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                .anyRequest()
                .authenticated()
                .and()
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }
}
