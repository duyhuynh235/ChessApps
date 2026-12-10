package com.chess.util;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import com.chess.model.PieceColor;
import com.chess.model.PieceType;

import javafx.scene.image.Image;

public class AssetManager {
    private static final Map<String, Image> IMAGE_CACHE = new HashMap<>();

    private AssetManager() {
    }

    public static Image getPieceImage(PieceColor color, PieceType type){
        if(color ==null || type ==null){
            return null;
        }

        String key = color.name() + "-" + type.name();
        if(IMAGE_CACHE.containsKey(key)){
            return IMAGE_CACHE.get(key);
        }

        String path = buildImagePath(color, type);
        Image image = loadImage(path);
        IMAGE_CACHE.put(key, image);
        return image;
    }

    public static String buildImagePath(PieceColor color, PieceType type) {
        String folder = (color == PieceColor.WHITE) ? "white" : "black";
        String colorPrefix = (color == PieceColor.WHITE) ? "White" : "Black";
        String pieceName;
        switch (type) {
            case PAWN:
                pieceName = "Pawn";
                break;
            case KNIGHT:
                pieceName = "Knight";
                break;
            case BISHOP:
                pieceName = "Bishop";
                break;
            case ROOK:
                pieceName = "Rook";
                break;
            case QUEEN:
                pieceName = "Queen";
                break;
            case KING:
                pieceName = "King";
                break;
            default:
                throw new IllegalArgumentException("Unknown piece type: " + type);
        }
        return "/com/chess/images/"+folder+"/"+colorPrefix+"_"+pieceName+".png";
    }

    private static Image loadImage(String path){
        InputStream stream = AssetManager.class.getResourceAsStream(path);
        if(stream == null){
            throw new IllegalStateException("No found file picture: "+path);
        }
        return new Image(stream);
    }

    public static String getPieceUnicode(PieceColor color, PieceType type){
        if(color == PieceColor.BLACK){
            switch (type) {
                case KING:   return "♔";
                case QUEEN:  return "♕";
                case ROOK:   return "♖";
                case BISHOP: return "♗";
                case KNIGHT: return "♘";
                case PAWN:   return "♙";
            }
        } else {
            switch (type) {
                case KING:   return "♚";
                case QUEEN:  return "♛";
                case ROOK:   return "♜";
                case BISHOP: return "♝";
                case KNIGHT: return "♞";
                case PAWN:   return "♟";
            }  
        }
        return "";
    }
}
