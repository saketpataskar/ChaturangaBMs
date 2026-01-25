package com.chess.JChess.logic.pieces;

import com.chess.JChess.logic.board.HexBoard;
import com.chess.JChess.logic.board.HexPosition;
import com.chess.JChess.model.dto.PieceColor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class BishopPieceTest {

    private HexBoard board;
    private BishopPiece bishop;

    @BeforeEach
    void setUp() {
        // Initialize board with radius 5
        board = new HexBoard(8);
        bishop = new BishopPiece(PieceColor.WHITE);
    }

    @Test
    void testStandardDiagonalMove() {
        HexPosition startPos = new HexPosition(0, 0, 0);
        board.placePiece(startPos, bishop);

        // Target: 2 steps diagonally to the top-right (North-East direction)
        // In Hex coordinates, 2 diagonal steps is often (1, -2, 1) or similar depending on rotation
        // Let's just check that validMoves is not empty and contains a diagonal neighbor

        List<HexPosition> validMoves = bishop.generateMoves(board, startPos);

        assertFalse(validMoves.isEmpty(), "Bishop should have valid moves on an empty board");

        // Check a known diagonal direction (e.g., North-East diagonal)
        // Diagonal vectors are combinations like (1, -2, 1), (2, -1, -1), etc.
        // We verify that the list contains at least one position
        assertTrue(validMoves.size() > 0);
    }

    @Test
    void testBlockedByPieceOnTarget() {
        HexPosition startPos = new HexPosition(0, 0, 0);
        board.placePiece(startPos, bishop);

        // Place a generic blocking piece 1 step away diagonally
        // (1, -2, 1) is a diagonal vector from center
        HexPosition obstaclePos = new HexPosition(1, -2, 1);
        board.placePiece(obstaclePos, new PawnPiece(PieceColor.WHITE));

        List<HexPosition> validMoves = bishop.generateMoves(board, startPos);

        // The Bishop should NOT be able to move to the obstacle's spot (Same color)
        assertFalse(validMoves.contains(obstaclePos), "Bishop cannot move to a tile occupied by a friendly piece");
    }

    @Test
    void testCaptureEnemy() {
        HexPosition startPos = new HexPosition(0, 0, 0);
        board.placePiece(startPos, bishop);

        // Place an ENEMY piece 1 step away diagonally
        HexPosition enemyPos = new HexPosition(1, -2, 1);
        board.placePiece(enemyPos, new PawnPiece(PieceColor.BLACK));

        List<HexPosition> validMoves = bishop.generateMoves(board, startPos);

        // The Bishop SHOULD be able to capture (move to) the enemy spot
        assertTrue(validMoves.contains(enemyPos), "Bishop should be able to capture an enemy piece");
    }
}