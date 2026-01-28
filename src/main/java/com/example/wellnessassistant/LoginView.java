package com.example.wellnessassistant;

import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.util.function.Consumer;

/**
 This class is responsible for the entire authentication UI.
 It includes username or password login with secondary authentication factor.
 */
public class LoginView {

    // To store users
    private final UserStore userStore;

    // Handles remember me feature session tokens
    private final SessionManager sessionManager;

    // Used to switch to registration screen
    private final Runnable onGoRegister;

    // Used when login is successfull
    private final Consumer<UserAccount> onLoginSuccess;

    // Counts failed login attempts
    private int failCount = 0;

    // stores time until which login will be locked after failed attempts
    private long lockedUntilMs = 0;

    // Constructor to initialise required dependencies
    public LoginView(UserStore userStore,
                     SessionManager sessionManager,
                     Runnable onGoRegister,
                     Consumer<UserAccount> onLoginSuccess) {
        this.userStore = userStore;
        this.sessionManager = sessionManager;
        this.onGoRegister = onGoRegister;
        this.onLoginSuccess = onLoginSuccess;
    }

    // Used to build the logic scene
    public Scene buildScene() {

        // Container for centering the login UI card
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: #ECFDF5;");

        // Card Container (main)
        VBox card = new VBox(14);
        card.setPadding(new Insets(22));
        card.setMaxWidth(520);
        card.setAlignment(Pos.CENTER_LEFT);

        // Sets the card style
        card.setStyle("""
            -fx-background-color: white;
            -fx-background-radius: 22;
            -fx-border-color: rgba(6,78,59,0.12);
            -fx-border-radius: 22;
        """);
        card.setEffect(new DropShadow(18, Color.rgb(6, 78, 59, 0.15)));

        // Sets title label
        Label title = new Label("Wellness Assistant Login");
        title.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 22));
        title.setTextFill(Color.web("#065F46"));

        // Notice for data handling
        Label notice = new Label("""
                Privacy Notice:
                Your wellness chats are stored only locally in this demo app.
                Passwords are stored as secure hashes. We do not store plain text passwords.
                """);
        notice.setWrapText(true);
        notice.setFont(Font.font("System", 13));
        notice.setTextFill(Color.web("#064E3B"));

        // Username input field
        TextField username = new TextField();
        username.setPromptText("Username");
        styleInput(username);

        // Password input field
        PasswordField password = new PasswordField();
        password.setPromptText("Password");
        styleInput(password);

        // Remember me checkbox
        CheckBox remember = new CheckBox("Remember me");
        remember.setTextFill(Color.web("#064E3B"));

        // Error label
        Label error = new Label();
        error.setTextFill(Color.web("#DC2626"));
        error.setFont(Font.font("System", FontWeight.BOLD, 13));

        // Login button
        Button loginBtn = primary("Login");

        // Account Registration Button
        Button registerBtn = secondary("Create new account");

        // Login button action handling
        loginBtn.setOnAction(e -> {

            // clear error message
            error.setText("");

            // checks if account was temporary locked or not
            if (isLocked()) {
                error.setText("Too many failed attempts. Try again in a moment.");
                return;
            }

            // Reads user inputs for username and password
            String u = username.getText().trim();
            String p = password.getText();

            // Checks for valid inputs
            if (u.isBlank() || p.isBlank()) {
                error.setText("Please enter username and password.");
                return;
            }

            // Find user
            UserAccount acc = userStore.findUser(u);

            // Checks password using hashing
            boolean passOk = (acc != null) && PasswordHasher.verifyPassword(p, acc.saltBase64(), acc.passwordHashBase64());

            // Takes care of invalid credentials
            if (!passOk) {
                failCount++;
                if (failCount >= 5) lockFor30Seconds();
                error.setText("Invalid credentials."); // secure error
                pulse(loginBtn);
                return;
            }

            // CAPTCHA and security questions
            boolean ok2 = SecondFactorDialog.verify(acc);
            if (!ok2) {
                failCount++;
                if (failCount >= 5) lockFor30Seconds();
                error.setText("Verification failed. Please try again.");
                return;
            }

            // Reset account lock condition on success
            failCount = 0;
            lockedUntilMs = 0;

            // Stores session token if remember me checkbox is selected
            if (remember.isSelected()) {
                sessionManager.rememberUser(acc);
            } else {
                sessionManager.clearRememberMe();
            }

            // Calls Login Success
            onLoginSuccess.accept(acc);
        });

        // Goes to Create Account page
        registerBtn.setOnAction(e -> onGoRegister.run());

        // Layout for form
        VBox form = new VBox(10,
                label("Username"), username,
                label("Password"), password,
                remember,
                new HBox(10, loginBtn, registerBtn),
                error
        );

        card.getChildren().addAll(title, notice, form);
        root.getChildren().add(card);

        return new Scene(root, 560, 560);
    }

    // Function to check account is locked or not
    private boolean isLocked() {
        return System.currentTimeMillis() < lockedUntilMs;
    }

    // Locks login for 30 minutes
    private void lockFor30Seconds() {
        lockedUntilMs = System.currentTimeMillis() + 30_000;
        failCount = 0; // reset counter after lock
    }

    // Function for Form label
    private Label label(String t) {
        Label l = new Label(t);
        l.setFont(Font.font("System", FontWeight.BOLD, 14));
        l.setTextFill(Color.web("#064E3B"));
        return l;
    }

    // For styling of the input fields
    private void styleInput(TextField tf) {
        tf.setStyle("""
            -fx-background-radius: 16;
            -fx-border-radius: 16;
            -fx-padding: 10 12;
            -fx-font-size: 14px;
        """);
    }

    // Function for primary button
    private Button primary(String t) {
        Button b = new Button(t);
        b.setFont(Font.font("System", FontWeight.BOLD, 14));
        b.setStyle("""
            -fx-background-color: #10B981;
            -fx-text-fill: white;
            -fx-background-radius: 16;
            -fx-padding: 10 14;
            -fx-cursor: hand;
        """);
        b.setOnMouseEntered(e -> b.setStyle("""
            -fx-background-color: #059669;
            -fx-text-fill: white;
            -fx-background-radius: 16;
            -fx-padding: 10 14;
            -fx-cursor: hand;
        """));
        b.setOnMouseExited(e -> b.setStyle("""
            -fx-background-color: #10B981;
            -fx-text-fill: white;
            -fx-background-radius: 16;
            -fx-padding: 10 14;
            -fx-cursor: hand;
        """));
        return b;
    }

    // Function for secondary button
    private Button secondary(String t) {
        Button b = new Button(t);
        b.setFont(Font.font("System", FontWeight.BOLD, 14));
        b.setStyle("""
            -fx-background-color: rgba(6,78,59,0.08);
            -fx-text-fill: #064E3B;
            -fx-background-radius: 16;
            -fx-padding: 10 14;
            -fx-cursor: hand;
        """);
        return b;
    }

    // Animation for nice feedback
    private void pulse(Button n) {
        ScaleTransition st = new ScaleTransition(Duration.millis(120), n);
        st.setFromX(1);
        st.setToX(1.05);
        st.setAutoReverse(true);
        st.setCycleCount(2);
        st.play();
    }
}
