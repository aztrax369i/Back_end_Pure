package com.pure.api.config;

import com.pure.api.model.*;
import com.pure.api.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.Locale;

// Prepara roles, catalogos base y la cuenta de administrador al arrancar
@Component
@ConditionalOnProperty(name = "pure.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final GenderRepository genderRepository;
    private final GarmentTypeRepository garmentTypeRepository;
    private final CategoryRepository categoryRepository;
    private final MaterialRepository materialRepository;
    private final ColorRepository colorRepository;
    private final SizeRepository sizeRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${pure.admin.email}")
    private String adminEmail;

    // Se toma de la variable de entorno PURE_ADMIN_PASSWORD
    @Value("${pure.admin.password:}")
    private String adminPassword;

    public DataInitializer(RoleRepository roleRepository, UserRepository userRepository,
                           GenderRepository genderRepository, GarmentTypeRepository garmentTypeRepository,
                           CategoryRepository categoryRepository, MaterialRepository materialRepository,
                           ColorRepository colorRepository, SizeRepository sizeRepository,
                           PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.genderRepository = genderRepository;
        this.garmentTypeRepository = garmentTypeRepository;
        this.categoryRepository = categoryRepository;
        this.materialRepository = materialRepository;
        this.colorRepository = colorRepository;
        this.sizeRepository = sizeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        RoleModel adminRole = ensureRole(RoleName.ADMIN, "Administra catálogo, inventario y pedidos");
        ensureRole(RoleName.CLIENT, "Compra en la tienda en línea");
        seedCatalogs();
        ensureAdmin(adminRole);
    }

    private RoleModel ensureRole(String name, String description) {
        return roleRepository.findByName(name)
                .orElseGet(() -> roleRepository.save(new RoleModel(name, description)));
    }

    // Catalogos minimos solo cuando la tabla esta vacia, despues los gestiona el panel
    private void seedCatalogs() {
        if (genderRepository.count() == 0) {
            for (String name : new String[]{"Hombre", "Mujer", "Maternidad", "Unisex"}) {
                genderRepository.save(new GenderModel(name));
            }
        }
        if (garmentTypeRepository.count() == 0) {
            for (String name : new String[]{"Filipina", "Pantalones", "Prendas de abrigo"}) {
                garmentTypeRepository.save(new GarmentTypeModel(name));
            }
        }
        if (categoryRepository.count() == 0) {
            categoryRepository.save(new CategoryModel("Clínico", "Uniformes para consulta y atención diaria"));
            categoryRepository.save(new CategoryModel("Quirúrgico", "Uniformes para quirófano y áreas estériles"));
            categoryRepository.save(new CategoryModel("Hospitalidad", "Uniformes para recepción y servicio"));
            categoryRepository.save(new CategoryModel("Ejecutivo", "Prendas formales para dirección médica"));
        }
        if (materialRepository.count() == 0) {
            materialRepository.save(new MaterialModel("Tela anti-fluidos", "Poliéster con acabado repelente"));
            materialRepository.save(new MaterialModel("Sarga stretch", "Poliéster, rayón y spandex"));
            materialRepository.save(new MaterialModel("Microfibra", "Poliéster de fibra fina"));
            materialRepository.save(new MaterialModel("Neopreno", "Tejido técnico con aislamiento"));
        }
        if (colorRepository.count() == 0) {
            colorRepository.save(new ColorModel("Blanco", "#FFFFFF"));
            colorRepository.save(new ColorModel("Negro", "#1D1D1F"));
            colorRepository.save(new ColorModel("Azul petróleo", "#1F4E5F"));
            colorRepository.save(new ColorModel("Azul marino", "#1F2A44"));
            colorRepository.save(new ColorModel("Verde botella", "#0B3D2E"));
            colorRepository.save(new ColorModel("Verde bandera", "#006847"));
            colorRepository.save(new ColorModel("Verde menta", "#98D7C2"));
            colorRepository.save(new ColorModel("Verde militar", "#4B5320"));
        }
        if (sizeRepository.count() == 0) {
            for (String name : new String[]{"XS", "S", "M", "L", "XL", "XXL"}) {
                sizeRepository.save(new SizeModel(name));
            }
        }
    }

    // Crea o corrige la cuenta de administrador sin exponer credenciales en el frontend
    private void ensureAdmin(RoleModel adminRole) {
        String email = adminEmail.strip().toLowerCase(Locale.ROOT);
        boolean hasPassword = adminPassword != null && !adminPassword.isBlank();
        UserModel admin = userRepository.findByEmail(email).orElse(null);

        if (admin == null) {
            String password = hasPassword ? adminPassword : randomPassword();
            admin = new UserModel();
            admin.setEmail(email);
            admin.setFirstName("Administrador");
            admin.setLastName("Pure");
            admin.setPassword(passwordEncoder.encode(password));
            admin.setRole(adminRole);
            admin.setActive(true);
            userRepository.save(admin);
            if (hasPassword) {
                log.info("Cuenta de administrador creada para {}", email);
            } else {
                log.warn("Cuenta de administrador creada para {} con contraseña temporal: {}", email, password);
                log.warn("Define PURE_ADMIN_PASSWORD para fijar una contraseña propia.");
            }
            return;
        }

        boolean changed = false;
        if (hasPassword && !passwordEncoder.matches(adminPassword, admin.getPassword())) {
            admin.setPassword(passwordEncoder.encode(adminPassword));
            changed = true;
        }
        if (admin.getRole() == null || !RoleName.ADMIN.equals(admin.getRole().getName())) {
            admin.setRole(adminRole);
            changed = true;
        }
        if (!admin.isActive()) {
            admin.setActive(true);
            changed = true;
        }
        if (changed) {
            userRepository.save(admin);
            log.info("Cuenta de administrador actualizada para {}", email);
        }
    }

    // Contrasena temporal con letras y numeros
    private String randomPassword() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789";
        SecureRandom random = new SecureRandom();
        StringBuilder value = new StringBuilder("Pure");
        for (int i = 0; i < 12; i++) {
            value.append(chars.charAt(random.nextInt(chars.length())));
        }
        return value.append(random.nextInt(10)).toString();
    }
}
