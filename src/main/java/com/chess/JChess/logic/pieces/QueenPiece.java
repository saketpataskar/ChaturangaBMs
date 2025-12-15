package com.chess.JChess.logic.pieces;

import com.chess.JChess.logic.board.HexBoard;
import com.chess.JChess.logic.board.HexDirection;
import com.chess.JChess.logic.board.HexPosition;
import com.chess.JChess.logic.board.HexUtils;
import com.chess.JChess.model.PieceColor;
import com.chess.JChess.model.PieceType;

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

    @Override
    public boolean isValidMove(HexBoard board, HexPosition start, HexPosition end) {
        // Check Rook logic (Straight)
        boolean isStraight = (start.q() == end.q() || start.r() == end.r() || start.s() == end.s());

        // Check Bishop logic (Diagonal)
        int dq = Math.abs(start.q() - end.q());
        int dr = Math.abs(start.r() - end.r());
        int ds = Math.abs(start.s() - end.s());
        boolean isDiagonal = (dq == dr && ds == dq + dr) ||
                (dq == ds && dr == dq + ds) ||
                (dr == ds && dq == dr + ds);

        if (!isStraight && !isDiagonal) return false;

        return board.isPathClear(start, end);
    }
}