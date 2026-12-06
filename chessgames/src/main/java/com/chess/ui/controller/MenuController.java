package com.chess.ui.controller;

import com.chess.ui.SceneManager;
import javafx.application.Platform;
import javafx.fxml.FXML;

public class MenuController {
    @FXML
    private void handleNewGame(){
        SceneManager.showGame();
    }

    @FXML
    private void handleHistory(){
        SceneManager.showHistory();
    }

    @FXML
    private void handleExit(){
        Platform.exit();
    }
}
