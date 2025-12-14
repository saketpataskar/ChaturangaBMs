package com.chess.JChess.logic.pieces;

import com.chess.JChess.logic.board.*;
import com.chess.JChess.model.*;

import java.util.ArrayList;
import java.util.List;

public class PawnPiece extends BasePiece {

    public PawnPiece(PieceColor color) {
        super(color, PieceType.PAWN);
    }

    private HexDirection forwardForColor() {
        return switch (color) {
            case WHITE -> HexDirection.SE;
            case BLACK -> HexDirection.N;
            case RED   -> HexDirection.SW;
        };
    }

    private HexDirection[] captureDirsForColor() {
        return switch (color) {
            case WHITE -> new HexDirection[]{ HexDirection.E, HexDirection.S };
            case BLACK -> new HexDirection[]{ HexDirection.NW, HexDirection.NE };
            case RED   -> new HexDirection[]{ HexDirection.W, HexDirection.S };
        };
    }

    @Override
    public List<HexPosition> generateMoves(HexBoard board, HexPosition from) {

        List<HexPosition> moves = new ArrayList<>();

        HexDirection forward = forwardForColor();
        HexDirection[] captures = captureDirsForColor();

        // Forward move
        HexPosition oneStep = from.add(forward);

        if (board.isValidPosition(oneStep) &&
                !board.isOccupied(oneStep)) {
            moves.add(oneStep);
        }

        // Captures
        for (HexDirection cd : captures) {
            HexPosition target = from.add(cd);

            if (board.isValidPosition(target) &&
                    board.isOccupied(target) &&
                    board.getPiece(target).getColor() != this.color) {

                moves.add(target);
            }
        }

        return moves;
    }
}
