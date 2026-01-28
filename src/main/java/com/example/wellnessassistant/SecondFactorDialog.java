package com.example.wellnessassistant;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

/**
 * This SecondFactorDialog class handles the secondary authentication features like verifying users using Security Questions and CAPTCHA
 */
public class SecondFactorDialog {

    // Function to show the verification dialog
    public static boolean verify(UserAccount acc) {
        // Generates a random 3 digit CAPTCHA
        String captcha = CaptchaUtil.generateCaptcha();

        // Creates a dialog
        Dialog<Boolean> dialog = new Dialog<>();

        // Dialog Title
        dialog.setTitle("Verification Step");

        // Dialog Header
        dialog.setHeaderText("One more step to protect your privacy 🔒");

        // Adds a Verification Button
        ButtonType verifyBtn = new ButtonType("Verify", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(verifyBtn, ButtonType.CANCEL);

        // CAPTCHA input field
        TextField captchaField = new TextField();
        captchaField.setPromptText("Type CAPTCHA");

        // Security Question Answer input field
        TextField answerField = new TextField();
        answerField.setPromptText("Answer (not case-sensitive)");

        // Label to generated random CAPTCHA
        Label capLabel = new Label("CAPTCHA:  " + captcha);
        capLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #064E3B;");

        // Label to show user selected security question
        Label qLabel = new Label("Security Question:\n" + acc.securityQuestion());
        qLabel.setWrapText(true);

        // Grid Layout for alignment
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(18));

        // Label and input for security question answer
        grid.add(qLabel, 0, 0, 2, 1);
        grid.add(new Label("Answer:"), 0, 1);
        grid.add(answerField, 1, 1);

        // Label and input for CAPTCHA
        grid.add(capLabel, 0, 2, 2, 1);
        grid.add(new Label("CAPTCHA:"), 0, 3);
        grid.add(captchaField, 1, 3);

        // Add grid as Dialog Content
        dialog.getDialogPane().setContent(grid);

        // Changes dialog results into boolean
        dialog.setResultConverter(btn -> {
            if (btn != verifyBtn) return false;

            String ans = answerField.getText() == null ? "" : answerField.getText().trim().toLowerCase();
            String ansHash = PasswordHasher.sha256Base64(ans);

            // Compares Hashed answer with stored hashed answer
            boolean okAns = ansHash.equals(acc.securityAnswerHashBase64());

            // Compares entered CAPTCHA with generated one
            boolean okCap = captcha.equals(captchaField.getText() == null ? "" : captchaField.getText().trim());

            return okAns && okCap;
        });

        return dialog.showAndWait().orElse(false);
    }
}
