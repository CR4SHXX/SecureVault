package com.securevault.service;

public class PasswordAnalyzer {

    public int calculateStrength(String password) {
        if (password == null || password.isEmpty()) return 0;
        
        int score = 0;
        
        // Length points
        int length = password.length();
        if (length < 8) score += 0;
        else if (length <= 11) score += 20;
        else if (length <= 15) score += 30;
        else score += 40;
        
        // Complexity points
        if (password.matches(".*[a-z].*")) score += 15;
        if (password.matches(".*[A-Z].*")) score += 15;
        if (password.matches(".*[0-9].*")) score += 15;
        if (password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*")) score += 15;
        
        return Math.min(score, 100);
    }
    
    public String getStrengthLabel(int score) {
        if (score < 26) return "Très faible";
        if (score < 51) return "Faible";
        if (score < 76) return "Moyen";
        if (score < 91) return "Fort";
        return "Très fort";
    }
}
