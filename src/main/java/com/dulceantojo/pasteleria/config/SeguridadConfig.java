package com.dulceantojo.pasteleria.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SeguridadConfig {

    @Bean
    public PasswordEncoder codificadorClave() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain cadenaFiltros(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(rutas -> rutas
                .requestMatchers("/", "/postres/catalogo", "/consultas/postres", "/registro/**",
                        "/login", "/acceso-denegado", "/error", "/css/**", "/js/**", "/img/**").permitAll()
                .requestMatchers("/carrito/**", "/pedidos/**").hasRole("CLIENTE")
                .requestMatchers("/postres/**", "/categorias/**", "/usuarios/**",
                        "/parametros/**", "/consultas/reporte").hasRole("ADMIN")
                .anyRequest().authenticated())
            .formLogin(login -> login
                .loginPage("/login")
                .defaultSuccessUrl("/", true)
                .permitAll())
            .logout(salida -> salida
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .permitAll())
            .exceptionHandling(errores -> errores.accessDeniedPage("/acceso-denegado"));
        return http.build();
    }
}
