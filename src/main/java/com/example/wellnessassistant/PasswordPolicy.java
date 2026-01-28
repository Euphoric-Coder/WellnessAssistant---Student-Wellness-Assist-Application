package com.example.wellnessassistant;

import javafx.scene.paint.Color;

/**
 This PasswordPolicy class will take care of the password validation rules
 */
public class PasswordPolicy {

    // Checks if any password match the minimum requirements
    public static boolean isStrongEnough(String p) {
        if (p == null) return false;
        if (p.length() < 8) return false;
        boolean hasLetter = p.chars().anyMatch(Character::isLetter);
        boolean hasDigit  = p.chars().anyMatch(Character::isDigit);
        return hasLetter && hasDigit;
    }

    // Check and return password strength
    public static String strengthLabel(String p) {
        if (p == null || p.isBlank()) return "-";
        if (p.length() < 6) return "Weak";
        if (p.length() < 8) return "Medium";
        boolean hasLetter = p.chars().anyMatch(Character::isLetter);
        boolean hasDigit  = p.chars().anyMatch(Character::isDigit);
        if (hasLetter && hasDigit) return "Strong";
        return "Medium";
    }

    // Function returns text color for different password strengths
    public static Color strengthColor(String p) {
        String s = strengthLabel(p);
        return switch (s) {
            case "Weak" -> Color.web("#DC2626");
            case "Medium" -> Color.web("#D97706");
            case "Strong" -> Color.web("#059669");
            default -> Color.web("#064E3B");
        };
    }
}
