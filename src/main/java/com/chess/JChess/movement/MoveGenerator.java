package com.chess.JChess.movement;

import com.chess.JChess.logic.board.HexBoard;
import com.chess.JChess.logic.board.HexPosition;
import com.chess.JChess.logic.pieces.BasePiece;

import java.util.ArrayList;
import java.util.List;

/**
 * MoveGenerator is responsible for generating all pseudo-legal moves
 * for a given piece on a given board.
 *
 * NOTE:
 *  - It does NOT check for check/checkmate.
 *  - It does NOT validate turn order.
 *  - It simply delegates to each piece's movement rules.
 *
 * Full legal validation happens in GameStateManager (Shreyas).
 */
public class MoveGenerator {

    /**
     * Returns all possible moves a piece can make from the given position.
     * These moves are NOT yet filtered for king safety.
     *
     * @param board HexBoard (radius = 5)
     * @param from starting position of the piece
     * @return list of reachable positions
     */
    public List<HexPosition> generateMoves(HexBoard board, HexPosition from) {

        List<HexPosition> result = new ArrayList<>();

        BasePiece piece = board.getPiece(from);
        if (piece == null)
            return result;

        // Delegate movement logic to the specific piece class
        List<HexPosition> basicMoves = piece.generateMoves(board, from);

        // Add them into result
        result.addAll(basicMoves);

        return result;
    }

    /**
     * Utility: Returns all moves for all pieces of a player.
     * Shreyas will use this to detect check, checkmate, pinned pieces, etc.
     */
    public List<HexMove> generateAllMovesForPlayer(HexBoard board, PieceColor color) {

        List<HexMove> allMoves = new ArrayList<>();

        board.getCellsWithPieces().forEach(cell -> {

            if (cell.getPiece().getColor() != color)
                return;

            BasePiece p = cell.getPiece();
            HexPosition from = cell.getPosition();

            List<HexPosition> destinations = p.generateMoves(board, from);

            for (HexPosition to : destinations) {
                allMoves.add(new HexMove(from, to, p));
            }
        });

        return allMoves;
    }

    /**
     * Simple struct-like class for a move.
     * NOT a DTO. Internal helper object.
     * Saket will define a different MoveRequest/MoveResponse DTO.
     */
    public static class HexMove {
        public final HexPosition from;
        public final HexPosition to;
        public final BasePiece piece;

        public HexMove(HexPosition from, HexPosition to, BasePiece piece) {
            this.from = from;
            this.to = to;
            this.piece = piece;
        }

        @Override
        public String toString() {
            return piece.getType() + " " + piece.getColor() + ": " + from + " -> " + to;
        }
    }
}
