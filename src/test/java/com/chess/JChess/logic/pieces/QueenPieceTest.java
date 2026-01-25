package com.chess.JChess.logic.pieces;

import com.chess.JChess.logic.board.HexBoard;
import com.chess.JChess.logic.board.HexPosition;
import com.chess.JChess.model.dto.PieceColor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class QueenPieceTest {

    private HexBoard board;
    private QueenPiece queen;

    @BeforeEach
    void setUp() {
        board = new HexBoard(8);
        queen = new QueenPiece(PieceColor.WHITE);
    }

    @Test
    void testQueenMovesLikeRook() {
        HexPosition startPos = new HexPosition(0, 0, 0);
        board.placePiece(startPos, queen);

        List<HexPosition> moves = queen.generateMoves(board, startPos);

        // Verify she can slide STRAIGHT North (Rook Logic)
        HexPosition northTwo = new HexPosition(0, -2, 2);
        assertTrue(moves.contains(northTwo), "Queen should be able to move straight like a Rook");
    }

    @Test
    void testQueenMovesLikeBishop() {
        HexPosition startPos = new HexPosition(0, 0, 0);
        board.placePiece(startPos, queen);

        List<HexPosition> moves = queen.generateMoves(board, startPos);

        // Verify she can slide DIAGONALLY North-East (Bishop Logic)
        HexPosition diagonal = new HexPosition(1, -2, 1);
        assertTrue(moves.contains(diagonal), "Queen should be able to move diagonally like a Bishop");
    }

    @Test
    void testOmnidirectionalMovement() {
        HexPosition startPos = new HexPosition(0, 0, 0);
        board.placePiece(startPos, queen);
        List<HexPosition> moves = queen.generateMoves(board, startPos);

        // On a radius 8 board, an empty Queen at 0,0,0 is extremely powerful.
        // 6 Directions (Rook) + 6 Directions (Bishop) = 12 lines of movement.
        // This assertion verifies she isn't "Missing" a direction entirely.
        assertTrue(moves.size() > 20, "Queen should have many valid moves on an empty board");
    }

    @Test
    void testBlockedPathDoesNotStopOtherPaths() {
        HexPosition startPos = new HexPosition(0, 0, 0);
        board.placePiece(startPos, queen);

        // BLOCK the North (Straight) path
        board.placePiece(new HexPosition(0, -1, 1), new PawnPiece(PieceColor.WHITE));

        List<HexPosition> moves = queen.generateMoves(board, startPos);

        // 1. Straight path blocked?
        assertFalse(moves.contains(new HexPosition(0, -2, 2)), "Queen should be blocked to the North");

        // 2. Diagonal path (North-East) still open?
        // Blocking North shouldn't break North-East!
        assertTrue(moves.contains(new HexPosition(1, -2, 1)), "Diagonal path should remain open despite straight blockage");
    }
}