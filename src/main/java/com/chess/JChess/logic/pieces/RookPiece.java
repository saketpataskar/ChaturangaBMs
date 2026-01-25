package com.chess.JChess.logic.pieces;

import com.chess.JChess.logic.board.HexBoard;
import com.chess.JChess.logic.board.HexDirection;
import com.chess.JChess.logic.board.HexPosition;
import com.chess.JChess.logic.board.HexUtils;
import com.chess.JChess.model.dto.PieceColor;
import com.chess.JChess.model.dto.PieceType;

import java.util.ArrayList;
import java.util.List;

public class RookPiece extends BasePiece {

    public RookPiece(PieceColor color) {
        super(color, PieceType.ROOK);
    }

    @Override
    public List<HexPosition> generateMoves(HexBoard board, HexPosition from) {
        List<HexPosition> moves = new ArrayList<>();

        // Rooks slide in all 6 ORTHOGONAL directions
        for (HexDirection dir : HexDirection.ORTHOGONAL) {
            // HexUtils.slide handles the loop, board boundaries, and capture logic
            moves.addAll(HexUtils.slide(board, from, dir));
        }

        return moves;
    }

    @Override
    public boolean isValidMove(HexBoard board, HexPosition start, HexPosition end) {
        // 1. Must be a straight line (one coordinate hasn't changed)
        if (start.q() != end.q() && start.r() != end.r() && start.s() != end.s()) {
            return false;
        }

        // 2. Path must be clear
        return board.isPathClear(start, end);
    }
}