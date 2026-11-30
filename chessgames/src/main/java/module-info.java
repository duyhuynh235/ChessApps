module com.chess {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.google.gson;

    opens com.chess to javafx.fxml;
    exports com.chess;
}
