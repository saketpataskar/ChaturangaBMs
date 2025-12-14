package com.chess.JChess.logic.pieces;

import com.chess.JChess.logic.board.*;
import com.chess.JChess.model.*;

import java.util.ArrayList;
import java.util.List;

public class BishopPiece extends BasePiece {

    private static final HexDirection[][] DIAGONALS = {
            {HexDirection.N,  HexDirection.NE},
            {HexDirection.NE, HexDirection.SE},
            {HexDirection.SE, HexDirection.S},
            {HexDirection.S,  HexDirection.SW},
            {HexDirection.SW, HexDirection.NW},
            {HexDirection.NW, HexDirection.N}
    };

    public BishopPiece(PieceColor color) {
        super(color, PieceType.BISHOP);
    }

    @Override
    public List<HexPosition> generateMoves(HexBoard board, HexPosition from) {

        List<HexPosition> moves = new ArrayList<>();

        for (HexDirection[] pair : DIAGONALS) {

            HexPosition cursor = from.add(pair[0]).add(pair[1]);

            while (board.isValidPosition(cursor)) {

                if (!board.isOccupied(cursor)) {
                    moves.add(cursor);
                } else {
                    if (board.getPiece(cursor).getColor() != this.color)
                        moves.add(cursor);
                    break;
                }

                cursor = cursor.add(pair[0]).add(pair[1]);
            }
        }

        return moves;
    }
}
