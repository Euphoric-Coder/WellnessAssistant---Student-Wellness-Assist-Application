package com.example.wellnessassistant;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Main launcher for the Wellness Assistant app responsible for navigation between Login, Register and main app content (after auth).
 */
public class SecureWellnessAssistant extends Application {

    // Reference for main app page
    private Stage primaryStage;

    // For user storage and handling or loading them
    private UserStore userStore;

    // For handling remember me feature
    private SessionManager sessionManager;

    // Calls this method when the app starts
    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        // Initialize store and loads the users
        userStore = new UserStore();
        userStore.load();

        // Remember me feature session manager
        sessionManager = new SessionManager();

        // Tries to auto login
        UserAccount remembered = sessionManager.tryAutoLogin(userStore);
        if (remembered != null) {
            showWellnessApp(remembered);
        } else {
            showLogin();
        }

        // Shows the window
        primaryStage.show();
    }

    // Shows the login page
    private void showLogin() {
        LoginView loginView = new LoginView(
                userStore,
                sessionManager,
                this::showRegister,
                this::showWellnessApp
        );

        primaryStage.setTitle("Secure Wellness Assistant — Login");
        primaryStage.setScene(loginView.buildScene());
    }

    // Shows the register page
    private void showRegister() {
        RegisterView reg = new RegisterView(userStore, this::showLogin);

        primaryStage.setTitle("Secure Wellness Assistant — Register");
        primaryStage.setScene(reg.buildScene());
    }

    // Shows wellness app after successful authentication
    private void showWellnessApp(UserAccount user) {
        WellnessAssistantView view = new WellnessAssistantView(
                // To authenticate user
                user,
                // HostService is passed from application
                getHostServices(),
                () -> {
                    // clears any stored token
                    sessionManager.clearRememberMe();
                    showLogin();
                }
        );

        // Updates window title to show the logged in user
        primaryStage.setTitle("Student Wellness Assistant — " + user.username());
        primaryStage.setScene(view.buildScene());
    }

    public static void main(String[] args) {
        launch(args);
    }
}
