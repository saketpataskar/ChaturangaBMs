package com.chess.JChess.logic.pieces;

import com.chess.JChess.logic.board.HexBoard;
import com.chess.JChess.logic.board.HexPosition;
import com.chess.JChess.model.dto.PieceColor;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class PawnPieceTest {

    @Test
    void testWhitePawnMovesNorth() {

        HexBoard board = new HexBoard(8);
        PawnPiece whitePawn = new PawnPiece(PieceColor.WHITE);
        HexPosition start = new HexPosition(0, 0, 0);

        board.placePiece(start, whitePawn);

        List<HexPosition> moves = whitePawn.generateMoves(board, start);

        // White Forward: North (0, -1, 1) or North-East (1, -1, 0)
        boolean hasMoves = !moves.isEmpty();
        assertTrue(hasMoves, "White Pawn should have valid moves");
    }

    @Test
    void testBlackPawnMovesSouthEast() {
        // UPDATED: Radius 8
        HexBoard board = new HexBoard(8);
        PawnPiece blackPawn = new PawnPiece(PieceColor.BLACK);
        HexPosition start = new HexPosition(0, 0, 0);

        board.placePiece(start, blackPawn);

        List<HexPosition> moves = blackPawn.generateMoves(board, start);

        // Black Forward: South-East (1, 0, -1)
        assertFalse(moves.isEmpty(), "Black Pawn should have valid moves");
    }

    @Test
    void testRedPawnMovesSouthWest() {
        // UPDATED: Radius 8
        HexBoard board = new HexBoard(8);
        PawnPiece redPawn = new PawnPiece(PieceColor.RED);
        HexPosition start = new HexPosition(0, 0, 0);

        board.placePiece(start, redPawn);

        List<HexPosition> moves = redPawn.generateMoves(board, start);

        // Red Forward: South-West (-1, 1, 0)
        // If your logic is correct, this list should not be empty
        assertFalse(moves.isEmpty(), "Red Pawn should have valid moves");
    }
}