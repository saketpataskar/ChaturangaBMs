package com.chess.JChess.logic.pieces;

import com.chess.JChess.logic.board.HexBoard;
import com.chess.JChess.logic.board.HexDirection;
import com.chess.JChess.logic.board.HexPosition;
import com.chess.JChess.model.PieceColor;
import com.chess.JChess.model.PieceType;

import java.util.ArrayList;
import java.util.List;

public class BishopPiece extends BasePiece {

    public BishopPiece(PieceColor color) {
        super(color, PieceType.BISHOP);
    }

    @Override
    public List<HexPosition> generateMoves(HexBoard board, HexPosition from) {
        List<HexPosition> moves = new ArrayList<>();

        // Loop through the 6 DIAGONAL directions defined in our Enum
        for (HexDirection dir : HexDirection.DIAGONAL) {

            // Use the standard sliding logic, but with diagonal vectors
            HexPosition current = from;

            while (true) {
                current = current.add(dir.getVector());

                // 1. Off Board?
                if (!board.isValidPosition(current)) break;

                // 2. Occupied?
                if (board.isOccupied(current)) {
                    // Capture enemy?
                    if (board.getPiece(current).getColor() != this.color) {
                        moves.add(current);
                    }
                    break; // Blocked (either by friend or after capturing enemy)
                }

                // 3. Empty?
                moves.add(current);
            }
        }
        return moves;
    }

    @Override
    public boolean isValidMove(HexBoard board, HexPosition start, HexPosition end) {
        int dq = Math.abs(start.q() - end.q());
        int dr = Math.abs(start.r() - end.r());
        int ds = Math.abs(start.s() - end.s());

        // Check if deltas are (x, x, 2x)
        boolean isDiagonal = (dq == dr && ds == dq + dr) ||
                (dq == ds && dr == dq + ds) ||
                (dr == ds && dq == dr + ds);

        if (!isDiagonal) return false;

        return board.isPathClear(start, end);
    }
}