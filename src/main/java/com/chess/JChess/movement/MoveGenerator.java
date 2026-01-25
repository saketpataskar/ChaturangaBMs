package com.chess.JChess.movement;

import com.chess.JChess.logic.board.HexBoard;
import com.chess.JChess.logic.board.HexCell;
import com.chess.JChess.logic.board.HexPosition;
import com.chess.JChess.logic.pieces.BasePiece;
import com.chess.JChess.model.dto.PieceColor;

import java.util.ArrayList;
import java.util.List;

/**
 * MoveGenerator is responsible for generating all pseudo-legal moves.
 * It connects the Board state to the Piece movement logic.
 */
public class MoveGenerator {

    /**
     * Returns all physically possible moves for a specific piece.
     * (Does not check for Check/Checkmate safety yet).
     */
    public List<HexPosition> generateMoves(HexBoard board, HexPosition from) {
        List<HexPosition> result = new ArrayList<>();

        BasePiece piece = board.getPiece(from);
        if (piece == null) {
            return result;
        }

        // Delegate to the piece's specific logic (Rook logic, Pawn logic, etc.)
        return piece.generateMoves(board, from);
    }

    /**
     * Returns every possible move for an entire player.
     * Used by the Game Engine to detect Checkmate (i.e., "Do I have any valid moves left?")
     */
    public List<HexMove> generateAllMovesForPlayer(HexBoard board, PieceColor color) {
        List<HexMove> allMoves = new ArrayList<>();

        // 1. Find all pieces belonging to this player
        // We use the new filterCells method from HexBoard
        List<HexCell> playerCells = board.filterCells(cell ->
                !cell.isEmpty() && cell.getPiece().getColor() == color
        );

        // 2. Generate moves for each piece
        for (HexCell cell : playerCells) {
            BasePiece piece = cell.getPiece();
            HexPosition from = cell.getPosition();

            List<HexPosition> destinations = piece.generateMoves(board, from);

            for (HexPosition to : destinations) {
                allMoves.add(new HexMove(from, to, piece));
            }
        }

        return allMoves;
    }

    /**
     * Internal Record to represent a specific move action.
     * Much cleaner than the old static class.
     */
    public record HexMove(
            HexPosition from,
            HexPosition to,
            BasePiece piece
    ) {
        @Override
        public String toString() {
            return String.format("%s %s: %s -> %s",
                    piece.getColor(), piece.getType(), from, to);
        }
    }
}