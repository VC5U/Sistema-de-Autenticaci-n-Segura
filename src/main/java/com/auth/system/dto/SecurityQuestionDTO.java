package com.auth.system.dto;

public class SecurityQuestionDTO {
    private String question;
    private String answer;
    
    // Constructores
    public SecurityQuestionDTO() {}
    
    public SecurityQuestionDTO(String question, String answer) {
        this.question = question;
        this.answer = answer;
    }
    
    // Getters y Setters
    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }
    
    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }
}