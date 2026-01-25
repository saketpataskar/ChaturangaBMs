package com.chess.JChess.logic.pieces;

import com.chess.JChess.logic.board.HexBoard;
import com.chess.JChess.logic.board.HexPosition;
import com.chess.JChess.model.dto.PieceColor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class KingPieceTest {

    private HexBoard board;
    private KingPiece king;

    @BeforeEach
    void setUp() {
        board = new HexBoard(8);
        king = new KingPiece(PieceColor.WHITE);
    }

    @Test
    void testKingMovesOneStepOnly() {
        HexPosition startPos = new HexPosition(0, 0, 0);
        board.placePiece(startPos, king);

        List<HexPosition> moves = king.generateMoves(board, startPos);

        // 1. Verify he can move to immediate neighbors (Distance = 1)
        // Orthogonal neighbor (North)
        assertTrue(moves.contains(new HexPosition(0, -1, 1)), "King should move 1 step North");
        // Diagonal neighbor (North-East)
        assertTrue(moves.contains(new HexPosition(1, -2, 1)), "King should move 1 step Diagonally");

        // 2. Verify he CANNOT move two steps (Distance = 2)
        // Orthogonal far (North)
        assertFalse(moves.contains(new HexPosition(0, -2, 2)), "King cannot move 2 steps");
    }

    @Test
    void testKingCapture() {
        HexPosition startPos = new HexPosition(0, 0, 0);
        board.placePiece(startPos, king);

        // Place an ENEMY on a neighboring tile
        HexPosition enemyPos = new HexPosition(0, -1, 1);
        board.placePiece(enemyPos, new PawnPiece(PieceColor.BLACK));

        List<HexPosition> moves = king.generateMoves(board, startPos);

        // King should be able to capture
        assertTrue(moves.contains(enemyPos), "King should be able to capture adjacent enemy");
    }

    @Test
    void testKingBlockedByFriend() {
        HexPosition startPos = new HexPosition(0, 0, 0);
        board.placePiece(startPos, king);

        // Place a FRIEND on a neighboring tile
        HexPosition friendPos = new HexPosition(0, -1, 1);
        board.placePiece(friendPos, new PawnPiece(PieceColor.WHITE));

        List<HexPosition> moves = king.generateMoves(board, startPos);

        // King should NOT be able to move there
        assertFalse(moves.contains(friendPos), "King cannot capture friendly piece");
    }
}