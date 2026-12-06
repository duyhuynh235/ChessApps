package com.chess.replay;

import java.util.ArrayList;
import java.util.List;

import com.chess.engine.MoveExecutor;
import com.chess.model.GameState;
import com.chess.model.Move;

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


    public void loadGame(List<Move> moves) {
        this.currentState = GameState.newGame();
        this.currentIndex = 0;
        if (moves != null) {
            this.moves = new ArrayList<>(moves);
        } else {
            this.moves = new ArrayList<>();
        }
    }

    public boolean hasNext() {
        return currentIndex < moves.size();
    }

    public boolean hasPrevious() {
        return currentIndex > 0;
    }

    public boolean nextMove() {
        if (!hasNext())
            return false;
        moveExecutor.executeMove(currentState, moves.get(currentIndex));
        currentIndex++;
        return true;
    }

    public boolean previousMove() {
        if (!hasPrevious())
            return false;
        goToMove(currentIndex - 1);
        return true;
    }

    public void goToMove(int target) {
        if (target < 0 || target > moves.size()) {
            throw new IllegalArgumentException("Error");
        }
        this.currentState = GameState.newGame();
        for (int i = 0; i < target; i++) {
            moveExecutor.executeMove(currentState, moves.get(i));
        }
        this.currentIndex = target;
    }
}
