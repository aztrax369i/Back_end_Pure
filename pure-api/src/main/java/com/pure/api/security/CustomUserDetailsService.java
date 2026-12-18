package com.pure.api.security;

import com.pure.api.repository.UserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    // Dependencia para consultar los usuarios en MySQL
    private final UserRepository repository;

    // Inyeccion de dependencias mediante constructor
    public CustomUserDetailsService(UserRepository repository) {
        this.repository = repository;
    }

    // Spring Security usa este metodo en cada peticion con Basic Auth
    @Override
    public UserDetails loadUserByUsername(String username) {
        String email = username == null ? "" : username.strip().toLowerCase(Locale.ROOT);

        var account = repository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

        // El rol ADMIN o CLIENTE se convierte en ROLE_ADMIN o ROLE_CLIENTE
        return User.withUsername(account.getEmail())
                .password(account.getPassword())
                .roles(account.getRole().getName())
                .disabled(!account.isActive())
                .build();
    }
}
