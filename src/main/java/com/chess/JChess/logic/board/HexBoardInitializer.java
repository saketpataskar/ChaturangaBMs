package com.chess.JChess.logic.board;

import com.chess.JChess.logic.pieces.*;
import com.chess.JChess.model.dto.PieceColor;

public class HexBoardInitializer {

    private final HexBoard board;

    public HexBoardInitializer(HexBoard board) {
        this.board = board;
    }

    public void initialize() {
        setupThreeLayerArmy();
    }

    private void setupThreeLayerArmy() {
        // WHITE (Bottom) - 0 Rotations
        placeArmyLayered(PieceColor.WHITE, 0);

        // BLACK (Top Left) - 2 Rotations (120 degrees)
        placeArmyLayered(PieceColor.BLACK, 2);

        // RED (Top Right) - 4 Rotations (240 degrees)
        placeArmyLayered(PieceColor.RED, 4);
    }

    private void placeArmyLayered(PieceColor color, int rotationSteps) {
        int R = board.getRadius(); // Must be 8

        // --- LAYER 1: BACK RANK (9 Pieces) ---
        BasePiece[] backRank = {
                new RookPiece(color),
                new KnightPiece(color),
                new BishopPiece(color),
                new QueenPiece(color),
                new BishopPiece(color), // Middle Bishop
                new KingPiece(color),
                new BishopPiece(color),
                new KnightPiece(color),
                new RookPiece(color)
        };

        for (int i = 0; i < backRank.length; i++) {
            // FIXED: Removed the '0' (sDummy) argument
            placeRotated(-R + i, R, backRank[i], rotationSteps);
        }

        // --- LAYER 2: 10 PAWNS ---
        for (int i = 0; i < 10; i++) {
            // FIXED: Removed the '0' argument
            placeRotated(-R + i, R - 1, new PawnPiece(color), rotationSteps);
        }

        // --- LAYER 3: 9 PAWNS ---
        for (int i = 0; i < 9; i++) {
            // FIXED: Removed the '0' argument
            placeRotated((-R + 1) + i, R - 2, new PawnPiece(color), rotationSteps);
        }
    }

    // FIXED: Signature no longer has 'int sDummy'
    private void placeRotated(int q, int r, BasePiece piece, int rotationSteps) {
        // Enforce the cube coordinate rule: q + r + s = 0
        int s = -q - r;
        HexPosition pos = new HexPosition(q, r, s);

        // Apply 60-degree rotations 'rotationSteps' times
        for (int i = 0; i < rotationSteps; i++) {
            pos = rotate60(pos);
        }

        if (board.isInsideBoard(pos)) {
            board.placePiece(pos, piece);
        }
    }

    private HexPosition rotate60(HexPosition p) {
        return new HexPosition(-p.r(), -p.s(), -p.q());
    }
}