package com.portaldemo.config;

import com.portaldemo.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                // JWT não usa sessão nem formulário -> CSRF pode ficar desabilitado para API
                .csrf(csrf -> csrf.disable())

                // JWT = stateless (não guarda sessão no servidor)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())

                // Regras de acesso
                .authorizeHttpRequests(auth -> auth
                        // Rotas públicas
                        .requestMatchers("/api/auth/login", "/api/auth/cadastro", "/api/auth/cadastro-cliente").permitAll()
                        .requestMatchers("/", "/index.html", "/styles.css", "/app.js", "/manifest.webmanifest", "/sw.js", "/icon.svg", "/topo-demo-portal.png", "/fornecedor-logo.png", "/portal-icon.png", "/portal-icon.png", "/acesso-cliente.html", "/instalar-app.html", "/favicon.ico").permitAll()
                        .requestMatchers("/api/convites/**").hasRole("SUPPLIER_ADMIN")
                        .requestMatchers("/api/usuarios/**").hasRole("SUPPLIER_ADMIN")

                        // Todo o resto exige login (JWT)
                        .anyRequest().authenticated()
                )

                // Nosso filtro JWT deve rodar antes do filtro padrão de login/senha
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}









