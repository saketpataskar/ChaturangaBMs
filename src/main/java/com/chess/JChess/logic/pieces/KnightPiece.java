package com.chess.JChess.logic.pieces;

import com.chess.JChess.logic.board.HexBoard;
import com.chess.JChess.logic.board.HexPosition;
import com.chess.JChess.model.dto.PieceColor;
import com.chess.JChess.model.dto.PieceType;

import java.util.ArrayList;
import java.util.List;

public class KnightPiece extends BasePiece {

    // The 12 specific vectors for a Knight jump in Cube Coordinates.
    // Logic: A Knight moves 2 steps in one direction, then 1 step in another.
    // Mathematically: Permutations of (±1, ±2, ∓3).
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

    public KnightPiece(PieceColor color) {
        super(color, PieceType.KNIGHT);
    }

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

    // Knight.java
    @Override
    public boolean isValidMove(HexBoard board, HexPosition start, HexPosition end) {
        int dq = Math.abs(start.q() - end.q());
        int dr = Math.abs(start.r() - end.r());
        int ds = Math.abs(start.s() - end.s());

        // A valid knight move has displacements like (1, 2, 3) in some order.
        // Sum of abs diffs must be 4? No.
        // Standard Hex Knight jump coordinates are permutations of (+1, -2, +1) or (+2, -3, +1).
        // Let's use the exact permutations for 3-player/Gliński knight:
        // It is 2 steps in a cardinal direction, 1 step side.

        // The permutations of differences for a valid Knight move are:
        // (1, 2, 3) -> Sum is 6. Distance formula (sum/2) = 3.
        // But a straight line distance 3 is also sum 6 (3, 0, 3).

        // So: Distance must be 3 AND no coordinate difference is 0 (which would imply straight line).
        // Wait, (3, 0, 3) implies straight line. (1, 2, 3) implies knight.

        return (dq + dr + ds) / 2 == 3 && dq != 0 && dr != 0 && ds != 0;
    }
}