package com.chess;

import com.chess.ui.SceneManager;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * JavaFX application entry point for Chess Games.
 */
public class App extends Application {

    @Override
    public void start(Stage stage) {
        SceneManager.init(stage);
        SceneManager.showMenu();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
