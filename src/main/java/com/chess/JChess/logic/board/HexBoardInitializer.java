package com.chess.JChess.logic.board;

import com.chess.JChess.logic.pieces.*;
import com.chess.JChess.model.PieceColor;
import com.chess.JChess.model.PieceType;

public class HexBoardInitializer {

    private final HexBoard board;

    public HexBoardInitializer(HexBoard board) {
        this.board = board;
    }

    public void initialize() {
        // We define the setup for WHITE (assumed to be at the "bottom" South).
        // Then we automatically place BLACK and GOLD by rotating the coordinates.

        setupSymmetricPieces();
    }

    private void setupSymmetricPieces() {
        int rBack = board.getRadius();      // Now 7
        int rPawn = board.getRadius() - 1;  // Now 6

        // Range will now be -7 to 0 (8 tiles)
        int qStart = -board.getRadius();
        int qEnd = 0;

        for (int q = qStart; q <= qEnd; q++) {
            int sBack = -q - rBack;
            int sPawn = -q - rPawn;

            // Place Pieces
            placePieceSet(q, rBack, sBack, PieceColor.WHITE, 0);
            placePieceSet(q, rBack, sBack, PieceColor.BLACK, 1);
            placePieceSet(q, rBack, sBack, PieceColor.RED, 2);

            // Place Pawns
            placePawnRotated(q, rPawn, sPawn, PieceColor.WHITE, 0);
            placePawnRotated(q, rPawn, sPawn, PieceColor.BLACK, 1);
            placePawnRotated(q, rPawn, sPawn, PieceColor.RED, 2);
        }
    }

    private void placePieceSet(int q, int r, int s, PieceColor color, int rotationSteps) {
        // --- FIX: ADJUST OFFSET CALCULATION ---
        // Old Logic: q + (6 / 2) = q + 3.  Range [-6,0] -> [-3, 3] (7 items)
        // New Logic: q + (7 + 1) / 2 = q + 4. Range [-7,0] -> [-3, 4] (8 items)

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

        // Apply rotation 120 degrees per step
        for (int i = 0; i < rotationSteps; i++) {
            pos = rotate120(pos);
        }

        if (board.isInsideBoard(pos)) {
            board.placePiece(pos, piece);
        }
    }

    // Helper: Rotates a cube coordinate 120 degrees Clockwise
    private HexPosition rotate120(HexPosition p) {
        // Logic: (q, r, s) -> (s, q, r) is a 120 degree rotation
        return new HexPosition(p.s(), p.q(), p.r());
    }

    private BasePiece getMainPieceForOffset(int offset, PieceColor color) {
        // This maps the linear index of the back rank to actual Pieces.
        // Adjust these indices based on exactly how you want your army arranged.
        // Example for a standard setup:
        // Rook, Knight, Bishop, Queen, King, Bishop, Knight, Rook

        // Note: You might need to tweak "offset" values depending on your exact board radius.
        // Assuming Radius 6, 'q' runs -6 to 0.
        // -6: Rook
        // -5: Knight
        // -4: Bishop
        // -3: Queen / King
        // ...

        // This switch is simpler than the "if" chain
        return switch (offset) {
            case -3 -> new RookPiece(color);
            case -2 -> new KnightPiece(color);
            case -1 -> new BishopPiece(color);
            case 0  -> new KingPiece(color);
            case 1  -> new QueenPiece(color);
            case 2  -> new BishopPiece(color);
            case 3  -> new KnightPiece(color);
            case 4  -> new RookPiece(color);
            default -> null; // Empty spaces if board is wider than pieces
        };
    }
}