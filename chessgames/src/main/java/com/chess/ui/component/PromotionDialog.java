package com.chess.ui.component;

import com.chess.model.PieceColor;
import com.chess.model.PieceType;
import com.chess.util.AssetManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class PromotionDialog {
    private static final PieceType[] CHOICES = {
            PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT
    };

    public static PieceType show(PieceColor color) {
        final PieceType[] selected = { PieceType.QUEEN };

        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Pawn Promotion");
        dialog.setResizable(false);

        HBox box = new HBox(12);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(16));
        box.setStyle("-fx-background-color: #2b2926;");

        for (PieceType type : CHOICES) {
            ImageView icon = new ImageView(AssetManager.getPieceImage(color, type));
            icon.setFitWidth(56);
            icon.setFitHeight(56);
            icon.setPreserveRatio(true);

            Button btn = new Button("", icon);
            btn.setStyle("-fx-background-color: #4a4640; -fx-background-radius: 8px; -fx-cursor: hand;");
            btn.setOnAction(e -> {
                selected[0] = type;
                dialog.close();
            });
            box.getChildren().add(btn);
        }

        dialog.setScene(new Scene(box));
        dialog.showAndWait();
        return selected[0];
    }
}
