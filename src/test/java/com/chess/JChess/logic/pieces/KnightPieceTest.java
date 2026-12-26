package com.chess.JChess.logic.pieces;

import com.chess.JChess.logic.board.HexBoard;
import com.chess.JChess.logic.board.HexPosition;
import com.chess.JChess.model.dto.PieceColor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class KnightPieceTest {

    private HexBoard board;
    private KnightPiece knight;

    @BeforeEach
    void setUp() {
        board = new HexBoard(8);
        knight = new KnightPiece(PieceColor.WHITE);
    }

    @Test
    void testStandardKnightJump() {
        HexPosition startPos = new HexPosition(0, 0, 0);
        board.placePiece(startPos, knight);

        List<HexPosition> moves = knight.generateMoves(board, startPos);

        // In Hex Chess, a Knight usually moves 2 steps in one direction, then 1 step to the side.
        // Or simply: vector (1, -3, 2) and its rotations.
        // Let's verify at least one standard jump landing spot exists.

        // A common hex knight jump vector is (1, -3, 2)
        HexPosition expectedJump = new HexPosition(1, -3, 2);

        // Note: If your engine uses different vector math for knights,
        // check your KnightPiece.java to confirm the coordinate, but (1,-3,2) is standard.
        assertTrue(moves.contains(expectedJump), "Knight should be able to jump to (1, -3, 2)");
    }

    @Test
    void testJumpOverObstacles() {
        HexPosition startPos = new HexPosition(0, 0, 0);
        board.placePiece(startPos, knight);

        // BLOCKADE: Place pieces surrounding the Knight
        // In a normal slide, this would trap the piece.
        board.placePiece(new HexPosition(0, -1, 1), new PawnPiece(PieceColor.WHITE)); // Direct North
        board.placePiece(new HexPosition(1, -2, 1), new PawnPiece(PieceColor.BLACK)); // Diagonal

        List<HexPosition> moves = knight.generateMoves(board, startPos);

        // The Knight should IGNORE those blockers and still reach its target
        HexPosition expectedJump = new HexPosition(1, -3, 2);

        assertTrue(moves.contains(expectedJump), "Knight should jump OVER obstacles");
    }

    @Test
    void testCaptureLogic() {
        HexPosition startPos = new HexPosition(0, 0, 0);
        board.placePiece(startPos, knight);

        // Place an ENEMY at the landing spot
        HexPosition landingSpot = new HexPosition(1, -3, 2);
        board.placePiece(landingSpot, new PawnPiece(PieceColor.BLACK));

        List<HexPosition> moves = knight.generateMoves(board, startPos);

        // Should be able to capture
        assertTrue(moves.contains(landingSpot), "Knight should capture enemy at landing spot");
    }

    @Test
    void testBlockedByFriendAtLanding() {
        HexPosition startPos = new HexPosition(0, 0, 0);
        board.placePiece(startPos, knight);

        // Place a FRIEND at the landing spot
        HexPosition landingSpot = new HexPosition(1, -3, 2);
        board.placePiece(landingSpot, new PawnPiece(PieceColor.WHITE));

        List<HexPosition> moves = knight.generateMoves(board, startPos);

        // Should NOT land there (Friendly Fire)
        assertFalse(moves.contains(landingSpot), "Knight cannot land on a friendly piece");
    }
}