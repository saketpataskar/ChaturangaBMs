package com.chess.JChess.logic.board;

import java.util.List;

public enum HexDirection {

    // --- ORTHOGONAL (Face/Edge Neighbors) ---
    // Used by: Rook, King, Pawn (Move), Knight (Start of jump)
    NORTH(0, -1, 1),
    NORTH_EAST(1, -1, 0),
    SOUTH_EAST(1, 0, -1),
    SOUTH(0, 1, -1),
    SOUTH_WEST(-1, 1, 0),
    NORTH_WEST(-1, 0, 1),

    // --- DIAGONAL (Vertex/Corner Neighbors) ---
    // Used by: Bishop, Pawn (Capture), Queen
    // Note: In pointy-top hexes, East and West are diagonals.

    DIAG_NORTH_EAST(1, -2, 1),   // Between North and North-East
    DIAG_EAST(2, -1, -1),        // Pure East
    DIAG_SOUTH_EAST(1, 1, -2),   // Between South-East and South
    DIAG_SOUTH_WEST(-1, 2, -1),  // Between South and South-West
    DIAG_WEST(-2, 1, 1),         // Pure West
    DIAG_NORTH_WEST(-1, -1, 2);  // Between North-West and North

    private final HexPosition vector;

    HexDirection(int q, int r, int s) {
        this.vector = new HexPosition(q, r, s);
    }

    public HexPosition getVector() {
        return vector;
    }

    // --- Helper Lists ---

    public static final List<HexDirection> ORTHOGONAL = List.of(
            NORTH, NORTH_EAST, SOUTH_EAST, SOUTH, SOUTH_WEST, NORTH_WEST
    );

    public static final List<HexDirection> DIAGONAL = List.of(
            DIAG_NORTH_EAST, DIAG_EAST, DIAG_SOUTH_EAST,
            DIAG_SOUTH_WEST, DIAG_WEST, DIAG_NORTH_WEST
    );

    public static final List<HexDirection> ALL = List.of(values());
}