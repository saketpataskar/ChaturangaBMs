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
 * Represents the Queen piece in Hexagonal Chess.
 * <p>
 * The Queen is the most powerful piece, combining the movement capabilities of both
 * the {@link RookPiece} (Orthogonal sliding) and the {@link BishopPiece} (Diagonal sliding).
 * </p>
 * <p>
 * In a hexagonal grid, this means the Queen can slide in <b>12 distinct directions</b>:
 * <ul>
 * <li>6 Orthogonal directions (through edges).</li>
 * <li>6 Diagonal directions (through corners).</li>
 * </ul>
 * </p>
 */
public class QueenPiece extends BasePiece {

    /**
     * Constructs a new Queen piece with the specified owner color.
     *
     * @param color The color of the player who owns this Queen.
     */
    public QueenPiece(PieceColor color) {
        super(color, PieceType.QUEEN);
    }

    /**
     * Generates all valid moves for the Queen from a given position.
     * <p>
     * Iterates through all 12 available directions (defined in {@link HexDirection#ALL}).
     * Uses the standard sliding logic:
     * <ul>
     * <li>Extends rays until the board edge is reached.</li>
     * <li>Stops if blocked by a friendly piece.</li>
     * <li>Captures and stops if an enemy piece is encountered.</li>
     * </ul>
     * </p>
     *
     * @param board The current game board state.
     * @param from  The starting position of the Queen.
     * @return A list of all reachable {@link HexPosition}s in all 12 directions.
     */
    @Override
    public List<HexPosition> generateMoves(HexBoard board, HexPosition from) {
        List<HexPosition> moves = new ArrayList<>();

        // Queen slides in ALL directions (6 Orthogonal + 6 Diagonal)
        // Ensure your HexDirection enum has an 'ALL' list combining both
        for (HexDirection dir : HexDirection.ALL) {
            moves.addAll(HexUtils.slide(board, from, dir));
        }

        return moves;
    }

    /**
     * Validates if a specific move is legal for the Queen.
     * <p>
     * This method combines logic from both Rook and Bishop validation:
     * <ol>
     * <li><b>Orthogonal Check:</b> If one coordinate delta is 0, it behaves like a Rook.</li>
     * <li><b>Diagonal Check:</b> If two coordinate deltas are equal, it behaves like a Bishop.</li>
     * </ol>
     * If either condition matches, it then "walks" the path to ensure no pieces are blocking the way.
     * </p>
     *
     * @param board The game board to check for obstructions.
     * @param start The starting position.
     * @param end   The target destination.
     * @return {@code true} if the path is valid (straight or diagonal) and clear of obstacles.
     */
    @Override
    public boolean isValidMove(HexBoard board, HexPosition start, HexPosition end) {
        int dq = end.q() - start.q();
        int dr = end.r() - start.r();
        int ds = end.s() - start.s();

        int stepQ = 0, stepR = 0, stepS = 0;

        // --- 1. STRAIGHT LINE (Rook Logic) ---
        // A move is orthogonal if exactly one coordinate changes, but due to q+r+s=0,
        // it usually manifests as one coordinate staying constant (delta = 0).
        if (dq == 0 || dr == 0 || ds == 0) {
            if (dq == 0 && dr == 0 && ds == 0) return false; // Moving to self

            if (dq != 0) stepQ = (dq > 0) ? 1 : -1;
            if (dr != 0) stepR = (dr > 0) ? 1 : -1;
            if (ds != 0) stepS = (ds > 0) ? 1 : -1;
        }

        // --- 2. DIAGONAL LINE (Bishop Logic) ---
        // A move is diagonal if the change in two coordinates is identical.
        else if (dq == dr || dq == ds || dr == ds) {
            if (dq == dr) {
                stepQ = (dq > 0) ? 1 : -1;
                stepR = (dr > 0) ? 1 : -1;
                stepS = (ds > 0) ? 2 : -2; // Diagonals move faster on the 3rd axis
            } else if (dq == ds) {
                stepQ = (dq > 0) ? 1 : -1;
                stepS = (ds > 0) ? 1 : -1;
                stepR = (dr > 0) ? 2 : -2;
            } else if (dr == ds) {
                stepR = (dr > 0) ? 1 : -1;
                stepS = (ds > 0) ? 1 : -1;
                stepQ = (dq > 0) ? 2 : -2;
            }
        }
        else {
            return false; // Not a valid straight or diagonal move
        }

        // --- 3. Walk the Path ---
        // Verify that every tile strictly between start and end is empty.
        HexPosition current = start;
        for (int i = 0; i < 20; i++) { // Limit iterations to avoid infinite loops on bad math
            current = new HexPosition(
                    current.q() + stepQ,
                    current.r() + stepR,
                    current.s() + stepS
            );

            if (current.equals(end)) return true; // Reached destination
            if (board.isOccupied(current)) return false; // Path blocked
        }

        return false;
    }
}