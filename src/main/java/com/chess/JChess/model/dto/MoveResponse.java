package com.chess.JChess.model.dto;

import com.chess.JChess.model.PieceType;
import java.util.List;

/**
 * Response sent back after a move attempt.
 * Contains the validation result and the new board state.
 */

public record MoveResponse(
        boolean valid,
        String message,                 // Error message if invalid (e.g., "King is in check")
        List<HexCellDTO> boardState,    // The updated board for React to render
        PieceType capturedPiece         // Nullable: If a piece was eaten, what was it?
) {}