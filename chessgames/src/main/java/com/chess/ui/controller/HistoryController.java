package com.chess.ui.controller;

import com.chess.storage.GameHistoryManager;
import com.chess.storage.GameRecord;
import com.chess.ui.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;


public class HistoryController {
    @FXML private ListView<GameRecord> historyListView;
    private final GameHistoryManager historyManager = new GameHistoryManager();

    @FXML
    public void initialize(){
        historyListView.setCellFactory(listView -> new ListCell<>(){
            @Override
            protected  void updateItem(GameRecord record, boolean empty){
                super.updateItem(record,empty);
                if(empty|| record==null){
                    setText(null);
                } else {
                    int moveCount = (record.getMoves() != null) ? record.getMoves().size() : 0;
                    setText(String.format("%s | Result: %s | %d moves",
                            record.getPlayAt(),
                            record.getResult(),
                            moveCount));
                }
            }
        });

        loadHistory();
    }
    private void loadHistory(){
        historyListView.getItems().setAll(historyManager.getAllGames());
    }

    @FXML
    private void handleReplay(){
        GameRecord selected = historyListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Please select a game to replay.");
            return;
        }
        SceneManager.showReplay(selected);
    }

    @FXML
    private void handleDelete(){
        GameRecord selected = historyListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Please select a game to delete.");
            return;
        }
        if (historyManager.deleteGame(selected.getId())) {
            loadHistory();
        }
    }

    @FXML
    private void handleBackToMenu(){
        SceneManager.showMenu();
    }
    private void showWarning(String message){
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Notice");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
