package com.chess.JChess.logic.pieces;

import com.chess.JChess.logic.board.*;
import com.chess.JChess.model.*;

import java.util.ArrayList;
import java.util.List;

public class KnightPiece extends BasePiece {

    private static final int[][] OFFSETS = {
            {+2, -1}, {+2, -2}, {+1, -2},
            {-1, -1}, {-2, +1}, {-2, +2},
            {-1, +2}, {+1, +1}, {+2, +1},
            {+1, -1}, {-1, +1}, {-2, -1}
    };

    public KnightPiece(PieceColor color) {
        super(color, PieceType.KNIGHT);
    }

    @Override
    public List<HexPosition> generateMoves(HexBoard board, HexPosition from) {

        List<HexPosition> moves = new ArrayList<>();

        for (int[] off : OFFSETS) {
            int q = from.getQ() + off[0];
            int r = from.getR() + off[1];
            int s = -q - r;

            HexPosition pos = new HexPosition(q, r, s);

            if (!board.isValidPosition(pos)) continue;

            if (!board.isOccupied(pos) ||
                    board.getPiece(pos).getColor() != this.color)
                moves.add(pos);
        }

        return moves;
    }
}
