package com.chess.JChess.logic.board;

import com.chess.JChess.logic.pieces.*;
import com.chess.JChess.model.dto.PieceColor;

/**
 * Responsible for setting up the initial state of the hexagonal chess board.
 * <p>
 * This class handles the placement of all pieces for the three players (White, Black, Red)
 * according to the standard Three-Player Hex Chess layout.
 * </p>
 */
public class HexBoardInitializer {

    private final HexBoard board;

    /**
     * Constructs a new initializer for the specified board.
     *
     * @param board The board instance to populate.
     */
    public HexBoardInitializer(HexBoard board) {
        this.board = board;
    }

    /**
     * Populates the board with the standard starting army configuration.
     * Places pieces for White, Black, and Red players.
     */
    public void initialize() {
        setupThreeLayerArmy();
    }

    /**
     * Places the armies for all three colors, rotated to their respective sides.
     * <p>
     * <ul>
     * <li>White: Rotation 0 (Bottom)</li>
     * <li>Black: Rotation 2 (Top Left, 120 degrees)</li>
     * <li>Red: Rotation 4 (Top Right, 240 degrees)</li>
     * </ul>
     * </p>
     */
    private void setupThreeLayerArmy() {
        placeArmyLayered(PieceColor.WHITE, 0);
        placeArmyLayered(PieceColor.BLACK, 2);
        placeArmyLayered(PieceColor.RED, 4);
    }

    /**
     * Places a single player's army using the layered approach.
     * <p>
     * The army consists of:
     * <ul>
     * <li><b>Layer 1 (Back Rank):</b> Major pieces (Rooks, Knights, Bishops, Queen, King).</li>
     * <li><b>Layer 2 (Middle Rank):</b> 10 Pawns, including the unique {@link SuperPawnPiece} at index 5.</li>
     * <li><b>Layer 3 (Front Rank):</b> 9 standard Pawns.</li>
     * </ul>
     * </p>
     *
     * @param color         The color of the army to place.
     * @param rotationSteps The number of 60-degree rotations to apply (0 for White, 2 for Black, 4 for Red).
     */
    private void placeArmyLayered(PieceColor color, int rotationSteps) {
        int R = board.getRadius();

        // --- LAYER 1: BACK RANK (9 Pieces) ---
        BasePiece[] backRank = {
                new RookPiece(color), new KnightPiece(color), new BishopPiece(color),
                new QueenPiece(color), new BishopPiece(color), new KingPiece(color),
                new BishopPiece(color), new KnightPiece(color), new RookPiece(color)
        };
        for (int i = 0; i < backRank.length; i++) {
            placeRotated(-R + i, R, backRank[i], rotationSteps);
        }

        // --- LAYER 2: 10 PAWNS (Middle Layer) ---
        // Places the Super Pawn slightly off-center (Index 5) in this layer.
        for (int i = 0; i < 10; i++) {
            BasePiece piece;
            if (i == 5) {
                piece = new SuperPawnPiece(color);
            } else {
                piece = new PawnPiece(color);
            }

            placeRotated(-R + i, R - 1, piece, rotationSteps);
        }

        // --- LAYER 3: 9 PAWNS (Front Layer) ---
        for (int i = 0; i < 9; i++) {
            placeRotated((-R + 1) + i, R - 2, new PawnPiece(color), rotationSteps);
        }
    }

    /**
     * Places a piece at a coordinate relative to White's perspective, then rotates it
     * to the correct player's side.
     *
     * @param q             The relative column coordinate.
     * @param r             The relative row coordinate.
     * @param piece         The piece to place.
     * @param rotationSteps Number of 60-degree clockwise rotations.
     */
    private void placeRotated(int q, int r, BasePiece piece, int rotationSteps) {
        int s = -q - r;
        HexPosition pos = new HexPosition(q, r, s);
        for (int i = 0; i < rotationSteps; i++) {
            pos = rotate60(pos);
        }
        if (board.isInsideBoard(pos)) {
            board.placePiece(pos, piece);
        }
    }

    /**
     * Rotates a hexagonal coordinate 60 degrees clockwise around the center (0,0,0).
     * <p>
     * Logic: (q, r, s) becomes (-r, -s, -q).
     * </p>
     *
     * @param p The position to rotate.
     * @return The new rotated position.
     */
    private HexPosition rotate60(HexPosition p) {
        return new HexPosition(-p.r(), -p.s(), -p.q());
    }
}