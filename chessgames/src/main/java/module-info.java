module com.chess {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;
    requires com.google.gson;
    requires javafx.graphics;

    opens com.chess to javafx.fxml;
    opens com.chess.ui.controller to javafx.fxml;
    opens com.chess.storage to com.google.gson;
    opens com.chess.model to com.google.gson;

    exports com.chess;
    exports com.chess.ui;
    exports com.chess.ui.controller;
}
