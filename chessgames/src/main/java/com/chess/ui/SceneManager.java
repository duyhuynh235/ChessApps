package com.chess.ui;

import java.net.URL;

import com.chess.storage.GameRecord;
import com.chess.ui.controller.ReplayController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

public class SceneManager {
    private static Stage primaryStage;

    public static void init(Stage stage) {
        primaryStage = stage;
        primaryStage.setTitle("Chess Game");
        primaryStage.setResizable(true);
        primaryStage.setMinWidth(720);
        primaryStage.setMinHeight(560);

        Scene scene = new Scene(new Pane(), 960, 720);
        URL cssURL = SceneManager.class.getResource("/com/chess/css/style.css");
        if (cssURL != null) {
            scene.getStylesheets().add(cssURL.toExternalForm());
        }
        primaryStage.setScene(scene);
    }

    public static void showMenu() {
        loadScene("/com/chess/fxml/menu.fxml");
    }

    public static void showGame(){
        loadScene("/com/chess/fxml/game.fxml");
    }
    public static void showHistory() {
        loadScene("/com/chess/fxml/history.fxml");
    }
    public static void showReplay(GameRecord record){
        try {
            URL fxmlUrl = SceneManager.class.getResource("/com/chess/fxml/replay.fxml");
            if (fxmlUrl == null) {
                throw new IllegalStateException("Not found FXML file: /com/chess/fxml/replay.fxml");
            }
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            ReplayController controller = loader.getController();
            controller.setGameRecord(record);

            primaryStage.getScene().setRoot(root);
            primaryStage.show();
        } catch (Exception e) {
            throw new RuntimeException("Error while loading replay screen", e);
        }
    }
    private static void loadScene(String fxmlPath) {
        try {
            URL fxmUrl = SceneManager.class.getResource(fxmlPath);
            if (fxmUrl == null) {
                throw new IllegalAccessError("Not found FXML file: " + fxmlPath);
            }

            Parent root = FXMLLoader.load(fxmUrl);
            primaryStage.getScene().setRoot(root);
            primaryStage.show();
        } catch (Exception e) {
            throw new RuntimeException("Error while loading screen: " + fxmlPath, e);
        }
    }

}
