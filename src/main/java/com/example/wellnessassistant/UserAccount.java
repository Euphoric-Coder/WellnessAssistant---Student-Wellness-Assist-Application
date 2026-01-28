package com.example.wellnessassistant;

/**
 * This record shows a single registered user in the app
 */
public record UserAccount(
        String username,
        String saltBase64,
        String passwordHashBase64,
        String securityQuestion,
        String securityAnswerHashBase64
) {}
