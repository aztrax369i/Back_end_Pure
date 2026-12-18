package com.pure.api.config;

import com.pure.api.model.RoleName;
import com.pure.api.security.JsonAccessDeniedHandler;
import com.pure.api.security.JsonAuthenticationEntryPoint;
import jakarta.servlet.DispatcherType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
public class SecurityConfig {

    // Origenes del frontend separados por coma
    @Value("${pure.cors.allowed-origins}")
    private String allowedOrigins;

    // Codificador BCrypt para guardar y comparar contrasenas
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // CORS para que el frontend en Live Server pueda llamar a la API
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(Arrays.stream(allowedOrigins.split(","))
                .map(String::strip)
                .filter(origin -> !origin.isEmpty())
                .toList());
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        cors.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept", "X-Requested-With"));
        cors.setExposedHeaders(List.of("Location"));
        // Las credenciales viajan en el encabezado Authorization, no en cookies
        cors.setAllowCredentials(false);
        cors.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", cors);
        return source;
    }

    // Reglas de acceso de la API
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   JsonAuthenticationEntryPoint entryPoint,
                                                   JsonAccessDeniedHandler accessDeniedHandler) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                // Sin cookies de sesion: cada peticion envia Basic Auth, por eso CSRF no aplica
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .requestCache(AbstractHttpConfigurer::disable)

                .authorizeHttpRequests(auth -> auth

                        // Permitimos procesar los errores de la aplicacion
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()

                        // Peticiones previas de CORS
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        .requestMatchers(HttpMethod.GET,
                                "/",
                                "/index.html",
                                "/favicon.ico",
                                "/assets/**",
                                "/assets.images/**",
                                "/components/**",
                                "/css/**",
                                "/docs/**",
                                "/js/**",
                                "/pages/**"
                        ).permitAll()

                        // Consultas publicas de la tienda
                        .requestMatchers(HttpMethod.GET,
                                "/api/v1/hello",
                                "/api/v1/products",
                                "/api/v1/products/**",
                                "/api/v1/catalogs"
                        ).permitAll()

                        // Registro, recuperacion de contrasena y contacto son publicos
                        .requestMatchers(HttpMethod.POST,
                                "/api/v1/auth/register",
                                "/api/v1/auth/password-reset",
                                "/api/v1/contact"
                        ).permitAll()

                        // Solo ADMIN entra al panel
                        .requestMatchers("/api/v1/admin/**").hasRole(RoleName.ADMIN)

                        // Cualquier usuario con sesion
                        .requestMatchers(HttpMethod.GET, "/api/v1/auth/me").authenticated()
                        .requestMatchers("/api/v1/cart", "/api/v1/cart/**").authenticated()
                        .requestMatchers("/api/v1/orders", "/api/v1/orders/**").authenticated()
                        .requestMatchers("/api/v1/payments", "/api/v1/payments/**").authenticated()

                        // Denegamos cualquier otra peticion no contemplada
                        .anyRequest().denyAll()
                )

                // Basic Auth con respuestas JSON propias
                .httpBasic(basic -> basic.authenticationEntryPoint(entryPoint))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(entryPoint)
                        .accessDeniedHandler(accessDeniedHandler));

        return http.build();
    }
}
