package com.example.wellnessassistant;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * This RegisterView class takes care of the user Registration UI
 */

public class RegisterView {

    // To Store users
    private final UserStore userStore;

    // To bring user back to login screen
    private final Runnable onBackToLogin;

    // Constructor
    public RegisterView(UserStore userStore, Runnable onBackToLogin) {
        this.userStore = userStore;
        this.onBackToLogin = onBackToLogin;
    }

    // Function to build the registration screen
    public Scene buildScene() {

        // Root container
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: #ECFDF5;");

        // Card container for registration form
        VBox card = new VBox(12);
        card.setPadding(new Insets(22));
        card.setMaxWidth(520);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setStyle("""
            -fx-background-color: white;
            -fx-background-radius: 22;
            -fx-border-color: rgba(6,78,59,0.12);
            -fx-border-radius: 22;
        """);

        // Title of screen
        Label title = new Label("Create a New Account");
        title.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 22));
        title.setTextFill(Color.web("#065F46"));

        // Text to explain security feature used
        Label helper = new Label("Passwords are stored securely (hashed). Choose a security question for extra verification.");
        helper.setWrapText(true);
        helper.setFont(Font.font("System", 13));
        helper.setTextFill(Color.web("#064E3B"));

        // Username input field
        TextField username = new TextField();
        username.setPromptText("Choose a username");
        styleInput(username);

        // Password input field
        PasswordField password = new PasswordField();
        password.setPromptText("Choose a password");
        styleInput(password);

        // Label to show password strength
        Label strength = new Label("Password strength: -");
        strength.setTextFill(Color.web("#064E3B"));
        strength.setFont(Font.font("System", FontWeight.BOLD, 13));

        // Updates password on data change in password field
        password.textProperty().addListener((obs, oldV, newV) -> {
            strength.setText("Password strength: " + PasswordPolicy.strengthLabel(newV));
            strength.setTextFill(PasswordPolicy.strengthColor(newV));
        });

        // Combobox dropdown for security questions
        ComboBox<String> question = new ComboBox<>();
        question.getItems().addAll(
                "What is your favorite color?",
                "What city were you born in?",
                "What is your pet name?",
                "What is your favorite food?"
        );
        question.setPromptText("Select a security question");
        question.setStyle("-fx-background-radius: 16; -fx-border-radius: 16;");

        // Security question answer input field
        TextField answer = new TextField();
        answer.setPromptText("Security answer (not case-sensitive)");
        styleInput(answer);

        // Label for error or validation messages
        Label error = new Label();
        error.setTextFill(Color.web("#DC2626"));
        error.setFont(Font.font("System", FontWeight.BOLD, 13));

        // Primary button
        Button create = new Button("Create Account");
        stylePrimary(create);

        // Secondary button
        Button back = new Button("Back to Login");
        styleSecondary(back);

        // Primary button action i.e. Account Creation
        create.setOnAction(e -> {

            // Clears previous messages
            error.setText("");

            // Reads user inputs
            String u = username.getText().trim();
            String p = password.getText();
            String q = question.getValue();
            String a = answer.getText().trim();

            // Validates fields
            if (u.isBlank() || p.isBlank() || q == null || a.isBlank()) {
                error.setText("Please fill all required fields.");
                return;
            }

            // Checks password following minimum requirements or not
            if (!PasswordPolicy.isStrongEnough(p)) {
                error.setText("Password is too weak. Use 8+ chars with letters + numbers.");
                return;
            }

            // Checks not duplicate username
            if (userStore.findUser(u) != null) {
                error.setText("Username is already taken.");
                return;
            }

            // Hashes Password
            PasswordHasher.HashResult hr = PasswordHasher.hashPassword(p);
            String ansHash = PasswordHasher.sha256Base64(a.toLowerCase());


            // Creates user account object
            UserAccount account = new UserAccount(
                    u,
                    hr.saltBase64(),
                    hr.hashBase64(),
                    q,
                    ansHash
            );

            // Saves user account
            userStore.addUser(account);
            userStore.save();

            // Success dialog
            Alert ok = new Alert(Alert.AlertType.INFORMATION, "Account created. Please login.", ButtonType.OK);
            ok.setHeaderText("Registration");
            ok.showAndWait();

            onBackToLogin.run();
        });

        // Handle back to login
        back.setOnAction(e -> onBackToLogin.run());

        // Arranging all elements
        VBox form = new VBox(10,
                label("Username"), username,
                label("Password"), password, strength,
                label("Security Question"), question,
                label("Security Answer"), answer,
                new HBox(10, create, back),
                error
        );

        // Adds UI elements to the card
        card.getChildren().addAll(title, helper, form);
        root.getChildren().add(card);

        return new Scene(root, 560, 620);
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
    private void stylePrimary(Button b) {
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
    }

    // Function for secondary button
    private void styleSecondary(Button b) {
        b.setFont(Font.font("System", FontWeight.BOLD, 14));
        b.setStyle("""
            -fx-background-color: rgba(6,78,59,0.08);
            -fx-text-fill: #064E3B;
            -fx-background-radius: 16;
            -fx-padding: 10 14;
            -fx-cursor: hand;
        """);
    }
}
