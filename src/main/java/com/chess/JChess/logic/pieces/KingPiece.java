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

        for (HexDirection dir : HexDirection.values()) {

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
        // FIX: Don't check distance == 1.
        // Diagonals are distance 2 in Hex grids, but linear moves of 2 are invalid.
        // The safest check is to simply ask: "Is this move in my list of generated moves?"
        return generateMoves(board, start).contains(end);
    }
}