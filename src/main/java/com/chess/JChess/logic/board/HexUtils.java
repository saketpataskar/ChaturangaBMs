package com.chess.JChess.logic.board;

import com.chess.JChess.logic.pieces.BasePiece;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class providing common geometric operations for the Hexagonal Grid.
 * <p>
 * This class includes helper methods for calculating distances, finding neighbors,
 * and generating sliding paths (rays) for pieces like Rooks, Bishops, and Queens.
 * </p>
 */
public class HexUtils {

    /**
     * Calculates the distance between two hexagonal positions.
     * <p>
     * Uses the standard Cube Coordinate distance formula:
     * {@code (abs(dq) + abs(dr) + abs(ds)) / 2}
     * </p>
     *
     * @param a The first position.
     * @param b The second position.
     * @return The integer distance (number of steps) between the two tiles.
     */
    public static int distance(HexPosition a, HexPosition b) {
        return (Math.abs(a.q() - b.q()) +
                Math.abs(a.r() - b.r()) +
                Math.abs(a.s() - b.s())) / 2;
    }

    /**
     * Retrieves all valid neighboring positions surrounding a specific tile.
     * <p>
     * Iterates through all 6 primary {@link HexDirection}s and checks if
     * the resulting position exists on the board.
     * </p>
     *
     * @param board The current game board (used for boundary checks).
     * @param pos   The center position to find neighbors for.
     * @return A list of valid adjacent {@link HexPosition}s.
     */
    public static List<HexPosition> neighbors(HexBoard board, HexPosition pos) {
        List<HexPosition> list = new ArrayList<>();

        for (HexDirection dir : HexDirection.values()) {
            HexPosition next = pos.add(dir.getVector());

            if (board.isValidPosition(next)) {
                list.add(next);
            }
        }
        return list;
    }

    /**
     * Generates a "Sliding" path of moves in a specific direction.
     * Used by pieces with unlimited range (Rook, Bishop, Queen, Super Pawn).
     * <p>
     * <b>Logic:</b>
     * <ul>
     * <li>Continues adding positions in the given direction until the board edge or an obstacle is hit.</li>
     * <li>If an <b>Enemy</b> piece is hit, that position is added (Capture) and the path stops.</li>
     * <li>If a <b>Friendly</b> piece is hit, that position is NOT added (Blocked) and the path stops.</li>
     * </ul>
     * </p>
     *
     * @param board     The game board context.
     * @param start     The starting position of the moving piece (exclusive).
     * @param direction The {@link HexDirection} to slide towards.
     * @return A list of valid {@link HexPosition}s along the ray.
     */
    public static List<HexPosition> slide(HexBoard board, HexPosition start, HexDirection direction) {
        List<HexPosition> moves = new ArrayList<>();
        HexPosition current = start;

        // Get the color of the piece attempting to move
        BasePiece movingPiece = board.getPiece(start);
        if (movingPiece == null) return moves;

        while (true) {
            current = current.add(direction.getVector());

            // 1. Check if off board
            if (!board.isValidPosition(current)) break;

            // 2. Check occupancy
            BasePiece target = board.getPiece(current);

            if (target == null) {
                // Empty cell: Add and continue sliding
                moves.add(current);
            } else {
                // Occupied cell:
                // If enemy, we can capture (add move), but cannot go further (break)
                if (target.getColor() != movingPiece.getColor()) {
                    moves.add(current);
                }
                // If friend, we are blocked (don't add, just break)
                break;
            }
        }
        return moves;
    }
}