package com.chess.JChess.logic.board;

import com.chess.JChess.logic.pieces.BasePiece;
import java.util.ArrayList;
import java.util.List;

public class HexUtils {

    // Calculate distance between two hex cells (Manhattan distance / 2)
    public static int distance(HexPosition a, HexPosition b) {
        return (Math.abs(a.q() - b.q()) +
                Math.abs(a.r() - b.r()) +
                Math.abs(a.s() - b.s())) / 2;
    }

    // Get all valid neighbor positions
    public static List<HexPosition> neighbors(HexBoard board, HexPosition pos) {
        List<HexPosition> list = new ArrayList<>();

        for (HexDirection dir : HexDirection.values()) {
            HexPosition next = pos.add(dir.getVector());

            if (board.isValidPosition(next)) {
                list.add(next);
            }
        }
        return list;
    }

    // Sliding logic (for Rooks, Bishops, Queens)
    // Now aware of Friend vs Enemy pieces
    public static List<HexPosition> slide(HexBoard board, HexPosition start, HexDirection direction) {
        List<HexPosition> moves = new ArrayList<>();
        HexPosition current = start;

        // Get the color of the piece attempting to move
        BasePiece movingPiece = board.getPiece(start);
        if (movingPiece == null) return moves;

        while (true) {
            current = current.add(direction.getVector());

            // 1. Check if off board
            if (!board.isValidPosition(current)) break;

            // 2. Check occupancy
            BasePiece target = board.getPiece(current);

            if (target == null) {
                // Empty cell: Add and continue sliding
                moves.add(current);
            } else {
                // Occupied cell:
                // If enemy, we can capture (add move), but cannot go further (break)
                if (target.getColor() != movingPiece.getColor()) {
                    moves.add(current);
                }
                // If friend, we are blocked (don't add, just break)
                break;
            }
        }
        return moves;
    }
}