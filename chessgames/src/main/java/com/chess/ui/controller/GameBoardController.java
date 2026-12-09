package com.chess.ui.controller;

import com.chess.engine.GameEngine;
import com.chess.model.*;
import com.chess.storage.GameHistoryManager;
import com.chess.ui.SceneManager;
import com.chess.ui.component.ChessBoardView;
import com.chess.util.SoundManager;
import com.chess.ui.component.PromotionDialog;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.NumberBinding;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.StackPane;

import java.util.List;
import java.util.Stack;
import java.util.stream.Collectors;

public class GameBoardController {
    @FXML private StackPane boardContainer;
    @FXML private Label lblTurn;
    @FXML private Label lblStatus;
    @FXML private ListView<String> moveHistoryList;

    private final GameEngine engine = new GameEngine();
    private final GameHistoryManager historyManager = new GameHistoryManager();
    private ChessBoardView boardView;

    private Position selectedPos = null;
    private List<Move> currentLegalMoves = List.of();
    @FXML
    public void initialize(){
        boardView = new ChessBoardView();
        boardView.setOnSquareClick(this::handleSquareClick);
        boardContainer.setMinSize(0, 0);
        boardContainer.getChildren().add(boardView);

        // Keep the chessboard 1:1 square inside boardContainer when the window resizes
        NumberBinding boardSize = Bindings.min(
                boardContainer.widthProperty(),
                boardContainer.heightProperty()
        );
        boardView.prefWidthProperty().bind(boardSize);
        boardView.prefHeightProperty().bind(boardSize);
        boardView.maxWidthProperty().bind(boardSize);
        boardView.maxHeightProperty().bind(boardSize);

        engine.startNewGame();
        refreshUI();
    }

    private void handleSquareClick(Position clickPos){
        GameStatus status = engine.getStatus();
        if(status == GameStatus.CHECKMATE || status == GameStatus.STALEMATE || status == GameStatus.DRAW){return;}

        if (selectedPos == null){
            selectPieceAt(clickPos);
            return;
        }

        List<Move> matchingMoves = currentLegalMoves.stream().filter(m->m.getTo().equals(clickPos)).collect(Collectors.toList());

        if(!matchingMoves.isEmpty()){
            Move chosenMove = (matchingMoves.size() > 1) ? askPromotionChoice(matchingMoves) : matchingMoves.get(0);
            engine.makeMove(chosenMove);
            playMoveSound(chosenMove);
            clearSelection();
            refreshUI();
            checkGameOver();
        }  else {
            clearSelection();
            selectPieceAt(clickPos);
        }
    }

    private void selectPieceAt(Position pos){
        Piece p  = engine.getPieceAt(pos);
        if(p!=null && p.getColor() == engine.getCurrentTurn()){
            selectedPos = pos;
            currentLegalMoves = engine.getLegalMoveForSquare(pos);
            boardView.highlightSelected(pos);
            List<Position> targetPosition = currentLegalMoves.stream()
                            .map(Move::getTo).collect(Collectors.toList());
            boardView.highlightLegalMoves(targetPosition);
        }
    }

    private void clearSelection(){
        selectedPos = null;
        currentLegalMoves = List.of();
        boardView.clearHighlights();
    }

    private Move askPromotionChoice(List<Move> promotionMoves){
        List<PieceType> choices = List.of(PieceType.QUEEN,PieceType.BISHOP,PieceType.ROOK,PieceType.KNIGHT);
        ChoiceDialog<PieceType> dialog = new ChoiceDialog<>(PieceType.QUEEN,choices);
        dialog.setTitle("Promotion");
        dialog.setHeaderText("Choose piece to promotion:");
        dialog.setContentText("Pieces: ");

        PieceType selectedType = PromotionDialog.show(engine.getCurrentTurn());
        return promotionMoves.stream().filter(m->m.getPromotion() == selectedType).findFirst().orElse(promotionMoves.get(0));
    }

    private void refreshUI(){
        boardView.render(engine::getPieceAt);

        String turnText = (engine.getCurrentTurn() == PieceColor.WHITE) ? "White" : "Black";
        lblTurn.setText("Turn: " +turnText);
        lblStatus.setText("Status: "  + engine.getStatus());

        moveHistoryList.getItems().clear();
        List<Move> history = engine.getMoveHistory();
        for (int i = 0; i < history.size(); i++) {
            moveHistoryList.getItems().add((i+1) + ". " + history.get(i).toString());
        }
        if (!history.isEmpty()) {
            moveHistoryList.scrollTo(history.size() - 1);
        }
    }

    private void playMoveSound(Move move) {
        GameStatus status = engine.getStatus();
        if (status == GameStatus.CHECKMATE || status == GameStatus.STALEMATE || status == GameStatus.DRAW) {
            SoundManager.playCheckmate();
        } else if (status == GameStatus.CHECK) {
            SoundManager.playCheck();
        } else if (move.getPromotion() != null) {
            SoundManager.playPromote();
        } else if (move.isKingSideCastle() || move.isQueenSideCastle()) {
            SoundManager.playCastle();
        } else if (move.getCaptured() != null) {
            SoundManager.playCapture();
        } else {
            SoundManager.playMove();
        }
    }

    private void checkGameOver(){
        GameStatus status = engine.getStatus();
        if(status == GameStatus.CHECKMATE || status == GameStatus.STALEMATE || status == GameStatus.DRAW){
            // To save match in data/history.json
            historyManager.saveGame(engine.getResult(),engine.getMoveHistory());
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Match ended");
            alert.setHeaderText(status.toString());
            alert.setContentText("Result: " + engine.getResult());
            alert.showAndWait();
        }
    }
    @FXML
    private void handleUndo() {
        if (engine.undo()) {
            clearSelection();
            refreshUI();
        }
    }

    @FXML
    private void handleRedo() {
        if (engine.redo()) {
            clearSelection();
            refreshUI();
        }
    }

    @FXML
    private void handleNewGame() {
        engine.startNewGame();
        clearSelection();
        refreshUI();
    }

    @FXML
    private void handleBackToMenu() {
        SceneManager.showMenu();
    }
}
