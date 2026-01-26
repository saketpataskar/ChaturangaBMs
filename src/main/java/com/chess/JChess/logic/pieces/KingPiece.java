package com.chess.JChess.logic.pieces;

import com.chess.JChess.logic.board.HexBoard;
import com.chess.JChess.logic.board.HexDirection;
import com.chess.JChess.logic.board.HexPosition;
import com.chess.JChess.model.dto.PieceColor;
import com.chess.JChess.model.dto.PieceType;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the King piece in Hexagonal Chess.
 * <p>
 * The King is the most critical piece on the board.
 * It can move exactly one step in any direction (both Orthogonal and Diagonal).
 * If the King is captured or checkmated, the game ends (or the player is eliminated).
 * </p>
 */
public class KingPiece extends BasePiece {

    /**
     * Constructs a new King piece with the specified owner color.
     *
     * @param color The color of the player who owns this King.
     */
    public KingPiece(PieceColor color) {
        super(color, PieceType.KING);
    }

    /**
     * Generates all valid moves for the King from a given position.
     * <p>
     * The King iterates through all defined {@link HexDirection}s.
     * It can move to any adjacent tile (distance 1) provided that:
     * <ul>
     * <li>The target tile is within the board boundaries.</li>
     * <li>The target tile is not occupied by a friendly piece.</li>
     * </ul>
     * If the tile contains an enemy, it is added as a valid capture move.
     * </p>
     *
     * @param board The current game board state.
     * @param from  The starting position of the King.
     * @return A list of all reachable {@link HexPosition}s (usually up to 12 in Hex Chess).
     */
    @Override
    public List<HexPosition> generateMoves(HexBoard board, HexPosition from) {
        List<HexPosition> moves = new ArrayList<>();

        for (HexDirection dir : HexDirection.values()) {

            HexPosition target = from.add(dir.getVector());

            if (board.isValidPosition(target)) {
                // Occupied by enemy? Capture.
                if (board.isOccupied(target)) {
                    if (board.getPiece(target).getColor() != this.color) {
                        moves.add(target);
                    }
                }
                // Empty? Move.
                else {
                    moves.add(target);
                }
            }
        }
        return moves;
    }

    /**
     * Validates if a specific move is legal for the King.
     * <p>
     * <b>Implementation Note:</b> Unlike other pieces where we might calculate distance mathematically,
     * the King relies on {@link #generateMoves(HexBoard, HexPosition)} to ensure total accuracy.
     * In hexagonal grids, diagonal neighbors technically have a "distance" of 2 in cube coordinates,
     * making a simple distance check unreliable without complex logic.
     * </p>
     *
     * @param board The game board.
     * @param start The starting position.
     * @param end   The target position.
     * @return {@code true} if the move is strictly within the King's valid move set.
     */
    @Override
    public boolean isValidMove(HexBoard board, HexPosition start, HexPosition end) {
        // FIX: Don't check distance == 1.
        // Diagonals are distance 2 in Hex grids, but linear moves of 2 are invalid.
        // The safest check is to simply ask: "Is this move in my list of generated moves?"
        return generateMoves(board, start).contains(end);
    }
}