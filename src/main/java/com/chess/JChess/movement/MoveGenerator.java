package com.chess.JChess.movement;

import com.chess.JChess.logic.board.HexBoard;
import com.chess.JChess.logic.board.HexCell;
import com.chess.JChess.logic.board.HexPosition;
import com.chess.JChess.logic.pieces.BasePiece;
import com.chess.JChess.model.dto.PieceColor;

import java.util.ArrayList;
import java.util.List;

/**
 * Service class responsible for generating pseudo-legal moves on the hex board.
 * <p>
 * This class acts as the bridge between the board state and the individual movement logic
 * of each piece. It can generate moves for a single piece or for an entire player.
 * </p>
 * <p>
 * <b>Note:</b> "Pseudo-legal" means the moves adhere to the piece's physical movement rules
 * (e.g., sliding, jumping) but do not yet account for King safety (Check).
 * </p>
 */
public class MoveGenerator {

    /**
     * Calculates all physically possible moves for a specific piece at a given position.
     * <p>
     * Delegates the calculation to the specific implementation of {@link BasePiece#generateMoves(HexBoard, HexPosition)}.
     * </p>
     *
     * @param board The current state of the game board.
     * @param from  The position of the piece to analyze.
     * @return A list of potential destination {@link HexPosition}s. Returns an empty list if no piece exists at 'from'.
     */
    public List<HexPosition> generateMoves(HexBoard board, HexPosition from) {
        List<HexPosition> result = new ArrayList<>();

        BasePiece piece = board.getPiece(from);
        if (piece == null) {
            return result;
        }

        // Delegate to the piece's specific logic (Rook logic, Pawn logic, etc.)
        return piece.generateMoves(board, from);
    }

    /**
     * Generates every possible physical move for all pieces belonging to a specific player.
     * <p>
     * This method is critical for the game engine to determine game-ending conditions:
     * <ul>
     * <li><b>Checkmate:</b> If the King is in check and this list (after filtering for safety) is empty.</li>
     * <li><b>Stalemate:</b> If the King is safe but this list is empty.</li>
     * </ul>
     * </p>
     *
     * @param board The current game board.
     * @param color The color of the player whose moves should be generated.
     * @return A list of all {@link HexMove} objects representing every possible action the player can take.
     */
    public List<HexMove> generateAllMovesForPlayer(HexBoard board, PieceColor color) {
        List<HexMove> allMoves = new ArrayList<>();

        // 1. Find all pieces belonging to this player
        // We use the new filterCells method from HexBoard
        List<HexCell> playerCells = board.filterCells(cell ->
                !cell.isEmpty() && cell.getPiece().getColor() == color
        );

        // 2. Generate moves for each piece
        for (HexCell cell : playerCells) {
            BasePiece piece = cell.getPiece();
            HexPosition from = cell.getPosition();

            List<HexPosition> destinations = piece.generateMoves(board, from);

            for (HexPosition to : destinations) {
                allMoves.add(new HexMove(from, to, piece));
            }
        }

        return allMoves;
    }

    /**
     * A simple, immutable record representing a single move action.
     * <p>
     * Used primarily by the AI or Game Engine to track and evaluate specific moves.
     * </p>
     *
     * @param from  The starting position.
     * @param to    The destination position.
     * @param piece The piece performing the move.
     */
    public record HexMove(
            HexPosition from,
            HexPosition to,
            BasePiece piece
    ) {
        /**
         * Returns a readable string representation of the move.
         * Example: "WHITE PAWN: (0, 1, -1) -> (0, 2, -2)"
         */
        @Override
        public String toString() {
            return String.format("%s %s: %s -> %s",
                    piece.getColor(), piece.getType(), from, to);
        }
    }
}