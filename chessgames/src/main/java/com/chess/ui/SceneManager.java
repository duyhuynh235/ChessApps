package com.chess.ui;

import java.net.URL;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class SceneManager {
    private static Stage primaryStage;

    public static void init(Stage stage) {
        primaryStage = stage;
        primaryStage.setTitle("Chess Game");
        primaryStage.setResizable(false);
    }

    public static void showMenu() {
        loadScene("/com/chess/fxml/menu.fxml",800,600);
    }

    public static void showGame(){
        loadScene("/com/chess/fxml/game.fxml",960,720);
    }
    public static void showHistory() {
        loadScene("/com/chess/fxml/history.fxml", 800, 600);
    }
    private static void loadScene(String fxmlPath, int width, int height) {
        try {
            URL fxmUrl = SceneManager.class.getResource(fxmlPath);
            if (fxmUrl == null) {
                throw new IllegalAccessError("Not found FXML file: " + fxmlPath);
            }

            Parent root = FXMLLoader.load(fxmUrl);
            Scene scene = new Scene(root);

            URL cssURL = SceneManager.class.getResource("/com/chess/css/style.css");
            if (cssURL != null) {
                scene.getStylesheets().add(cssURL.toExternalForm());
            }
            primaryStage.setScene(scene);
            primaryStage.sizeToScene();
            primaryStage.centerOnScreen();
            primaryStage.show();
        } catch (Exception e) {
            throw new RuntimeException("Error while loading screen: " + fxmlPath, e);
        }
    }

}
