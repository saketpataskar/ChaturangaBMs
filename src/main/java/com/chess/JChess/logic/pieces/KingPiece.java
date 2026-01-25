package com.chess.JChess.logic.pieces;

import com.chess.JChess.logic.board.HexBoard;
import com.chess.JChess.logic.board.HexDirection;
import com.chess.JChess.logic.board.HexPosition;
import com.chess.JChess.model.dto.PieceColor;
import com.chess.JChess.model.dto.PieceType;

import java.util.ArrayList;
import java.util.List;

public class KingPiece extends BasePiece {

    public KingPiece(PieceColor color) {
        super(color, PieceType.KING);
    }

    @Override
    public List<HexPosition> generateMoves(HexBoard board, HexPosition from) {
        List<HexPosition> moves = new ArrayList<>();

        // GLINSKI RULE: King moves 1 step ORTHOGONALLY only (6 directions).
        // Do not use HexDirection.ALL or HexUtils.neighbors here.
        for (HexDirection dir : HexDirection.ORTHOGONAL) {

            HexPosition target = from.add(dir.getVector());

            if (board.isValidPosition(target)) {
                // Occupied by enemy? Capture.
                if (board.isOccupied(target)) {
                    if (board.getPiece(target).getColor() != this.color) {
                        moves.add(target);
                    }
                }
                // Empty? Move.
                else {
                    moves.add(target);
                }
            }
        }
        return moves;
    }

    @Override
    public boolean isValidMove(HexBoard board, HexPosition start, HexPosition end) {
        int distance = (Math.abs(start.q() - end.q())
                + Math.abs(start.r() - end.r())
                + Math.abs(start.s() - end.s())) / 2;
        return distance == 1;
    }
}