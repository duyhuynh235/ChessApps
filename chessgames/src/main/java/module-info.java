module com.chess {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.google.gson;

    opens com.chess to javafx.fxml;
    exports com.chess;
    opens com.chess.storage to com.google.gson;
    opens com.chess.model to com.google.gson;
}
