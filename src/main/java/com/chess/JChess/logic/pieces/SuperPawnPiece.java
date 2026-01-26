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

/**
 * Represents the unique "Super Pawn" variant piece.
 * <p>
 * This is a hybrid piece that combines the movement capabilities of a Bishop (limited) and a Pawn.
 * It is positioned in the middle layer of the army formation (Layer 2) and acts as a powerful
 * spearhead for the player's forces.
 * </p>
 */
public class SuperPawnPiece extends BasePiece {

    /**
     * Tracks whether this piece has moved from its starting position.
     * <p>
     * Used to determine if the special "Double Step" move is allowed.
     * Initially {@code false}; becomes {@code true} after the first valid move.
     * </p>
     */
    @Getter @Setter
    private boolean hasMoved = false;

    /**
     * Constructs a new Super Pawn piece with the specified owner color.
     *
     * @param color The color of the player who owns this piece.
     */
    public SuperPawnPiece(PieceColor color) {
        super(color, PieceType.SUPER_PAWN);
    }

    /**
     * Generates all valid moves for the Super Pawn from a given position.
     * <p>
     * The movement logic is split into two distinct behaviors:
     * <ol>
     * <li><b>Sliding (Bishop Mode):</b>
     * <ul>
     * <li>Slides diagonally in a 3-direction forward "cone" (Trident shape).</li>
     * <li>Can capture enemies along these paths.</li>
     * <li>Blocked by friendly pieces.</li>
     * </ul>
     * </li>
     * <li><b>Stepping (Pawn Mode):</b>
     * <ul>
     * <li>Moves orthogonally forward (V-shape).</li>
     * <li>Cannot capture; must step into an empty cell.</li>
     * <li><b>Double Step:</b> Can jump 2 orthogonal spaces if it is the first move.</li>
     * </ul>
     * </li>
     * </ol>
     * </p>
     *
     * @param board The current game board state.
     * @param from  The starting position of the piece.
     * @return A list of all valid {@link HexPosition}s (moves and captures).
     */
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

                // 2. Double Step: Only if NOT moved yet and path is clear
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

    /**
     * Validates if a specific move is legal for the Super Pawn.
     * <p>
     * Simply delegates to {@link #generateMoves(HexBoard, HexPosition)} to ensure
     * complex hybrid rules (slide vs step, capture vs blocked) are respected.
     * </p>
     *
     * @param board The game board.
     * @param start The starting position.
     * @param end   The target position.
     * @return {@code true} if the destination is a valid move.
     */
    @Override
    public boolean isValidMove(HexBoard board, HexPosition start, HexPosition end) {
        return generateMoves(board, start).contains(end);
    }


    /**
     * Retrieves the 3 sliding diagonal directions (The "Trident").
     * <p>
     * Unlike a regular Bishop which slides in 6 directions, the Super Pawn
     * only slides "forward" relative to the player's side.
     * </p>
     *
     * @return A list of 3 {@link HexDirection}s.
     */
    private List<HexDirection> getForwardBishopCone() {
        return switch (color) {
            case WHITE -> List.of(HexDirection.DIAG_NORTH_WEST, HexDirection.DIAG_NORTH_EAST, HexDirection.DIAG_EAST);
            case BLACK -> List.of(HexDirection.DIAG_EAST, HexDirection.DIAG_SOUTH_EAST, HexDirection.DIAG_SOUTH_WEST);
            case RED   -> List.of(HexDirection.DIAG_SOUTH_WEST, HexDirection.DIAG_WEST, HexDirection.DIAG_NORTH_WEST);
        };
    }

    /**
     * Retrieves the 2 orthogonal stepping directions (The "V-Shape").
     * <p>
     * These match the standard Pawn's forward movement.
     * </p>
     *
     * @return A list of 2 {@link HexDirection}s.
     */
    private List<HexDirection> getPawnStepDirections() {
        return switch (color) {
            case WHITE -> List.of(HexDirection.NORTH, HexDirection.NORTH_EAST);
            case BLACK -> List.of(HexDirection.SOUTH_EAST, HexDirection.SOUTH);
            case RED   -> List.of(HexDirection.SOUTH_WEST, HexDirection.NORTH_WEST);
        };
    }
}