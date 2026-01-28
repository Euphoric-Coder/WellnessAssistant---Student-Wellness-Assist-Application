package com.example.wellnessassistant;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.application.HostServices;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.util.Random;

/**
 * Wellness App UI after successful authentication of user
 */
public class WellnessAssistantView {

    // Stores currently authenticated user
    private final UserAccount user;

    // Handling logout and return to login page
    private final Runnable onLogout;

    // HostServices instance
    private final HostServices hostServices;

    // Constructor
    public WellnessAssistantView(UserAccount user, HostServices hostServices, Runnable onLogout) {
        this.user = user;
        this.onLogout = onLogout;
        this.hostServices = hostServices;
    }

    private VBox chatBox;

    private TextField inputField;

    private Label moodCard, topicCard, countCard;

    // Default values
    private String currentMood = "🙂 Okay";
    private String lastTopic = "None";
    private int messageCount = 0;

    // Stack for switching between chat, mood tracker and resources section
    private StackPane mainStack;
    private Node chatView, moodView, resourceView;

    // Data series for mood chart
    private XYChart.Series<String, Number> moodSeries;
    private int moodIndex = 0;

    // Used in generating random quotes
    private final Random random = new Random();

    // Quotes for motivations
    private static final String[] QUOTES = {
            "You are stronger than you think.",
            "Progress over perfection.",
            "One step at a time.",
            "Your wellbeing matters.",
            "You’re doing better than you realize."
    };

    // Funtion to build and return the complete Wellness App
    public Scene buildScene() {

        // Root layout
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #ECFDF5;");

        // Places the left navbar to the left
        root.setLeft(sidebar());

        // Places main content to the center
        root.setCenter(mainContent());

        Scene scene = new Scene(root, 1000, 650);

        // Welcome message
        addBotMessage("""
                👋 Welcome, %s!

                I’m your Student Wellness Assistant 🌿
                You can talk to me about stress, anxiety,
                meditation, counselling, or motivation.
                """.formatted(user.username()));

        return scene;
    }

