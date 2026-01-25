package com.chess.JChess.logic.pieces;

import com.chess.JChess.logic.board.HexBoard;
import com.chess.JChess.logic.board.HexDirection;
import com.chess.JChess.logic.board.HexPosition;
import com.chess.JChess.logic.board.HexUtils;
import com.chess.JChess.model.dto.PieceColor;
import com.chess.JChess.model.dto.PieceType;

import java.util.ArrayList;
import java.util.List;

public class QueenPiece extends BasePiece {

    public QueenPiece(PieceColor color) {
        super(color, PieceType.QUEEN);
    }

    @Override
    public List<HexPosition> generateMoves(HexBoard board, HexPosition from) {
        List<HexPosition> moves = new ArrayList<>();

        // Queen slides in ALL directions (6 Orthogonal + 6 Diagonal)
        // Ensure your HexDirection enum has an 'ALL' list combining both
        for (HexDirection dir : HexDirection.ALL) {
            moves.addAll(HexUtils.slide(board, from, dir));
        }

        return moves;
    }

    // Inside QueenPiece.java

    @Override
    public boolean isValidMove(HexBoard board, HexPosition start, HexPosition end) {
        int dq = end.q() - start.q();
        int dr = end.r() - start.r();
        int ds = end.s() - start.s();

        int stepQ = 0, stepR = 0, stepS = 0;

        // --- 1. STRAIGHT LINE (Rook Logic) ---
        if (dq == 0 || dr == 0 || ds == 0) {
            if (dq == 0 && dr == 0 && ds == 0) return false;

            if (dq != 0) stepQ = (dq > 0) ? 1 : -1;
            if (dr != 0) stepR = (dr > 0) ? 1 : -1;
            if (ds != 0) stepS = (ds > 0) ? 1 : -1;
        }

        // --- 2. DIAGONAL LINE (Bishop Logic) ---
        else if (dq == dr || dq == ds || dr == ds) {
            if (dq == dr) {
                stepQ = (dq > 0) ? 1 : -1;
                stepR = (dr > 0) ? 1 : -1;
                stepS = (ds > 0) ? 2 : -2; // FIXED
            } else if (dq == ds) {
                stepQ = (dq > 0) ? 1 : -1;
                stepS = (ds > 0) ? 1 : -1;
                stepR = (dr > 0) ? 2 : -2; // FIXED
            } else if (dr == ds) {
                stepR = (dr > 0) ? 1 : -1;
                stepS = (ds > 0) ? 1 : -1;
                stepQ = (dq > 0) ? 2 : -2; // FIXED
            }
        }
        else {
            return false; // Not a valid move
        }

        // --- 3. Walk the Path ---
        HexPosition current = start;
        for (int i = 0; i < 20; i++) {
            current = new HexPosition(
                    current.q() + stepQ,
                    current.r() + stepR,
                    current.s() + stepS
            );

            if (current.equals(end)) return true;
            if (board.isOccupied(current)) return false;
        }

        return false;
    }
}