package com.auth.system.service;

import com.auth.system.dto.UserRegistrationDTO;
import com.auth.system.entity.SecurityQuestion;
import com.auth.system.entity.User;
import com.auth.system.repository.SecurityQuestionRepository;
import com.auth.system.repository.UserRepository;

import jakarta.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private SecurityQuestionRepository securityQuestionRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    private final List<String> AVAILABLE_ICONS = Arrays.asList(
        "🐶", "🐱", "🐭", "🐹", "🐰", "🦊", "🐻", "🐼", "🐨", "🐯",
        "🦁", "🐮", "🐷", "🐸", "🐵", "🐔", "🐧", "🐦", "🐤", "🦄"
    );
    
    public List<String> getAvailableIcons() {
        return AVAILABLE_ICONS;
    }
    
    @Transactional
    public User registerUser(UserRegistrationDTO registrationDTO) {
        // Verificar si el usuario ya existe
        if (userRepository.existsByUsername(registrationDTO.getUsername())) {
            throw new RuntimeException("El nombre de usuario ya está en uso");
        }
        
        if (userRepository.existsByEmail(registrationDTO.getEmail())) {
            throw new RuntimeException("El email ya está registrado");
        }
        
        // Verificar que las contraseñas coincidan
        if (!registrationDTO.getPassword().equals(registrationDTO.getConfirmPassword())) {
            throw new RuntimeException("Las contraseñas no coinciden");
        }
        
        // Crear nuevo usuario
        User user = new User();
        user.setUsername(registrationDTO.getUsername());
        user.setEmail(registrationDTO.getEmail());
        user.setPassword(passwordEncoder.encode(registrationDTO.getPassword()));
        user.setSelectedIcon(registrationDTO.getSelectedIcon());
        
        // Guardar usuario
        User savedUser = userRepository.save(user);
        
        // Guardar preguntas de seguridad
        if (registrationDTO.getSecurityQuestions() != null) {
            int order = 1;
            for (var questionDTO : registrationDTO.getSecurityQuestions()) {
                SecurityQuestion question = new SecurityQuestion();
                question.setUser(savedUser);
                question.setQuestion(questionDTO.getQuestion());
                question.setAnswer(passwordEncoder.encode(questionDTO.getAnswer().toLowerCase().trim()));
                question.setQuestionOrder(order++);
                securityQuestionRepository.save(question);
            }
        }
        
        return savedUser;
    }
    
    public User authenticate(String username, String password) {
        System.out.println("Buscando usuario: " + username);
        
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> {
                System.out.println("Usuario no encontrado: " + username);
                return new RuntimeException("Usuario no encontrado");
            });
        
        System.out.println("Usuario encontrado: " + user.getUsername());
        System.out.println("Contraseña almacenada (hash): " + user.getPassword());
        System.out.println("Contraseña proporcionada: " + password);
        
        if (!passwordEncoder.matches(password, user.getPassword())) {
            System.out.println("Contraseña incorrecta para usuario: " + username);
            throw new RuntimeException("Contraseña incorrecta");
        }
        
        if (!user.isEnabled()) {
            System.out.println("Usuario deshabilitado: " + username);
            throw new RuntimeException("Usuario deshabilitado");
        }
        
        System.out.println("Autenticación exitosa para: " + username);
        return user;
    }
    
    public boolean verifySecurityAnswer(User user, String question, String answer) {
        return securityQuestionRepository.findByUser(user).stream()
            .filter(q -> q.getQuestion().equals(question))
            .findFirst()
            .map(q -> passwordEncoder.matches(answer.toLowerCase().trim(), q.getAnswer()))
            .orElse(false);
    }
    
    public List<SecurityQuestion> getUserSecurityQuestions(User user) {
        return securityQuestionRepository.findByUser(user);
    }
    
}