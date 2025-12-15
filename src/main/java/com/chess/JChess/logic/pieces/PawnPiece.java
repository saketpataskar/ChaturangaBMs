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

    // Tracks if this specific pawn has ever moved
    @Getter @Setter
    private boolean hasMoved = false;

    public PawnPiece(PieceColor color) {
        super(color, PieceType.PAWN);
    }

    // Helper to check if it's the very first move
    public boolean isFirstMove() {
        return !hasMoved;
    }

    @Override
    public List<HexPosition> generateMoves(HexBoard board, HexPosition from) {
        List<HexPosition> moves = new ArrayList<>();

        // 1. Get Directions
        HexDirection forward = getForwardDirection();
        List<HexDirection> captures = getCaptureDirections();

        // 2. CHECK SINGLE STEP
        HexPosition oneStep = from.add(forward.getVector());
        boolean canMoveOneStep = false;

        // Is the single step inside the board AND empty?
        if (board.isValidPosition(oneStep) && !board.isOccupied(oneStep)) {
            moves.add(oneStep);
            canMoveOneStep = true;
        }

        // 3. CHECK DOUBLE STEP (Crucial Logic)
        // Must be: First Move + Single Step was clear + Double Step is empty
        if (isFirstMove() && canMoveOneStep) {
            HexPosition twoStep = oneStep.add(forward.getVector());

            if (board.isValidPosition(twoStep) && !board.isOccupied(twoStep)) {
                moves.add(twoStep); // <--- This adds the move to the "Allowed" list
            }
        }

        // 4. CHECK CAPTURES
        for (HexDirection capDir : captures) {
            HexPosition target = from.add(capDir.getVector());
            // Must be inside board + occupied by enemy
            if (board.isValidPosition(target)) {
                if (board.isOccupied(target) &&
                        board.getPiece(target).getColor() != this.color) {
                    moves.add(target);
                }
            }
        }

        return moves;
    }

    // Keep your isValidMove for the frontend highlighting
    @Override
    public boolean isValidMove(HexBoard board, HexPosition start, HexPosition end) {
        // Simple delegating to generateMoves ensures they NEVER disagree
        List<HexPosition> allowed = generateMoves(board, start);
        return allowed.contains(end);
    }

    private HexDirection getForwardDirection() {
        return switch (color) {
            case WHITE -> HexDirection.NORTH;
            case BLACK -> HexDirection.SOUTH;
            case RED   -> HexDirection.SOUTH_WEST;
        };
    }

    private List<HexDirection> getCaptureDirections() {
        return switch (color) {
            case WHITE -> List.of(HexDirection.NORTH_WEST, HexDirection.NORTH_EAST);
            case BLACK -> List.of(HexDirection.SOUTH_WEST, HexDirection.SOUTH_EAST);
            case RED   -> List.of(HexDirection.NORTH_WEST, HexDirection.SOUTH);
        };
    }
}