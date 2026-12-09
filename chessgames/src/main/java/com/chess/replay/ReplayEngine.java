package com.chess.replay;

import java.util.ArrayList;
import java.util.List;

import com.chess.engine.ChessRules;
import com.chess.engine.MoveExecutor;
import com.chess.model.*;

// Engine responsible for stepping forward, backward, and jumping to any move in a recorded game.
public class ReplayEngine {
    private GameState currentState;
    private List<Move> moves = new ArrayList<>();
    private int currentIndex = 0;
    private MoveExecutor moveExecutor = new MoveExecutor();

    public ReplayEngine() {
    }

    
    public GameState getCurrentState() {
        return currentState;
    }


    public void setCurrentState(GameState currentState) {
        this.currentState = currentState;
    }


    public List<Move> getMoves() {
        return moves;
    }


    public void setMoves(List<Move> moves) {
        this.moves = moves;
    }


    public int getCurrentIndex() {
        return currentIndex;
    }


    public void setCurrentIndex(int currentIndex) {
        this.currentIndex = currentIndex;
    }


    public MoveExecutor getMoveExecutor() {
        return moveExecutor;
    }


    public void setMoveExecutor(MoveExecutor moveExecutor) {
        this.moveExecutor = moveExecutor;
    }


    // Load moves and reset replay to the initial board position
    public void loadGame(List<Move> moves) {
        this.currentState = GameState.newGame();
        this.currentIndex = 0;
        if (moves != null) {
            this.moves = new ArrayList<>(moves);
        } else {
            this.moves = new ArrayList<>();
        }
    }

    // Check if there is a next move to step forward to
    public boolean hasNext() {
        return currentIndex < moves.size();
    }

    // Check if there is a previous move to step backward to
    public boolean hasPrevious() {
        return currentIndex > 0;
    }

    // Step forward by one move
    public boolean nextMove() {
        if (!hasNext())
            return false;
        moveExecutor.executeMove(currentState, moves.get(currentIndex));
        currentIndex++;
        return true;
    }

    // Step backward by one move by replaying from the start
    public boolean previousMove() {
        if (!hasPrevious())
            return false;
        goToMove(currentIndex - 1);
        return true;
    }

    // Jump directly to the board state after target moves
    public void goToMove(int target) {
        if (target < 0 || target > moves.size()) {
            throw new IllegalArgumentException("Target move index out of range: " + target);
        }
        // Replay from a fresh game state so castling, en passant, and captures stay consistent
        this.currentState = GameState.newGame();
        for (int i = 0; i < target; i++) {
            moveExecutor.executeMove(currentState, moves.get(i));
        }
        this.currentIndex = target;
    }

    // Get the piece at pos in the current replay state
    public Piece getPieceAt(Position pos){
        return (currentState != null) ? currentState.getBoard().getPiece(pos) : null;
    }

    // Parse UCI move strings (e.g. "e2e4", "e7e8q") into Move objects using ChessRules
    public void loadGameFromStrings(List<String> moveStrings){
        List<Move> parsedMoves = new ArrayList<>();
        if(moveStrings!=null){
            GameState tempState = GameState.newGame();
            ChessRules rules = new ChessRules();
            for(String s : moveStrings){
                if(s == null || s.length() < 4) continue;

                Position from = parseSquare(s.substring(0, 2));
                Position to = parseSquare(s.substring(2, 4));
                PieceType promo = (s.length() >= 5) ? parsePromotion(s.charAt(4)) : null;

                // Match against legal moves so special flags (castling, en passant, captures) are preserved
                List<Move> legalMoves = rules.getLegalMoves(
                        tempState.getBoard(),tempState.getCurrentTurnColor(),tempState
                );

                Move matched = legalMoves.stream()
                        .filter(m -> m.getFrom().equals(from)
                                && m.getTo().equals(to)
                                && m.getPromotion() == promo)
                        .findFirst()
                        .orElseThrow(() -> new IllegalStateException("Invalid saved move: " + s));
                parsedMoves.add(matched);
                moveExecutor.executeMove(tempState, matched);
            }
        }
        loadGame(parsedMoves);
    }

    // Convert algebraic square (e.g. "e2") to 0-based board Position
    private Position parseSquare(String sq){
        int col = sq.charAt(0) - 'a';
        int row = 8 - Character.getNumericValue(sq.charAt(1));
        return new Position(row,col);
    }

    // Map promotion char (q, r, b, n) to PieceType
    private PieceType parsePromotion(char ch){
        switch (Character.toLowerCase(ch)){
            case 'q': return PieceType.QUEEN;
            case 'r': return PieceType.ROOK;
            case 'b': return PieceType.BISHOP;
            case 'n': return PieceType.KNIGHT;
            default: return null;
        }
    }
}
