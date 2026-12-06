package com.chess.ui.component;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

import com.chess.model.Piece;
import com.chess.model.Position;
import com.chess.util.AssetManager;
import com.chess.util.Constants;

import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

/**
 * Custom JavaFX component representing an 8x8 chessboard grid.
 * <p>
 * This view is decoupled from the game engine and {@code Board} model:
 * it queries pieces via a {@link Function} and reports user clicks via a
 * {@link Consumer},
 * allowing reuse across both live gameplay and replay screens.
 */
public class ChessBoardView extends GridPane {
    private static final String LIGHT_COLOR = "#EEEED2";
    private static final String DARK_COLOR = "#769656";
    private static final String SELECTED_COLOR = "#BACA44";

    private final StackPane[][] cells = new StackPane[Constants.BOARD_SIZE][Constants.BOARD_SIZE];
    private Consumer<Position> onSquareClick;

    /**
     * Constructs a new {@code ChessBoardView} and initializes the 8x8 grid of
     * square cells.
     */
    public ChessBoardView() {
        initBoard();
    }

    /**
     * Builds the 8x8 grid of {@link StackPane} cells, sets fixed square dimensions,
     * applies alternating checkerboard colors, and attaches mouse-click handlers.
     */
    private void initBoard() {
        for (int row = 0; row < Constants.BOARD_SIZE; row++) {
            for (int col = 0; col < Constants.BOARD_SIZE; col++) {
                StackPane cell = new StackPane();
                // Lock min, pref, and max sizes so every square stays uniform regardless of
                // content
                cell.setPrefSize(Constants.TILE_SIZE, Constants.TILE_SIZE);
                cell.setMinSize(Constants.TILE_SIZE, Constants.TILE_SIZE);
                cell.setMaxSize(Constants.TILE_SIZE, Constants.TILE_SIZE);

                applyBaseColor(cell, row, col);

                // Effectively final copies required for capture inside the lambda handler
                final int r = row;
                final int c = col;
                cell.setOnMouseClicked(event -> {
                    if (onSquareClick != null) {
                        onSquareClick.accept(new Position(r, c));
                    }
                });

                cells[row][col] = cell;
                // Note: GridPane.add expects (node, columnIndex, rowIndex) — col before row
                this.add(cell, col, row);
            }
        }
    }

    /**
     * Registers a callback invoked whenever the user clicks a square on the board.
     *
     * @param onSquareClick consumer receiving the clicked board {@link Position}
     */
    public void setOnSquareClick(Consumer<Position> onSquareClick) {
        this.onSquareClick = onSquareClick;
    }

    /**
     * Redraws all 64 squares by querying the current piece at each position.
     * Clears previous nodes and resets base square colors before placing piece
     * images.
     *
     * @param pieceProvider function mapping a {@link Position} to its
     *                      {@link Piece}, or {@code null} if empty
     */
    public void render(Function<Position, Piece> pieceProvider) {
        for (int row = 0; row < Constants.BOARD_SIZE; row++) {
            for (int col = 0; col < Constants.BOARD_SIZE; col++) {
                StackPane cell = cells[row][col];
                cell.getChildren().clear();
                applyBaseColor(cell, row, col);

                Piece piece = pieceProvider.apply(new Position(row, col));
                if (piece != null) {
                    ImageView pieceView = new ImageView(
                            AssetManager.getPieceImage(piece.getColor(), piece.getType()));
                    // Scale piece slightly smaller than the tile for clean visual padding
                    double size = Constants.TILE_SIZE * 0.85;
                    pieceView.setFitWidth(size);
                    pieceView.setFitHeight(size);
                    pieceView.setPreserveRatio(true);

                    // Let mouse clicks pass through the image directly to the underlying StackPane
                    // cell
                    pieceView.setMouseTransparent(true);

                    cell.getChildren().add(pieceView);
                }
            }
        }
    }

    /**
     * Highlights the square at the given position as currently selected.
     *
     * @param pos the board position to highlight; ignored if {@code null} or out of
     *            bounds
     */
    public void highlightSelected(Position pos) {
        if (pos == null || !pos.isValid()) {
            return;
        }
        cells[pos.getRow()][pos.getCol()].setStyle("-fx-background-color: " + SELECTED_COLOR + ";");
    }

    /**
     * Clears all selection highlights and legal-move indicator dots across the
     * board,
     * restoring each square's alternating base color while keeping piece images
     * intact.
     */
    public void clearHighlights() {
        for (int row = 0; row < Constants.BOARD_SIZE; row++) {
            for (int col = 0; col < Constants.BOARD_SIZE; col++) {
                StackPane cell = cells[row][col];
                applyBaseColor(cell, row, col);
                // Remove only move-hint dots so rendered piece ImageViews remain untouched
                cell.getChildren().removeIf(node -> node instanceof Circle);
            }
        }
    }

    /**
     * Applies the standard alternating light or dark square background color
     * based on the parity of {@code (row + col)}.
     *
     * @param cell the square container to style
     * @param row  zero-based row index (0 = top, 7 = bottom)
     * @param col  zero-based column index (0 = left, 7 = right)
     */
    private void applyBaseColor(StackPane cell, int row, int col) {
        String color = ((row + col) % 2 == 0) ? LIGHT_COLOR : DARK_COLOR;
        cell.setStyle("-fx-background-color: " + color + ";");
    }

    public void highlightLegalMoves(List<Position> positions) {
        if (positions == null) {
            return;
        }
        for (Position position : positions) {
            if (!position.isValid()) {
                continue;
            }
            Circle dot = new Circle(Constants.TILE_SIZE * 0.16);
            dot.setFill(Color.rgb(0, 0, 0, 0.25));
            dot.setMouseTransparent(true);
            cells[position.getRow()][position.getCol()].getChildren().add(dot);
        }

    }

}
