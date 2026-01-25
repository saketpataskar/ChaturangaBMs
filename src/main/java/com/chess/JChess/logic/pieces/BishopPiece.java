package com.chess.JChess.logic.pieces;

import com.chess.JChess.logic.board.HexBoard;
import com.chess.JChess.logic.board.HexDirection;
import com.chess.JChess.logic.board.HexPosition;
import com.chess.JChess.model.dto.PieceColor;
import com.chess.JChess.model.dto.PieceType;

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

    // Inside BishopPiece.java

    @Override
    public boolean isValidMove(HexBoard board, HexPosition start, HexPosition end) {
        int dq = end.q() - start.q();
        int dr = end.r() - start.r();
        int ds = end.s() - start.s();

        int stepQ = 0, stepR = 0, stepS = 0;

        // --- 1. Determine Diagonal Direction ---
        // We match the sign of the delta. If ds > 0, we must step +2. If ds < 0, we step -2.

        if (dq == dr) {
            // q and r move 1 step, s moves 2 steps (opposing)
            if (dq == 0) return false;
            stepQ = (dq > 0) ? 1 : -1;
            stepR = (dr > 0) ? 1 : -1;
            stepS = (ds > 0) ? 2 : -2; // FIXED: Moves TOWARDS the target
        }
        else if (dq == ds) {
            if (dq == 0) return false;
            stepQ = (dq > 0) ? 1 : -1;
            stepS = (ds > 0) ? 1 : -1;
            stepR = (dr > 0) ? 2 : -2; // FIXED
        }
        else if (dr == ds) {
            if (dr == 0) return false;
            stepR = (dr > 0) ? 1 : -1;
            stepS = (ds > 0) ? 1 : -1;
            stepQ = (dq > 0) ? 2 : -2; // FIXED
        }
        else {
            return false; // Not a valid diagonal
        }

        // --- 2. Check the Path ---
        HexPosition current = start;

        // Safety loop
        for (int i = 0; i < 20; i++) {
            current = new HexPosition(
                    current.q() + stepQ,
                    current.r() + stepR,
                    current.s() + stepS
            );

            // Found destination?
            if (current.equals(end)) return true;

            // Blocked by any piece?
            if (board.isOccupied(current)) return false;
        }

        return false;
    }
}