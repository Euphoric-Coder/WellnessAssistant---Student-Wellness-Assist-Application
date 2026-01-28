module com.example.wellnessassistant {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.wellnessassistant to javafx.fxml;
    exports com.example.wellnessassistant;
}