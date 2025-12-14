package com.chess.JChess.logic.pieces;

import com.chess.JChess.logic.board.*;
import com.chess.JChess.model.*;

import java.util.ArrayList;
import java.util.List;

public class QueenPiece extends BasePiece {

    public QueenPiece(PieceColor color) {
        super(color, PieceType.QUEEN);
    }

    @Override
    public List<HexPosition> generateMoves(HexBoard board, HexPosition from) {

        List<HexPosition> moves = new ArrayList<>();

        for (HexDirection dir : HexDirection.values()) {

            HexPosition cursor = from.add(dir);

            while (board.isValidPosition(cursor)) {

                if (!board.isOccupied(cursor)) {
                    moves.add(cursor);
                } else {
                    if (board.getPiece(cursor).getColor() != this.color)
                        moves.add(cursor);
                    break;
                }

                cursor = cursor.add(dir);
            }
        }
        return moves;
    }
}
