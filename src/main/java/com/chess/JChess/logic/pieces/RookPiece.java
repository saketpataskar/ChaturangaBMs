package com.chess.JChess.logic.pieces;

import com.chess.JChess.logic.board.HexBoard;
import com.chess.JChess.logic.board.HexDirection;
import com.chess.JChess.logic.board.HexPosition;
import com.chess.JChess.logic.board.HexUtils;
import com.chess.JChess.model.dto.PieceColor;
import com.chess.JChess.model.dto.PieceType;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the Rook piece in Hexagonal Chess.
 * <p>
 * The Rook moves in straight lines along the 6 <b>orthogonal</b> axes (through the flat edges of the hexagons).
 * It has unlimited range until blocked by a friendly piece or after capturing an enemy piece.
 * </p>
 */
public class RookPiece extends BasePiece {

    /**
     * Constructs a new Rook piece with the specified owner color.
     *
     * @param color The color of the player who owns this Rook.
     */
    public RookPiece(PieceColor color) {
        super(color, PieceType.ROOK);
    }

    /**
     * Generates all valid moves for the Rook from a given position.
     * <p>
     * Iterates through all 6 {@link HexDirection#ORTHOGONAL} directions.
     * Uses the shared {@link HexUtils#slide} utility to calculate the ray of valid moves
     * until the board edge or an obstacle is reached.
     * </p>
     *
     * @param board The current game board state.
     * @param from  The starting position of the Rook.
     * @return A list of valid {@link HexPosition}s representing the sliding paths.
     */
    @Override
    public List<HexPosition> generateMoves(HexBoard board, HexPosition from) {
        List<HexPosition> moves = new ArrayList<>();

        // Rooks slide in all 6 ORTHOGONAL directions
        for (HexDirection dir : HexDirection.ORTHOGONAL) {
            // HexUtils.slide handles the loop, board boundaries, and capture logic
            moves.addAll(HexUtils.slide(board, from, dir));
        }

        return moves;
    }

    /**
     * Validates if a specific move is a legal straight-line slide for a Rook.
     * <p>
     * <b>Algorithm:</b>
     * In a hexagonal grid using Cube Coordinates (q, r, s), a straight orthogonal line
     * exists if and only if <b>exactly one</b> coordinate remains constant between the start and end.
     * (e.g., if {@code start.q == end.q}, the move is along the 'q' axis).
     * </p>
     *
     * @param board The game board to check for obstructions.
     * @param start The starting position.
     * @param end   The target position.
     * @return {@code true} if the move is linear and the path is clear of obstacles.
     */
    @Override
    public boolean isValidMove(HexBoard board, HexPosition start, HexPosition end) {
        // 1. Must be a straight line (one coordinate hasn't changed)
        // If q, r, AND s all change, it is NOT an orthogonal move.
        if (start.q() != end.q() && start.r() != end.r() && start.s() != end.s()) {
            return false;
        }

        // 2. Path must be clear
        // Delegates to the board's linear interpolation logic to check intervening cells
        return board.isPathClear(start, end);
    }
}