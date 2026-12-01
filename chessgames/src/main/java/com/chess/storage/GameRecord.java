package com.chess.storage;

import java.time.LocalDate;
import java.util.List;

import com.chess.model.GameResult;

public class GameRecord {
    private String id;
    private LocalDate playAt;
    private GameResult result;
    private List<String> moves;
    public GameRecord() {
    }
    public GameRecord(String id, LocalDate playAt, GameResult result, List<String> moves) {
        this.id = id;
        this.playAt = playAt;
        this.result = result;
        this.moves = moves;
    }
    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public LocalDate getPlayAt() {
        return playAt;
    }
    public void setPlayAt(LocalDate playAt) {
        this.playAt = playAt;
    }
    public GameResult getResult() {
        return result;
    }
    public void setResult(GameResult result) {
        this.result = result;
    }
    public List<String> getMoves() {
        return moves;
    }
    public void setMoves(List<String> moves) {
        this.moves = moves;
    }

    
}
