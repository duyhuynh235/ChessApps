package com.chess.storage;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.chess.model.GameResult;
import com.chess.model.Move;
import com.chess.model.PieceType;
import com.chess.model.Position;

public class GameHistoryManager {
    private JsonStorage storage = new JsonStorage();
    private Path filePath = Paths.get("data", "history.json");

    public GameHistoryManager() {
    }

    public GameHistoryManager(JsonStorage storage, Path filePath) {
        this.storage = storage;
        this.filePath = filePath;
    }

    public void saveGame(GameResult result, List<Move> moveHistory){
        List<GameRecord> records = storage.load(filePath);
        List<String> moveStrings = convertMovesToString(moveHistory);
        GameRecord newRecord = new GameRecord(
            UUID.randomUUID().toString(),
            LocalDate.now(),
            result,
            moveStrings
        );
        // Insert at index 0 so the newest game always appears first
        records.add(0, newRecord);
        storage.save(records, filePath);
    }

    public List<GameRecord> getAllGames(){
        return storage.load(filePath);
    }
    public boolean deleteGame(String id){
        List<GameRecord> records = storage.load(filePath);
        boolean removed = records.removeIf(r -> Objects.equals(r.getId(), id));
        if(removed){
            storage.save(records, filePath);
        }
        return removed;

    }

    public List<String> convertMovesToString(List<Move> moveHistory){
        List<String> result = new ArrayList<>();
        if(moveHistory == null){
            return result;
        }
        for (Move move : moveHistory) {
            String fromStr = toSquareString(move.getFrom());
            String toStr = toSquareString(move.getTo());
            String moveStr = fromStr + toStr;
            if(move.getPromotion() !=null){
                moveStr = moveStr + promotionChar(move.getPromotion());
            }
            result.add(moveStr);

        }
        return result;
    }

    private String toSquareString(Position pos){
        // Convert 0-based board coordinates to UCI algebraic square (e.g. (6,4) -> "e2")
        Character fileChar = (char) ('a' + pos.getCol());
        int rankNum = 8 - pos.getRow();
        return "" + fileChar + rankNum;
    }

    private String promotionChar(PieceType type){
        switch (type) {
            case QUEEN: return "q"; 
            case ROOK: return "r";
            case BISHOP: return "b";
            case KNIGHT: return "n";
            default: return "";
        }
    }
}
