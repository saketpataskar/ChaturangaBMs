package com.chess.JChess.logic.pieces;

import com.chess.JChess.logic.board.HexBoard;
import com.chess.JChess.logic.board.HexDirection;
import com.chess.JChess.logic.board.HexPosition;
import com.chess.JChess.model.dto.PieceColor;
import com.chess.JChess.model.dto.PieceType;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the Bishop piece in Hexagonal Chess.
 * <p>
 * The Bishop moves exclusively on <b>diagonal</b> paths.
 * Unlike square chess where bishops are confined to a single color,
 * hexagonal bishops traverse cells using the unique 3-axis diagonal geometry.
 * </p>
 */
public class BishopPiece extends BasePiece {

    /**
     * Constructs a new Bishop piece with the specified owner color.
     *
     * @param color The color of the player who owns this piece.
     */
    public BishopPiece(PieceColor color) {
        super(color, PieceType.BISHOP);
    }

    /**
     * Generates all valid moves for this Bishop from a given position.
     * <p>
     * Iterates through all 6 diagonal directions defined in {@link HexDirection#DIAGONAL}.
     * It uses standard sliding logic:
     * <ul>
     * <li>Continue adding positions until the board edge is reached.</li>
     * <li>Stop immediately if a friendly piece is hit (Blocked).</li>
     * <li>Stop after adding the position if an enemy piece is hit (Capture).</li>
     * </ul>
     * </p>
     *
     * @param board The current game board state.
     * @param from  The starting position of the Bishop.
     * @return A list of all reachable {@link HexPosition}s.
     */
    @Override
    public List<HexPosition> generateMoves(HexBoard board, HexPosition from) {
        List<HexPosition> moves = new ArrayList<>();

        // Loop through the 6 DIAGONAL directions defined in our Enum
        for (HexDirection dir : HexDirection.DIAGONAL) {

            // Use the standard sliding logic, but with diagonal vectors
            HexPosition current = from;

            while (true) {
                current = current.add(dir.getVector());

                // 1. Off Board?
                if (!board.isValidPosition(current)) break;

                // 2. Occupied?
                if (board.isOccupied(current)) {
                    // Capture enemy?
                    if (board.getPiece(current).getColor() != this.color) {
                        moves.add(current);
                    }
                    break; // Blocked (either by friend or after capturing enemy)
                }

                // 3. Empty?
                moves.add(current);
            }
        }
        return moves;
    }

    /**
     * Validates if a specific move from 'start' to 'end' is legal for a Bishop.
     * <p>
     * This method manually calculates the path step-by-step to ensure no obstacles exist.
     * It determines the correct diagonal vector (delta) and iterates through the path.
     * </p>
     *
     * @param board The game board to check for obstructions.
     * @param start The starting position.
     * @param end   The target destination.
     * @return {@code true} if the path is diagonal and clear of obstacles (excluding the final capture target).
     */
    @Override
    public boolean isValidMove(HexBoard board, HexPosition start, HexPosition end) {
        int dq = end.q() - start.q();
        int dr = end.r() - start.r();
        int ds = end.s() - start.s();

        int stepQ = 0, stepR = 0, stepS = 0;

        // --- 1. Determine Diagonal Direction ---
        // In hex grids, diagonals are characterized by one coordinate remaining unchanged
        // relative to the other two, or specific ratios.
        // Here we identify which of the 3 axes is the primary direction of movement.

        if (dq == dr) {
            // q and r move 1 step, s moves 2 steps (opposing)
            if (dq == 0) return false;
            stepQ = (dq > 0) ? 1 : -1;
            stepR = (dr > 0) ? 1 : -1;
            stepS = (ds > 0) ? 2 : -2; // FIXED: Moves TOWARDS the target
        }
        else if (dq == ds) {
            if (dq == 0) return false;
            stepQ = (dq > 0) ? 1 : -1;
            stepS = (ds > 0) ? 1 : -1;
            stepR = (dr > 0) ? 2 : -2; // FIXED
        }
        else if (dr == ds) {
            if (dr == 0) return false;
            stepR = (dr > 0) ? 1 : -1;
            stepS = (ds > 0) ? 1 : -1;
            stepQ = (dq > 0) ? 2 : -2; // FIXED
        }
        else {
            return false; // Not a valid diagonal path
        }

        // --- 2. Check the Path for Obstacles ---
        HexPosition current = start;

        // Safety loop to prevent infinite loops (max board diameter is small enough)
        for (int i = 0; i < 20; i++) {
            current = new HexPosition(
                    current.q() + stepQ,
                    current.r() + stepR,
                    current.s() + stepS
            );

            // Found destination?
            if (current.equals(end)) return true;

            // Blocked by any piece?
            if (board.isOccupied(current)) return false;
        }

        return false;
    }
}