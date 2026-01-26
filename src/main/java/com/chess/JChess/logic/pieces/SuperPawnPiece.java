package com.chess.JChess.logic.pieces;

import com.chess.JChess.logic.board.HexBoard;
import com.chess.JChess.logic.board.HexDirection;
import com.chess.JChess.logic.board.HexPosition;
import com.chess.JChess.model.dto.PieceColor;
import com.chess.JChess.model.dto.PieceType;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

public class SuperPawnPiece extends BasePiece {

    @Getter @Setter
    private boolean hasMoved = false;

    public SuperPawnPiece(PieceColor color) {
        super(color, PieceType.SUPER_PAWN);
    }

    @Override
    public List<HexPosition> generateMoves(HexBoard board, HexPosition from) {
        List<HexPosition> moves = new ArrayList<>();

        // --- 1. SLIDING LOGIC (3 Forward Diagonals - Capturing Allowed) ---
        List<HexDirection> slideDirs = getForwardBishopCone();
        for (HexDirection dir : slideDirs) {
            HexPosition current = from;
            while (true) {
                current = current.add(dir.getVector());
                if (!board.isValidPosition(current)) break;

                if (board.isOccupied(current)) {
                    // Capture allowed if enemy
                    if (board.getPiece(current).getColor() != this.color) {
                        moves.add(current);
                    }
                    break; // Blocked
                }
                moves.add(current); // Empty cell
            }
        }

        // --- 2. PAWN STEPPING LOGIC (2 Orthogonals - No Capturing) ---
        List<HexDirection> stepDirs = getPawnStepDirections();
        for (HexDirection dir : stepDirs) {
            HexPosition oneStep = from.add(dir.getVector());

            // 1. Single Step: Must be empty
            if (board.isValidPosition(oneStep) && !board.isOccupied(oneStep)) {
                moves.add(oneStep);


                if (!hasMoved) {
                    HexPosition twoStep = oneStep.add(dir.getVector());
                    if (board.isValidPosition(twoStep) && !board.isOccupied(twoStep)) {
                        moves.add(twoStep);
                    }
                }
            }
        }

        return moves;
    }

    @Override
    public boolean isValidMove(HexBoard board, HexPosition start, HexPosition end) {
        return generateMoves(board, start).contains(end);
    }


    // 1. The 3 Sliding Diagonals
    private List<HexDirection> getForwardBishopCone() {
        return switch (color) {
            case WHITE -> List.of(HexDirection.DIAG_NORTH_WEST, HexDirection.DIAG_NORTH_EAST, HexDirection.DIAG_EAST);
            case BLACK -> List.of(HexDirection.DIAG_EAST, HexDirection.DIAG_SOUTH_EAST, HexDirection.DIAG_SOUTH_WEST);
            case RED   -> List.of(HexDirection.DIAG_SOUTH_WEST, HexDirection.DIAG_WEST, HexDirection.DIAG_NORTH_WEST);
        };
    }

    // 2. The 2 Stepping Orthogonals
    private List<HexDirection> getPawnStepDirections() {
        return switch (color) {
            case WHITE -> List.of(HexDirection.NORTH, HexDirection.NORTH_EAST);
            case BLACK -> List.of(HexDirection.SOUTH_EAST, HexDirection.SOUTH);
            case RED   -> List.of(HexDirection.SOUTH_WEST, HexDirection.NORTH_WEST);
        };
    }
}