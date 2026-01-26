package com.chess.JChess.logic.pieces;

import com.chess.JChess.logic.board.HexBoard;
import com.chess.JChess.logic.board.HexPosition;
import com.chess.JChess.model.dto.PieceColor;
import com.chess.JChess.model.dto.PieceType;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the Knight piece in Hexagonal Chess.
 * <p>
 * The Knight moves in an "L-shape" pattern, jumping over other pieces.
 * In a hexagonal grid, this corresponds to moving 2 steps in a cardinal direction
 * and then 1 step to the side.
 * <p>
 * This movement is visually identical to standard chess but mathematically distinct
 * due to the 3-axis coordinate system.
 */
public class KnightPiece extends BasePiece {

    /**
     * The 12 specific vector permutations for a valid Knight jump in Cube Coordinates.
     * <p>
     * <b>Logic:</b>
     * A Knight jump consists of displacements that result in a coordinate change of (±1, ±2, ∓3).
     * This defines the 12 possible landing spots around a central hex.
     * </p>
     */
    private static final List<HexPosition> JUMP_VECTORS = List.of(
            // 2 North, 1 Side
            new HexPosition(1, -3, 2), new HexPosition(-1, -2, 3),

            // 2 North-East, 1 Side
            new HexPosition(2, -3, 1), new HexPosition(3, -2, -1),

            // 2 South-East, 1 Side
            new HexPosition(3, -1, -2), new HexPosition(2, 1, -3),

            // 2 South, 1 Side
            new HexPosition(1, 2, -3), new HexPosition(-1, 3, -2),

            // 2 South-West, 1 Side
            new HexPosition(-2, 3, -1), new HexPosition(-3, 2, 1),

            // 2 North-West, 1 Side
            new HexPosition(-3, 1, 2), new HexPosition(-2, -1, 3)
    );

    /**
     * Constructs a new Knight piece with the specified owner color.
     *
     * @param color The color of the player who owns this Knight.
     */
    public KnightPiece(PieceColor color) {
        super(color, PieceType.KNIGHT);
    }

    /**
     * Generates all valid moves for the Knight from a given position.
     * <p>
     * Iterates through the 12 pre-calculated {@link #JUMP_VECTORS}.
     * Unlike sliding pieces, the Knight ignores intervening pieces ("jumps").
     * </p>
     *
     * @param board The current game board state.
     * @param from  The starting position of the Knight.
     * @return A list of valid {@link HexPosition}s, including empty tiles and enemy captures.
     */
    @Override
    public List<HexPosition> generateMoves(HexBoard board, HexPosition from) {
        List<HexPosition> moves = new ArrayList<>();

        for (HexPosition vec : JUMP_VECTORS) {
            // Calculate target position
            HexPosition target = from.add(vec);

            // 1. Is it on the board?
            if (board.isValidPosition(target)) {

                // 2. Is it empty OR occupied by enemy?
                if (!board.isOccupied(target)) {
                    moves.add(target);
                } else if (board.getPiece(target).getColor() != this.color) {
                    moves.add(target); // Capture
                }
                // If occupied by friend, do nothing.
            }
        }
        return moves;
    }

    /**
     * Validates if a specific move is a legal Knight jump.
     * <p>
     * <b>Algorithm:</b>
     * In Cube Coordinates, a Knight jump always results in a total coordinate displacement sum of 6.
     * (e.g., |1| + |2| + |-3| = 6).
     * <br>
     * Additionally, to distinguish it from a straight-line move of distance 3 (e.g., |3| + |0| + |-3| = 6),
     * we verify that <b>no coordinate delta is zero</b>.
     * </p>
     *
     * @param board The game board.
     * @param start The starting position.
     * @param end   The target position.
     * @return {@code true} if the displacement matches the Knight's unique (1, 2, 3) pattern.
     */
    @Override
    public boolean isValidMove(HexBoard board, HexPosition start, HexPosition end) {
        int dq = Math.abs(start.q() - end.q());
        int dr = Math.abs(start.r() - end.r());
        int ds = Math.abs(start.s() - end.s());

        // A valid knight move has displacements like (1, 2, 3) in some order.
        // Logic check:
        // 1. Total Manhattan distance must be 6 (which means effective hex distance is 3).
        // 2. No individual coordinate delta can be 0.
        //    (If one was 0, it would mean a straight line move, which is invalid for a Knight).
        return (dq + dr + ds) / 2 == 3 && dq != 0 && dr != 0 && ds != 0;
    }
}