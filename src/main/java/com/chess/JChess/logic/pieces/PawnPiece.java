package com.chess.JChess.logic.pieces;

import com.chess.JChess.logic.board.HexBoard;
import com.chess.JChess.logic.board.HexDirection;
import com.chess.JChess.logic.board.HexPosition;
import com.chess.JChess.model.PieceColor;
import com.chess.JChess.model.PieceType;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

public class PawnPiece extends BasePiece {

    // 1. ADD THIS FIELD to track if the pawn has moved (for the double-step)
    @Getter @Setter
    private boolean hasMoved = false;

    public PawnPiece(PieceColor color) {
        super(color, PieceType.PAWN);
    }

    // This helper checks the field we just added
    public boolean isFirstMove() {
        return !hasMoved;
    }

    @Override
    public List<HexPosition> generateMoves(HexBoard board, HexPosition from) {
        // (Your existing generateMoves code is fine, keeping it here)
        List<HexPosition> moves = new ArrayList<>();
        HexDirection forward = getForwardDirection();
        List<HexDirection> captures = getCaptureDirections();

        HexPosition oneStep = from.add(forward.getVector());
        if (board.isValidPosition(oneStep) && !board.isOccupied(oneStep)) {
            moves.add(oneStep);
        }

        for (HexDirection capDir : captures) {
            HexPosition target = from.add(capDir.getVector());
            if (board.isValidPosition(target)) {
                if (board.isOccupied(target) &&
                        board.getPiece(target).getColor() != this.color) {
                    moves.add(target);
                }
            }
        }
        return moves;
    }

    // --- REWRITTEN TO FIX ERRORS ---
    @Override
    public boolean isValidMove(HexBoard board, HexPosition start, HexPosition end) {
        int distance = (Math.abs(start.q() - end.q()) + Math.abs(start.r() - end.r()) + Math.abs(start.s() - end.s())) / 2;
        boolean isCapture = board.isOccupied(end);

        // Use your EXISTING helper to get the vector
        HexPosition forwardVector = getForwardDirection().getVector();

        // 1. Simple Move (1 step forward, empty target)
        if (distance == 1 && !isCapture) {
            if (end.equals(start.add(forwardVector))) return true;
        }

        // 2. Double Move (2 steps forward, empty path, empty target, first move only)
        if (distance == 2 && !isCapture && isFirstMove()) {
            HexPosition step1 = start.add(forwardVector);
            HexPosition step2 = step1.add(forwardVector);

            // Must end at step2, and step1 must be empty
            if (end.equals(step2) && !board.isOccupied(step1)) {
                return true;
            }
        }

        // 3. Capture (Diagonal Forward)
        if (distance == 1 && isCapture) {
            // Use your EXISTING capture directions helper
            List<HexDirection> captureDirs = getCaptureDirections();

            for (HexDirection dir : captureDirs) {
                // Check if the 'end' position matches 'start + captureVector'
                if (end.equals(start.add(dir.getVector()))) {
                    return true;
                }
            }
        }

        return false;
    }

    // --- Directions (Your existing code) ---

// ... inside PawnPiece.java ...

    // 1. Adjusted Forward Directions (Visual "Down/In" Logic)
    private HexDirection getForwardDirection() {
        return switch (color) {
            case WHITE -> HexDirection.NORTH;      // Moves Up
            case BLACK -> HexDirection.SOUTH;      // Moves Down (Fixes the "Sideways" issue)
            case RED   -> HexDirection.SOUTH_WEST; // Moves Down-Left
        };
    }

    // 2. Adjusted Capture Directions (The two front corners)
    private List<HexDirection> getCaptureDirections() {
        return switch (color) {
            case WHITE -> List.of(
                    HexDirection.NORTH_WEST,
                    HexDirection.NORTH_EAST
            );
            case BLACK -> List.of(
                    // Captures for "South" movement:
                    HexDirection.SOUTH_WEST,
                    HexDirection.SOUTH_EAST
            );
            case RED -> List.of(
                    // Captures for "South-West" movement:
                    HexDirection.NORTH_WEST, // Side
                    HexDirection.SOUTH       // Down
            );
        };
    }
}