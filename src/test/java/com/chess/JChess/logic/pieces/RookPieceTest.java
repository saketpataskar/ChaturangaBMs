package com.chess.JChess.logic.pieces;

import com.chess.JChess.logic.board.HexBoard;
import com.chess.JChess.logic.board.HexPosition;
import com.chess.JChess.model.dto.PieceColor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class RookPieceTest {

    private HexBoard board;
    private RookPiece rook;

    @BeforeEach
    void setUp() {
        // Radius 8 to match your game
        board = new HexBoard(8);
        rook = new RookPiece(PieceColor.WHITE);
    }

    @Test
    void testStandardOrthogonalMove() {
        HexPosition startPos = new HexPosition(0, 0, 0);
        board.placePiece(startPos, rook);

        List<HexPosition> moves = rook.generateMoves(board, startPos);

        // 1. Verify it has moves
        assertFalse(moves.isEmpty(), "Rook should move on an empty board");

        // 2. Verify Specific Directions
        // In Hex Cube coordinates, straight lines have one coordinate constant.
        // Example: The "North" line has q = 0. So (0, -1, 1), (0, -2, 2) should be valid.

        HexPosition northOne = new HexPosition(0, -1, 1);
        HexPosition northTwo = new HexPosition(0, -2, 2);

        assertTrue(moves.contains(northOne), "Rook should be able to move North (1 step)");
        assertTrue(moves.contains(northTwo), "Rook should be able to move North (2 steps)");
    }

    @Test
    void testBlockedByFriend() {
        HexPosition startPos = new HexPosition(0, 0, 0);
        board.placePiece(startPos, rook);

        // Place a WHITE Pawn 2 steps to the North
        HexPosition obstacle = new HexPosition(0, -2, 2);
        board.placePiece(obstacle, new PawnPiece(PieceColor.WHITE));

        List<HexPosition> moves = rook.generateMoves(board, startPos);

        // 1. Should reach the tile BEFORE the friend
        assertTrue(moves.contains(new HexPosition(0, -1, 1)), "Should move up to the friend");

        // 2. Should NOT capture the friend
        assertFalse(moves.contains(obstacle), "Cannot capture friendly piece");

        // 3. Should NOT jump over the friend
        assertFalse(moves.contains(new HexPosition(0, -3, 3)), "Cannot jump over friendly piece");
    }

    @Test
    void testCaptureEnemy() {
        HexPosition startPos = new HexPosition(0, 0, 0);
        board.placePiece(startPos, rook);

        // Place a BLACK Pawn 2 steps to the North
        HexPosition enemy = new HexPosition(0, -2, 2);
        board.placePiece(enemy, new PawnPiece(PieceColor.BLACK));

        List<HexPosition> moves = rook.generateMoves(board, startPos);

        // Rook SHOULD be able to take the enemy
        assertTrue(moves.contains(enemy), "Rook should capture enemy");

        // Rook should NOT go past the enemy (no jumping)
        assertFalse(moves.contains(new HexPosition(0, -3, 3)), "Cannot move past captured piece");
    }
}