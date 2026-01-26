package com.chess.JChess.logic.board;

import com.chess.JChess.logic.pieces.BasePiece;
import com.chess.JChess.model.dto.HexCellDTO;
import lombok.Getter;
import lombok.Setter;

/**
 * Represents a single hexagonal cell on the game board.
 * <p>
 * Each cell holds a fixed coordinate position and may optionally contain a chess piece.
 * It serves as the container for piece placement and state management.
 * </p>
 */
@Getter
public class HexCell {

    /**
     * The immutable coordinate position of this cell on the grid.
     */
    private final HexPosition position;

    /**
     * The piece currently occupying this cell.
     * Can be {@code null} if the cell is empty.
     */
    @Setter
    private BasePiece piece;

    /**
     * Constructs a new empty cell at the specified position.
     *
     * @param position The unique coordinates for this cell.
     */
    public HexCell(HexPosition position) {
        this.position = position;
    }

    /**
     * Checks if the cell is currently empty.
     *
     * @return {@code true} if no piece is present, {@code false} otherwise.
     */
    public boolean isEmpty() {
        return piece == null;
    }

    /**
     * Converts the current cell state into a Data Transfer Object (DTO).
     * <p>
     * This method is essential for sending board data to the frontend,
     * stripping away logic and keeping only the raw data (coordinates, piece type, color).
     * </p>
     *
     * @return A {@link HexCellDTO} representing this cell's current state.
     */
    public HexCellDTO toDTO() {
        return new HexCellDTO(
                position.q(),
                position.r(),
                position.s(),
                (piece != null) ? piece.getType() : null,
                (piece != null) ? piece.getColor() : null
        );
    }
}