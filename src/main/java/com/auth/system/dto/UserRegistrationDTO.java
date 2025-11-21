package com.auth.system.dto;

import java.util.List;

public class UserRegistrationDTO {
    private String username;
    private String email;
    private String password;
    private String confirmPassword;
    private List<SecurityQuestionDTO> securityQuestions;
    private String selectedIcon;
    
    // Constructores
    public UserRegistrationDTO() {}
    
    // Getters y Setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
    
    public List<SecurityQuestionDTO> getSecurityQuestions() { return securityQuestions; }
    public void setSecurityQuestions(List<SecurityQuestionDTO> securityQuestions) { this.securityQuestions = securityQuestions; }
    
    public String getSelectedIcon() { return selectedIcon; }
    public void setSelectedIcon(String selectedIcon) { this.selectedIcon = selectedIcon; }
}