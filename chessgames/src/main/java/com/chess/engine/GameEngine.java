package com.chess.engine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.chess.exception.GameOverException;
import com.chess.exception.InvalidMoveException;
import com.chess.model.*;

public class GameEngine {
    private GameState state;
    private GameStatus status;
    private GameResult result;
    private ChessRules rules = new ChessRules();
    private MoveExecutor executor = new MoveExecutor();
    private UndoManager undoManager = new UndoManager();

    public GameEngine() {
        state = GameState.newGame();
    }

    public void startNewGame() {
        this.state = GameState.newGame();
        this.undoManager.clear();
        this.status = GameStatus.ONGOING;
        this.result = null;
    }

    public List<Move> getLegalMoveForSquare(Position from) {
        List<Move> allLegal = rules.getLegalMoves(state.getBoard(), state.getCurrentTurnColor(), state);
        List<Move> resultMove = new ArrayList<>();
        for (Move move : allLegal) {
            if (move.getFrom().equals(from)) {
                resultMove.add(move);
            }
        }
        return resultMove;
    }

    public void makeMove(Move move) {
        if (status == GameStatus.CHECKMATE || status == GameStatus.STALEMATE || status == GameStatus.DRAW) {
            throw new GameOverException("Game is already over");
        }
        List<Move> legalMoves = getLegalMoveForSquare(move.getFrom());
        Move matchedMoves = findMatchingMove(legalMoves, move);
        if(matchedMoves == null) 
            throw new InvalidMoveException("Illegal move");
        undoManager.saveState(state);   
        executor.executeMove(state, matchedMoves);
        updateGameStatus();
    }

    private void updateGameStatus() {
        Board board = state.getBoard();
        PieceColor turn = state.getCurrentTurnColor();

        if(rules.isCheckMate(board, turn, state)){
            status = GameStatus.CHECKMATE;
            result = (turn == PieceColor.WHITE) ? GameResult.BLACK_WIN : GameResult.WHITE_WIN;
        } else if(rules.isStalemate(board, turn, state)){
            status = GameStatus.STALEMATE;
            result = GameResult.DRAW;
        } else if(rules.isCheckIn(board, turn)){
            status = GameStatus.CHECK;
            result = null;
        } else if(state.getHalfMoveClock() >= 100){
            status = GameStatus.DRAW;
            result = GameResult.DRAW;
        }else {
            status = GameStatus.ONGOING;
            result = null;
        }

    }

    private Move findMatchingMove(List<Move> legalMoves, Move targetMoves) {
        for (Move move : legalMoves) {
            boolean sameFrom = move.getFrom().equals(targetMoves.getFrom());
            boolean sameTo = move.getTo().equals(targetMoves.getTo());
            boolean samePromo = move.getPromotion() == targetMoves.getPromotion();
            if (sameFrom && sameTo && samePromo) {
                return move;
            }
        }
        return null;
    }

    public boolean undo(){
        if(!undoManager.canUndo()){
            return false;
        }
        state = undoManager.undo(state);
        updateGameStatus();
        return true;
    }
    public boolean redo(){
        if(!undoManager.canRedo()){
            return false;
        }
        state = undoManager.redo(state);
        updateGameStatus();
        return true;
    }

    public Piece getPieceAt(Position pos) {
        return state.getBoard().getPiece(pos);
    }

    public PieceColor getCurrentTurn() {
        return state.getCurrentTurnColor();
    }

    public GameStatus getStatus() {
        return status;
    }

    public GameResult getResult() {
        return result;
    }

    public List<Move> getMoveHistory() {
        return Collections.unmodifiableList(state.getMoveHistory());
    }
}
