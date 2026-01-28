package com.example.wellnessassistant;

import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.UUID;

/**
 * This SessionManager class handles lightweight session data persistence
 */
public class SessionManager {

    // Initiates the file path where the .txt file is kept (mainly user home path)
    private final Path TOKEN_FILE = Paths.get(System.getProperty("user.home"), ".wellness_remember.txt");

    // Function to keep remember me token for logged in users
    public void rememberUser(UserAccount user) {
        // Very Simple simulation of token storage for demo purposes
        String token = user.username() + "|" + UUID.randomUUID();
        try {
            Files.writeString(TOKEN_FILE, token, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (Exception ignored) {}
    }

    // Function to attempt auto login with the stored token data
    public UserAccount tryAutoLogin(UserStore store) {

        // auto login stops if no token present
        if (!Files.exists(TOKEN_FILE)) return null;

        try {
            // reads content from file
            String s = Files.readString(TOKEN_FILE, StandardCharsets.UTF_8).trim();

            // Stops auto login if format not valid
            if (s.isBlank() || !s.contains("|")) return null;

            // extracts username
            String username = s.split("\\|", -1)[0];

            // Search user in the user store
            return store.findUser(username);
        } catch (Exception ignored) {}
        return null;
    }

    // Function to remove the remember me token
    public void clearRememberMe() {
        try {
            Files.deleteIfExists(TOKEN_FILE);
        } catch (Exception ignored) {}
    }
}
