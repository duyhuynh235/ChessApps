package com.chess.ui.controller;

import com.chess.replay.ReplayEngine;
import com.chess.storage.GameRecord;
import com.chess.ui.SceneManager;
import com.chess.ui.component.ChessBoardView;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.NumberBinding;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.StackPane;

import java.util.List;

public class ReplayController {
    @FXML private StackPane boardContainer;
    @FXML private Label lblInfo;
    @FXML private Label lblStep;
    @FXML private ListView<String> moveListView;
    @FXML private Button btnFirst, btnPrev, btnNext, btnLast;

    private final ReplayEngine replayEngine = new ReplayEngine();
    private ChessBoardView boardView;
    private List<String> rawMoves = List.of();

    @FXML
    public void initialize(){
        boardView = new ChessBoardView();
        boardContainer.setMinSize(0, 0);
        boardContainer.getChildren().add(boardView);

        NumberBinding boardSize = Bindings.min(
                boardContainer.widthProperty(),
                boardContainer.heightProperty()
        );
        boardView.prefWidthProperty().bind(boardSize);
        boardView.prefHeightProperty().bind(boardSize);
        boardView.maxWidthProperty().bind(boardSize);
        boardView.maxHeightProperty().bind(boardSize);
    }
    public void setGameRecord(GameRecord record) {
        if (record == null) return;
        rawMoves = (record.getMoves() != null) ? record.getMoves() : List.of();
        lblInfo.setText(record.getPlayAt() + " - " + record.getResult());

        replayEngine.loadGameFromStrings(rawMoves);

        moveListView.getItems().clear();
        for (int i = 0; i < rawMoves.size(); i++) {
            moveListView.getItems().add((i + 1) + ". " + rawMoves.get(i));
        }

        refreshUI();
    }

    private void refreshUI() {
        boardView.render(replayEngine::getPieceAt);

        int current = replayEngine.getCurrentIndex();
        int total = rawMoves.size();
        lblStep.setText("Move: " + current + " / " + total);

        btnFirst.setDisable(!replayEngine.hasPrevious());
        btnPrev.setDisable(!replayEngine.hasPrevious());
        btnNext.setDisable(!replayEngine.hasNext());
        btnLast.setDisable(!replayEngine.hasNext());

        if (current > 0) {
            moveListView.getSelectionModel().select(current - 1);
            moveListView.scrollTo(current - 1);
        } else {
            moveListView.getSelectionModel().clearSelection();
        }
    }

    @FXML private void handleFirst() {
        replayEngine.goToMove(0);
        refreshUI();
    }

    @FXML private void handlePrev() {
        if (replayEngine.previousMove()) {
            refreshUI();
        }
    }

    @FXML private void handleNext() {
        if (replayEngine.nextMove()) {
            refreshUI();
        }
    }

    @FXML private void handleLast() {
        replayEngine.goToMove(rawMoves.size());
        refreshUI();
    }

    @FXML private void handleBackToHistory() {
        SceneManager.showHistory();
    }
}
