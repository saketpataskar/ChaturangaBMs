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
        placeArmyLayered(PieceColor.WHITE, 0);
        placeArmyLayered(PieceColor.BLACK, 2);
        placeArmyLayered(PieceColor.RED, 4);
    }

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
        // MOVED SUPER PAWN HERE
        for (int i = 0; i < 10; i++) {
            BasePiece piece;
            if (i == 5) {
                piece = new SuperPawnPiece(color);
            } else {
                piece = new PawnPiece(color);
            }

            placeRotated(-R + i, R - 1, piece, rotationSteps);
        }

        for (int i = 0; i < 9; i++) {
            placeRotated((-R + 1) + i, R - 2, new PawnPiece(color), rotationSteps);
        }
    }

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

    private HexPosition rotate60(HexPosition p) {
        return new HexPosition(-p.r(), -p.s(), -p.q());
    }
}