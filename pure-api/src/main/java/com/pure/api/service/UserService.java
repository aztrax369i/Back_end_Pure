package com.pure.api.service;

import com.pure.api.dto.RegisterRequest;
import com.pure.api.exception.BadRequestException;
import com.pure.api.exception.EmailAlreadyExistsException;
import com.pure.api.exception.ResourceNotFoundException;
import com.pure.api.model.RoleModel;
import com.pure.api.model.RoleName;
import com.pure.api.model.UserModel;
import com.pure.api.repository.RoleRepository;
import com.pure.api.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    // Dominio interno que no se puede usar para cuentas de cliente
    @Value("${pure.security.reserved-domain:pure.mx}")
    private String reservedDomain;

    public UserService(UserRepository userRepository, RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Registra un cliente nuevo con la contrasena cifrada en BCrypt
    @Transactional
    public UserModel register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        if (email.endsWith("@" + reservedDomain.toLowerCase(Locale.ROOT))) {
            throw new BadRequestException("Este dominio es interno. Usa tu correo personal.", "email");
        }
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException();
        }
        // BCrypt rechaza contrasenas de mas de 72 bytes
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BadRequestException("La contraseña es demasiado larga.", "password");
        }

        RoleModel clientRole = roleRepository.findByName(RoleName.CLIENT)
                .orElseGet(() -> roleRepository.save(new RoleModel(RoleName.CLIENT, "Compra en la tienda en línea")));

        UserModel user = new UserModel();
        user.setFirstName(request.firstName().strip());
        user.setLastName(request.lastName().strip());
        user.setEmail(email);
        user.setPhone(request.phone() == null || request.phone().isBlank() ? null : request.phone().strip());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(clientRole);
        user.setActive(true);
        return userRepository.save(user);
    }

    // Usuario autenticado a partir del correo de Basic Auth
    @Transactional(readOnly = true)
    public UserModel findByEmail(String email) {
        return userRepository.findByEmail(normalizeEmail(email))
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado."));
    }

    // Respuesta neutra para no revelar que correos existen
    public void requestPasswordReset(String email) {
        String normalized = normalizeEmail(email);
        boolean exists = userRepository.existsByEmail(normalized);
        log.info("Solicitud de recuperación de contraseña recibida. Cuenta existente: {}", exists);
    }

    private String normalizeEmail(String email) {
        return email == null ? "" : email.strip().toLowerCase(Locale.ROOT);
    }
}
