package com.chess.JChess.logic.pieces;

import com.chess.JChess.logic.board.*;
import com.chess.JChess.model.*;

import java.util.ArrayList;
import java.util.List;

public class KingPiece extends BasePiece {

    public KingPiece(PieceColor color) {
        super(color, PieceType.KING);
    }

    @Override
    public List<HexPosition> generateMoves(HexBoard board, HexPosition from) {

        List<HexPosition> moves = new ArrayList<>();

        for (HexDirection dir : HexDirection.values()) {
            HexPosition next = from.add(dir);

            if (!board.isValidPosition(next)) continue;

            if (!board.isOccupied(next) ||
                    board.getPiece(next).getColor() != this.color) {
                moves.add(next);
            }
        }

        return moves;
    }
}
