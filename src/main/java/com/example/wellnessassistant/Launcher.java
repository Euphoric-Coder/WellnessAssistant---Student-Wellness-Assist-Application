package com.example.wellnessassistant;

import javafx.application.Application;

public class Launcher {
    public static void main(String[] args) {

        // Launches the SecureWellnessAssistant App (i.e the security layer first and then if authenticated or session token present then the actual app)
        Application.launch(SecureWellnessAssistant.class, args);
    }
}
