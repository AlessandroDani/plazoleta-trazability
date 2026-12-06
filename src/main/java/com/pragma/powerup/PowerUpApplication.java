package com.pragma.powerup;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

// Este servicio no autentica usuarios: solo valida el JWT que emite plazoleta-users (ver JwtFilter).
// Sin esta exclusión Spring Boot crearía un usuario en memoria con una contraseña generada.
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class PowerUpApplication {

	public static void main(String[] args) {
		SpringApplication.run(PowerUpApplication.class, args);
	}

}
