package com.bisoshi.karta.common.init;
/*

import com.bisoshi.karta.modules.auth.model.Role;
import com.bisoshi.karta.modules.auth.model.User;
import com.bisoshi.karta.modules.auth.repository.UserRepository;
import com.bisoshi.karta.security.PasswordEncoder;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@ApplicationScoped
@RequiredArgsConstructor
public class DataInitializer {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Transactional
    void onStart(@Observes StartupEvent event) {
        if (userRepository.findByEmail("admin@karta.com").isEmpty()) {
            User admin = new User();
            admin.setEmail("admin@karta.com");
            admin.setName("Admin User");
            admin.setPasswordHash(passwordEncoder.encode("admin123"));
            admin.setRole(Role.ADMIN);
            admin.setActive(true);
            
            userRepository.persist(admin);
            System.out.println("========================================");
            System.out.println("USUARIO ADMIN CREADO EXITOSAMENTE");
            System.out.println("Email: admin@karta.com");
            System.out.println("Password: admin123");
            System.out.println("========================================");
        } else {
            System.out.println("Usuario admin ya existe en la base de datos");
        }
    }
}

*/