    // Left Navbar design
    private Node sidebar() {
        VBox bar = new VBox(18);
        bar.setPadding(new Insets(24));
        bar.setPrefWidth(240);
        bar.setStyle("-fx-background-color: #064E3B;");

        // App title
        Label title = new Label("Wellness");
        title.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 22));
        title.setTextFill(Color.web("#ECFDF5"));

        Label sub = new Label("Assistant");
        sub.setTextFill(Color.web("#A7F3D0"));

        // Logged in username
        Label auth = new Label("🔒 Logged in as: " + user.username());
        auth.setTextFill(Color.web("#D1FAE5"));
        auth.setStyle("-fx-font-size: 12px;");

        // Nav buttons
        Button chatBtn = navButton("💬 Chat", () -> showView(chatView));
        Button moodBtn = navButton("📊 Mood Tracker", () -> showView(moodView));
        Button resBtn  = navButton("🔗 Resources", () -> showView(resourceView));

        // Logout button style
        Button logout = navButton("🚪 Logout", onLogout);
        logout.setStyle("""
                -fx-background-color: rgba(220,38,38,0.22);
                -fx-text-fill: white;
                -fx-background-radius: 14;
                -fx-padding: 10 14;
                -fx-cursor: hand;
        """);
        logout.setOnMouseEntered(e -> {
            logout.setStyle("""
                -fx-background-color: rgba(220,38,38,0.35);
                -fx-text-fill: white;
                -fx-background-radius: 14;
                -fx-padding: 10 14;
                -fx-cursor: hand;
            """);
            pulse(logout);
        });
        logout.setOnMouseExited(e -> logout.setStyle("""
                -fx-background-color: rgba(220,38,38,0.22);
                -fx-text-fill: white;
                -fx-background-radius: 14;
                -fx-padding: 10 14;
                -fx-cursor: hand;
        """));

        bar.getChildren().addAll(
                new VBox(2, title, sub),
                auth,
                chatBtn, moodBtn, resBtn,
                // Moves logout button to the bottom
                new Region(),
                logout
        );
        VBox.setVgrow(bar.getChildren().get(bar.getChildren().size() - 2), Priority.ALWAYS);

        return bar;
    }

    // Create a nav button
    private Button navButton(String text, Runnable action) {
        Button b = new Button(text);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setAlignment(Pos.CENTER_LEFT);
        b.setFont(Font.font(14));
        b.setStyle("""
                -fx-background-color: transparent;
                -fx-text-fill: #D1FAE5;
                -fx-background-radius: 14;
                -fx-padding: 10 14;
                -fx-cursor: hand;
                """);

        b.setOnAction(e -> action.run());

        b.setOnMouseEntered(e -> {
            b.setStyle("""
                    -fx-background-color: rgba(16,185,129,0.30);
                    -fx-text-fill: white;
                    -fx-background-radius: 14;
                    -fx-padding: 10 14;
                    -fx-cursor: hand;
                    """);
            pulse(b);
        });

        b.setOnMouseExited(e -> b.setStyle("""
                -fx-background-color: transparent;
                -fx-text-fill: #D1FAE5;
                -fx-background-radius: 14;
                -fx-padding: 10 14;
                -fx-cursor: hand;
                """));

        return b;
    }

    // Main content area layout i.e the headers, stats and active view (mood tracker, chat and resources)
    private Node mainContent() {
        VBox page = new VBox(16);
        page.setPadding(new Insets(20));

        // Initiate individual views
        chatView = chatArea();
        moodView = moodView();
        resourceView = resourceView();

        // Stackpane to allow switch between views
        mainStack = new StackPane(chatView, moodView, resourceView);
        showView(chatView);

        page.getChildren().addAll(
                header(),
                stats(),
                mainStack,
                inputArea()
        );
        return page;
    }

    // For showing one page and hides other (like Shows Mood tracker and hides others)
    private void showView(Node view) {
        chatView.setVisible(false);
        moodView.setVisible(false);
        resourceView.setVisible(false);
        view.setVisible(true);
    }

    // App header for the main page of the wellness app
    private Node header() {
        VBox h = new VBox(6);

        Label title = new Label("Student Wellness Assistant");
        title.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 30));
        title.setTextFill(Color.web("#064E3B"));

        Label subtitle = new Label("Supportive guidance for student wellbeing");
        subtitle.setTextFill(Color.web("#065F46"));

        h.getChildren().addAll(title, subtitle);
        return h;
    }

    // Display quick session stats
    private Node stats() {
        moodCard = statCard("Mood", currentMood);
        topicCard = statCard("Last Topic", lastTopic);
        countCard = statCard("Messages", "0");
        return new HBox(14, moodCard, topicCard, countCard);
    }

    // Create stats card
    private Label statCard(String title, String value) {
        Label l = new Label(title + "\n" + value);
        l.setPadding(new Insets(14));
        l.setMinWidth(180);
        l.setFont(Font.font("System", FontWeight.BOLD, 13));
        l.setTextFill(Color.web("#064E3B"));
        l.setStyle("""
                -fx-background-color: white;
                -fx-background-radius: 18;
                -fx-border-color: rgba(6,78,59,0.15);
                -fx-border-radius: 18;
                """);
        l.setEffect(new DropShadow(18, Color.rgb(6, 78, 59, 0.15)));
        return l;
    }

    /* ================= CHAT ================= */

    // Chat Area UI Layout
    private Node chatArea() {
        VBox wrap = new VBox(12);

        // Quick access buttons (multimodal)
        HBox pills = new HBox(10,
                quickPill("Stress Tips", "How can I deal with exam stress?"),
                quickPill("Find Counsellor", "Where can I find a counsellor?"),
                quickPill("Meditation", "Suggest a meditation technique"),
                quickPill("Anxiety", "What should I do if I feel anxious?"),
                quickPill("Quote", "Give me one motivational quote")
        );
        pills.setAlignment(Pos.CENTER_LEFT);

        chatBox = new VBox(10);
        chatBox.setPadding(new Insets(14));

        ScrollPane scroll = new ScrollPane(chatBox);
        scroll.setFitToWidth(true);
        scroll.setStyle("""
                -fx-background-color: transparent;
                -fx-background: transparent;
                -fx-border-color: transparent;
        """);

        wrap.getChildren().addAll(pills, scroll);

        return card(wrap, 320);
    }

    // Button style for quick pill buttons Mood Tracker UI
    private Button quickPill(String label, String message) {
        Button b = new Button(label);
        b.setStyle("""
                -fx-background-color: rgba(20,184,166,0.16);
                -fx-text-fill: #065F46;
                -fx-background-radius: 999;
                -fx-padding: 8 12;
                -fx-cursor: hand;
        """);
        b.setOnAction(e -> {
            inputField.setText(message);
            processInput();
        });

        b.setOnMouseEntered(e -> {
            b.setStyle("""
                    -fx-background-color: rgba(20,184,166,0.28);
                    -fx-text-fill: #064E3B;
                    -fx-background-radius: 999;
                    -fx-padding: 8 12;
                    -fx-cursor: hand;
            """);
            pulse(b);
        });
        b.setOnMouseExited(e -> b.setStyle("""
                -fx-background-color: rgba(20,184,166,0.16);
                -fx-text-fill: #065F46;
                -fx-background-radius: 999;
                -fx-padding: 8 12;
                -fx-cursor: hand;
        """));
        return b;
    }

    // Creates Chat Question Input field
    private Node inputArea() {
        inputField = new TextField();
        inputField.setPromptText("Type your question here...");
        inputField.setPrefHeight(44);
        inputField.setStyle("""
                -fx-background-color: #F0FDFA;
                -fx-background-radius: 18;
                -fx-border-radius: 18;
                -fx-padding: 12 16;
                -fx-font-size: 14px;
                """);

        inputField.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) processInput();
        });

        Button send = actionButton("Send", this::processInput);
        Button clear = actionButton("Clear", this::clearChat);

        HBox row = new HBox(12, inputField, send, clear);
        row.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(inputField, Priority.ALWAYS);

        return card(row, 0);
    }

    // Takes in user input from chat inpt field and generate hard coded responses
    private void processInput() {
        String text = inputField.getText();
        if (text == null || text.isBlank()) return;

        inputField.clear();
        addUserMessage(text);
        messageCount++;

        String lower = text.toLowerCase();
        String reply;

        if (lower.contains("stress")) {
            reply = "🧠 Stress Tip:\nBreak tasks into small steps, follow a simple plan, and take short breaks.";
            lastTopic = "Stress";
        } else if (lower.contains("anxiety")) {
            reply = "💙 Anxiety Help:\nTry box-breathing (4-4-4-4), take a short walk, and talk to someone you trust.";
            lastTopic = "Anxiety";
        } else if (lower.contains("meditation")) {
            reply = "🧘 Meditation:\nTry the 4–7–8 breathing method for 2 minutes.\nInhale 4s → Hold 7s → Exhale 8s.";
            lastTopic = "Meditation";
        } else if (lower.contains("counsellor") || lower.contains("counselor")) {
            reply = "👩‍⚕️ Counselling:\nVisit the Counselling Centre in Block C or book an appointment through the campus portal.";
            lastTopic = "Counsellor";
        } else if (lower.contains("quote") || lower.contains("motivation")) {
            reply = "✨ " + QUOTES[random.nextInt(QUOTES.length)];
            lastTopic = "Motivation";
        } else {
            reply = "🤔 I can help with:\n• Stress\n• Anxiety\n• Meditation\n• Counselling\n• Motivation quotes";
        }

        addBotMessage(reply);
        updateStats();
    }

    // Updates the statistic cards on main page
    private void updateStats() {
        moodCard.setText("Mood\n" + currentMood);
        topicCard.setText("Last Topic\n" + lastTopic);
        countCard.setText("Messages\n" + messageCount);
    }

    // Add user message bubble
    private void addUserMessage(String text) {
        chatBox.getChildren().add(chatBubble(text, true));
    }

    // Adds bot message bubble
    private void addBotMessage(String text) {
        chatBox.getChildren().add(chatBubble(text, false));
    }

    // Created chat bubbles with fade animations
    private Node chatBubble(String text, boolean userBubble) {
        Label l = new Label(text);
        l.setWrapText(true);
        l.setMaxWidth(560);
        l.setFont(Font.font(14));

        // Forces text color via CSS (prevents override)
        if (userBubble) {
            l.setStyle("-fx-text-fill: white;");
        } else {
            l.setStyle("-fx-text-fill: #064E3B;");
        }

        StackPane bubble = new StackPane(l);
        bubble.setPadding(new Insets(12, 14, 12, 14));

        if (userBubble) {
            bubble.setStyle("""
            -fx-background-color: #10B981;
            -fx-background-radius: 18;
        """);
        } else {
            bubble.setStyle("""
            -fx-background-color: white;
            -fx-background-radius: 18;
            -fx-border-color: rgba(6,78,59,0.10);
            -fx-border-radius: 18;
        """);
        }

        HBox row = new HBox(bubble);
        row.setAlignment(userBubble ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

        FadeTransition ft = new FadeTransition(Duration.millis(160), row);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.play();

        return row;
    }


    // For Mood Tracker Chart and buttons UI
    private Node moodView() {
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis(0, 5, 1);
        yAxis.setLabel("Mood Level");

        LineChart<String, Number> chart = new LineChart<>(xAxis, yAxis);
        chart.setLegendVisible(false);
        chart.setAnimated(true);
        chart.setPrefHeight(240);
        chart.setCreateSymbols(true);

        moodSeries = new XYChart.Series<>();
        chart.getData().add(moodSeries);

        HBox moodButtons = new HBox(12,
                moodButton("😄 Happy", 5),
                moodButton("🙂 Okay", 4),
                moodButton("😣 Stressed", 2),
                moodButton("😔 Sad", 1)
        );
        moodButtons.setAlignment(Pos.CENTER);

        VBox box = new VBox(14, chart, moodButtons);
        box.setAlignment(Pos.CENTER);

        return card(box, 320);
    }

    // For creating mood buttons
    private Button moodButton(String label, int value) {
        Button b = new Button(label);
        b.setStyle("""
                -fx-background-color: #10B981;
                -fx-text-fill: white;
                -fx-background-radius: 18;
                -fx-padding: 10 16;
                -fx-cursor: hand;
                """);

        b.setOnAction(e -> {
            currentMood = label;
            moodSeries.getData().add(new XYChart.Data<>(String.valueOf(++moodIndex), value));
            updateStats();
        });

        b.setOnMouseEntered(e -> pulse(b));
        return b;
    }

    /* ================= RESOURCES ================= */

    private Node resourceView() {
        VBox v = new VBox(14);
        v.setAlignment(Pos.TOP_LEFT);

        Label h = new Label("🔗 Student Wellness Resources");
        h.setFont(Font.font("System", FontWeight.BOLD, 18));
        h.setTextFill(Color.web("#064E3B"));

        Label info = new Label("Click a link to open it in your browser.");
        info.setTextFill(Color.web("#065F46"));

        v.getChildren().addAll(
                h, info,
                resourceLink("University Counselling Centre", "https://www.betterhelp.com"),
                resourceLink("Mental Health Helpline", "https://www.mentalhealth.gov"),
                resourceLink("Mindfulness Exercises", "https://www.mindful.org"),
                resourceLink("Student Academic Support", "https://www.khanacademy.org")
        );

        return card(v, 320);
    }

    // Creates External Links
    private Hyperlink resourceLink(String text, String url) {
        Hyperlink link = new Hyperlink(text);
        link.setTextFill(Color.web("#047857"));
        link.setStyle("-fx-font-weight: bold;");
        link.setOnAction(e -> hostServices.showDocument(url));
        return link;
    }


    // Creates Card container with nice shadow effect
    private Node card(Node content, double height) {
        StackPane p = new StackPane(content);
        p.setPadding(new Insets(16));
        p.setStyle("""
                -fx-background-color: white;
                -fx-background-radius: 22;
                -fx-border-color: rgba(6,78,59,0.10);
                -fx-border-radius: 22;
                """);
        p.setEffect(new DropShadow(22, Color.rgb(6, 78, 59, 0.15)));
        if (height > 0) p.setPrefHeight(height);
        return p;
    }

    // Buttons creation
    private Button actionButton(String text, Runnable action) {
        Button b = new Button(text);
        b.setPrefHeight(44);
        b.setFont(Font.font("System", FontWeight.BOLD, 13));
        b.setStyle("""
                -fx-background-color: #14B8A6;
                -fx-text-fill: white;
                -fx-background-radius: 18;
                -fx-cursor: hand;
                """);
        b.setOnMouseEntered(e -> pulse(b));
        b.setOnAction(e -> action.run());
        return b;
    }

    // Animation for nice feedback
    private void pulse(Node n) {
        ScaleTransition st = new ScaleTransition(Duration.millis(120), n);
        st.setFromX(1);
        st.setToX(1.05);
        st.setAutoReverse(true);
        st.setCycleCount(2);
        st.play();
    }

    // Clears Chat History
    private void clearChat() {
        chatBox.getChildren().clear();
        messageCount = 0;
        addBotMessage("Chat cleared");
        updateStats();
    }
}
