package com.auth.system.controller;

import com.auth.system.dto.LoginRequestDTO;
import com.auth.system.dto.UserRegistrationDTO;
import com.auth.system.entity.SecurityQuestion;
import com.auth.system.entity.User;
import com.auth.system.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Random;

@Controller
@RequestMapping("/auth")
public class AuthController {
    
    @Autowired
    private UserService userService;
    
    @GetMapping("/login")
    public String showLoginForm(Model model) {
        model.addAttribute("loginRequest", new LoginRequestDTO());
        return "login";
    }
    @PostMapping("/login")
    public String login(@ModelAttribute LoginRequestDTO loginRequest, 
                       HttpSession session, 
                       Model model) {
        try {
            System.out.println("Intentando autenticar usuario: " + loginRequest.getUsername());
            
            User user = userService.authenticate(loginRequest.getUsername(), loginRequest.getPassword());
            session.setAttribute("user", user);
            
            System.out.println("Usuario autenticado: " + user.getUsername());
            
            // Seleccionar una pregunta de seguridad aleatoria
            List<SecurityQuestion> questions = userService.getUserSecurityQuestions(user);
            if (!questions.isEmpty()) {
                Random random = new Random();
                SecurityQuestion randomQuestion = questions.get(random.nextInt(questions.size()));
                session.setAttribute("securityQuestion", randomQuestion);
                System.out.println("Redirigiendo a verificación de seguridad");
                return "redirect:/auth/security-verification";
            }
            
            System.out.println("Redirigiendo al dashboard");
            return "redirect:/dashboard";
            
        } catch (RuntimeException e) {
            System.out.println("Error de autenticación: " + e.getMessage());
            model.addAttribute("error", "Credenciales incorrectas");
            model.addAttribute("loginRequest", new LoginRequestDTO());
            return "login";
        }
    }
    
    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("userRegistration", new UserRegistrationDTO());
        model.addAttribute("availableIcons", userService.getAvailableIcons());
        return "register";
    }
    
    @PostMapping("/register")
    public String register(@ModelAttribute UserRegistrationDTO userRegistration, 
                          Model model, 
                          RedirectAttributes redirectAttributes) {
        try {
            userService.registerUser(userRegistration);
            redirectAttributes.addFlashAttribute("success", "Usuario registrado exitosamente");
            return "redirect:/auth/login";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("availableIcons", userService.getAvailableIcons());
            return "register";
        }
    }
    
    @GetMapping("/security-verification")
    public String showSecurityVerification(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        SecurityQuestion question = (SecurityQuestion) session.getAttribute("securityQuestion");
        
        if (user == null || question == null) {
            return "redirect:/auth/login";
        }
        
        model.addAttribute("securityQuestion", question.getQuestion());
        return "security-verification";
    }
    
    @PostMapping("/security-verification")
    public String verifySecurityAnswer(@RequestParam String answer, 
                                      HttpSession session, 
                                      Model model) {
        User user = (User) session.getAttribute("user");
        SecurityQuestion question = (SecurityQuestion) session.getAttribute("securityQuestion");
        
        if (user == null || question == null) {
            return "redirect:/auth/login";
        }
        
        boolean isCorrect = userService.verifySecurityAnswer(user, question.getQuestion(), answer);
        
        if (isCorrect) {
            session.removeAttribute("securityQuestion");
            return "redirect:/dashboard";
        } else {
            model.addAttribute("error", "Respuesta incorrecta. Intente nuevamente.");
            model.addAttribute("securityQuestion", question.getQuestion());
            return "security-verification";
        }
    }
    
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/auth/login";
    }
}