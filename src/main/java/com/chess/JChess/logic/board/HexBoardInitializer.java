package com.chess.JChess.logic.board;

import com.chess.JChess.logic.pieces.*;
import com.chess.JChess.model.PieceColor;

public class HexBoardInitializer {

    private final HexBoard board;

    public HexBoardInitializer(HexBoard board) {
        this.board = board;
    }

    public void initialize() {
        setupSymmetricPieces();
    }

    private void setupSymmetricPieces() {
        int rBack = board.getRadius();       // 7
        int rPawn1 = board.getRadius() - 1;  // 6
        int rPawn2 = board.getRadius() - 2;  // 5

        for (int q = -board.getRadius(); q <= 1; q++) {
            int sBack = -q - rBack;
            int sPawn1 = -q - rPawn1;

            // --- 1. SET PIECE COLORS CORRECTLY HERE ---

            // Rotation 0 (Bottom): Should be WHITE
            placePieceSet(q, rBack, sBack, PieceColor.WHITE, 0);

            // Rotation 1 (Top-Left): Should be BLACK
            placePieceSet(q, rBack, sBack, PieceColor.BLACK, 1);

            // Rotation 2 (Top-Right): Should be RED
            placePieceSet(q, rBack, sBack, PieceColor.RED, 2);

            // --- 2. SET PAWN COLORS CORRECTLY HERE ---

            // Rotation 0 (Bottom): WHITE Pawns
            placePawnRotated(q, rPawn1, sPawn1, PieceColor.WHITE, 0);

            // Rotation 1 (Top-Left): BLACK Pawns
            placePawnRotated(q, rPawn1, sPawn1, PieceColor.BLACK, 1);

            // Rotation 2 (Top-Right): RED Pawns
            placePawnRotated(q, rPawn1, sPawn1, PieceColor.RED, 2);
        }

        // --- Loop 2: Second Pawn Rank ---
        for (int q = -board.getRadius(); q <= 2; q++) {
            int sPawn2 = -q - rPawn2;

            placePawnRotated(q, rPawn2, sPawn2, PieceColor.WHITE, 0);
            placePawnRotated(q, rPawn2, sPawn2, PieceColor.BLACK, 1);
            placePawnRotated(q, rPawn2, sPawn2, PieceColor.RED, 2);
        }
    }

    private void placePieceSet(int q, int r, int s, PieceColor color, int rotationSteps) {
        int centerOffset = q + 4;
        BasePiece piece = getMainPieceForOffset(centerOffset, color);
        if (piece != null) {
            placeRotated(q, r, s, piece, rotationSteps);
        }
    }

    private void placePawnRotated(int q, int r, int s, PieceColor color, int rotationSteps) {
        placeRotated(q, r, s, new PawnPiece(color), rotationSteps);
    }

    private void placeRotated(int q, int r, int s, BasePiece piece, int rotationSteps) {
        HexPosition pos = new HexPosition(q, r, s);
        for (int i = 0; i < rotationSteps; i++) {
            pos = rotate120(pos);
        }
        // Only place the piece if the position is valid on the board
        if (board.isInsideBoard(pos)) {
            board.placePiece(pos, piece);
        }
    }

    private HexPosition rotate120(HexPosition p) {
        return new HexPosition(p.s(), p.q(), p.r());
    }

    private BasePiece getMainPieceForOffset(int offset, PieceColor color) {
        return switch (offset) {
            case -3 -> new RookPiece(color);
            case -2 -> new KnightPiece(color);
            case -1 -> new BishopPiece(color);
            case 0  -> new KingPiece(color);
            case 1  -> new QueenPiece(color);
            case 2  -> new BishopPiece(color);
            case 3  -> new KnightPiece(color);
            case 4  -> new RookPiece(color);
            default -> null;
        };
    }
}