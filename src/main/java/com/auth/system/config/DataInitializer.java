package com.auth.system.config;

import com.auth.system.entity.User;
import com.auth.system.entity.SecurityQuestion;
import com.auth.system.repository.UserRepository;
import com.auth.system.repository.SecurityQuestionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SecurityQuestionRepository securityQuestionRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Crear usuario de prueba si no existe
        if (userRepository.findByUsername("1801256347").isEmpty()) {
            User user = new User();
            user.setUsername("1801256347");
            user.setEmail("usuario@test.com");
            user.setPassword(passwordEncoder.encode("12345678")); // Contraseña: 12345678
            user.setSelectedIcon("🐶");
            user.setRole("USER");
            
            User savedUser = userRepository.save(user);

            // Crear preguntas de seguridad
            SecurityQuestion q1 = new SecurityQuestion(savedUser, 
                "¿Cuál es el nombre de tu primera mascota?", 
                passwordEncoder.encode("max"), 1);
            
            SecurityQuestion q2 = new SecurityQuestion(savedUser, 
                "¿En qué ciudad naciste?", 
                passwordEncoder.encode("lima"), 2);
            
            SecurityQuestion q3 = new SecurityQuestion(savedUser, 
                "¿Cuál es tu color favorito?", 
                passwordEncoder.encode("azul"), 3);
            
            SecurityQuestion q4 = new SecurityQuestion(savedUser, 
                "¿Cómo se llamaba tu mejor amigo/a de la infancia?", 
                passwordEncoder.encode("carlos"), 4);

            securityQuestionRepository.saveAll(Arrays.asList(q1, q2, q3, q4));
            
            System.out.println("=== USUARIO CREADO AUTOMÁTICAMENTE ===");
            System.out.println("Usuario: 1801256347");
            System.out.println("Contraseña: 12345678");
            System.out.println("================================");
        }
        
        // También crear usuario admin
        if (userRepository.findByUsername("admin").isEmpty()) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@test.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setSelectedIcon("👑");
            admin.setRole("ADMIN");
            
            userRepository.save(admin);
        }
    }
}