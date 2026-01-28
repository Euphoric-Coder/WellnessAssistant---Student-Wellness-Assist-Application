package com.example.wellnessassistant;

import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/**
 * This serves as simple file based user DB
 */
public class UserStore {

    // List to store all the registered users
    private final List<UserAccount> users = new ArrayList<>();

    // File Path to store the user data in .txt format
    private final Path SAVE = Paths.get(System.getProperty("user.home"), ".wellness_users.txt");

    // Function to add user
    public void addUser(UserAccount u) {
        users.add(u);
    }

    // To find user by their usernames
    public UserAccount findUser(String username) {
        for (UserAccount u : users) {
            if (u.username().equalsIgnoreCase(username)) return u;
        }
        return null;
    }

    // Function to save all the registered users to local file
    public void save() {
        try {
            StringBuilder sb = new StringBuilder();

            // Changes each user into single escape line
            for (UserAccount u : users) {
                sb.append(escape(u.username())).append("|")
                        .append(escape(u.saltBase64())).append("|")
                        .append(escape(u.passwordHashBase64())).append("|")
                        .append(escape(u.securityQuestion())).append("|")
                        .append(escape(u.securityAnswerHashBase64()))
                        .append("\n");
            }

            // Write or overwrite the content to file
            Files.writeString(SAVE, sb.toString(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (Exception ignored) {}
    }

    // Function to load all users from the local file into memory
    public void load() {
        // Clear existing data
        users.clear();

        // If no file exist
        if (!Files.exists(SAVE)) return;

        // Reads each line and creates UserAccount Objects
        try {
            List<String> lines = Files.readAllLines(SAVE, StandardCharsets.UTF_8);
            for (String line : lines) {
                if (line.isBlank() || !line.contains("|")) continue;

                String[] p = line.split("\\|", -1);
                if (p.length < 5) continue;

                UserAccount u = new UserAccount(
                        unescape(p[0]),
                        unescape(p[1]),
                        unescape(p[2]),
                        unescape(p[3]),
                        unescape(p[4])
                );
                users.add(u);
            }
        } catch (Exception ignored) {}
    }

    // Function to escape special characters before saving
    private String escape(String s) {
        return s.replace("\\", "\\\\").replace("|", "\\|");
    }

    // Function to unescape special characters before processing from file
    private String unescape(String s) {
        return s.replace("\\|", "|").replace("\\\\", "\\");
    }
}
