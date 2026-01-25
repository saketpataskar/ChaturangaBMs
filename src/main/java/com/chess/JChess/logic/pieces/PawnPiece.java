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

public class PawnPiece extends BasePiece {

    @Getter @Setter
    private boolean hasMoved = false;

    public PawnPiece(PieceColor color) {
        super(color, PieceType.PAWN);
    }

    public boolean isFirstMove() {
        return !hasMoved;
    }

    @Override
    public List<HexPosition> generateMoves(HexBoard board, HexPosition from) {
        List<HexPosition> moves = new ArrayList<>();
        List<HexDirection> moveDirs = getMoveDirections();
        List<HexDirection> capDirs = getCaptureDirections();

        // 1. MOVEMENT (Forking V-Shape)
        for (HexDirection dir : moveDirs) {
            HexPosition oneStep = from.add(dir.getVector());

            // Single Step: Must be valid and empty
            if (board.isValidPosition(oneStep) && !board.isOccupied(oneStep)) {
                moves.add(oneStep);

                // Double Step: Only on first move, extending the SAME direction
                if (isFirstMove()) {
                    HexPosition twoStep = oneStep.add(dir.getVector());
                    if (board.isValidPosition(twoStep) && !board.isOccupied(twoStep)) {
                        moves.add(twoStep);
                    }
                }
            }
        }

        // 2. CAPTURES (Diagonal Forward)
        for (HexDirection dir : capDirs) {
            HexPosition target = from.add(dir.getVector());
            if (board.isValidPosition(target)) {
                // Must be occupied by an enemy
                if (board.isOccupied(target) && board.getPiece(target).getColor() != this.color) {
                    moves.add(target);
                }
            }
        }
        return moves;
    }

    @Override
    public boolean isValidMove(HexBoard board, HexPosition start, HexPosition end) {
        return generateMoves(board, start).contains(end);
    }

    // --- FIXED DIRECTIONS (Creates the V-Shape Fork) ---
    private List<HexDirection> getMoveDirections() {
        return switch (color) {
            // WHITE (Bottom): Moves Up (N) and Up-Right (NE)
            // (Previous NW was blocked by the neighbor pawn)
            case WHITE -> List.of(HexDirection.NORTH,      HexDirection.NORTH_EAST);

            // BLACK (Top-Left): Rotated 120° -> Moves South-East and South
            case BLACK -> List.of(HexDirection.SOUTH_EAST, HexDirection.SOUTH);

            // RED (Top-Right): Rotated 240° -> Moves South-West and North-West
            case RED   -> List.of(HexDirection.SOUTH_WEST, HexDirection.NORTH_WEST);
        };
    }

    private List<HexDirection> getCaptureDirections() {
        // Captures remain on the diagonals
        return switch (color) {
            case WHITE -> List.of(HexDirection.DIAG_NORTH_WEST, HexDirection.DIAG_NORTH_EAST);
            case BLACK -> List.of(HexDirection.DIAG_EAST,       HexDirection.DIAG_SOUTH_EAST);
            case RED   -> List.of(HexDirection.DIAG_SOUTH_WEST, HexDirection.DIAG_WEST);
        };
    }
}