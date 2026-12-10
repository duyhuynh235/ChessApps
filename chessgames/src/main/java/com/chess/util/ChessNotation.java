package com.chess.util;

import com.chess.model.GameStatus;
import com.chess.model.Move;
import com.chess.model.Piece;
import com.chess.model.Position;

import java.util.ArrayList;
import java.util.List;

public class ChessNotation {
    private ChessNotation(){}

    public static String toSquare(Position pos){
        char file = (char) ('a' +pos.getCol());
        int rank = Constants.BOARD_SIZE - pos.getRow();
        return ""+file+rank;
    }

    public static String formatMove(Move move){
        if(move==null) return "";
        Piece moved = move.getMoved();
        String pieceIcon = (moved!=null)
                ? AssetManager.getPieceUnicode(moved.getColor(),moved.getType()) + "" : "";

        if(move.isKingSideCastle()) return pieceIcon + "O-O";
        if(move.isQueenSideCastle()) return pieceIcon + "O-O-O";

        String capturePrefix = (move.getCaptured() != null) ? "x" : "";
        String text = pieceIcon + capturePrefix + toSquare(move.getTo());

        if(move.getPromotion() !=null && moved != null){
            text += "=" + AssetManager.getPieceUnicode(moved.getColor(),move.getPromotion());
        }
        return text;
    }

    public static List<String> formatMoveRows(List<Move> moves) {
        return formatMoveRows(moves, null);
    }

    public static List<String> formatMoveRows(List<Move> moves, GameStatus finalStatus) {
        List<String> rows = new ArrayList<>();
        if (moves == null) {
            return rows;
        }
        String endSuffix = (finalStatus == GameStatus.CHECKMATE) ? "#"
                : (finalStatus == GameStatus.CHECK) ? "+" : "";

        for (int i = 0; i < moves.size(); i += 2) {
            int turnNumber = (i / 2) + 1;
            String whiteMove = formatMove(moves.get(i));
            if (i == moves.size() - 1) {
                whiteMove += endSuffix;
            }
            String blackMove = "";
            if (i + 1 < moves.size()) {
                blackMove = formatMove(moves.get(i + 1));
                if (i + 1 == moves.size() - 1) {
                    blackMove += endSuffix;
                }
            }
            rows.add(String.format("%-4s %-9s %s", turnNumber + ".", whiteMove, blackMove).trim());
        }
        return rows;
    }
}
