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
 * Represents the standard Pawn piece in 3-Player Hexagonal Chess.
 * <p>
 * Hexagonal Pawns have unique movement rules distinct from square chess:
 * <ul>
 * <li><b>Move:</b> Steps <i>orthogonally</i> (through edges) forward.</li>
 * <li><b>Capture:</b> Captures <i>diagonally</i> (through corners) forward.</li>
 * <li><b>First Move:</b> Can advance 2 orthogonal steps if it has not moved yet.</li>
 * </ul>
 * The direction of "forward" depends on the player's color and orientation.
 * </p>
 */
public class PawnPiece extends BasePiece {

    /**
     * Tracks whether this pawn has made its first move.
     * <p>
     * {@code false} initially. Set to {@code true} after the piece completes any move.
     * Used to determine if the double-step option is available.
     * </p>
     */
    @Getter @Setter
    private boolean hasMoved = false;

    /**
     * Constructs a new Pawn piece with the specified owner color.
     *
     * @param color The color of the player who owns this pawn.
     */
    public PawnPiece(PieceColor color) {
        super(color, PieceType.PAWN);
    }

    /**
     * Checks if the pawn is eligible for its special first-move double step.
     *
     * @return {@code true} if the pawn has not moved yet.
     */
    public boolean isFirstMove() {
        return !hasMoved;
    }

    /**
     * Generates all valid moves for the Pawn from a given position.
     * <p>
     * This method combines two distinct sets of logic:
     * <ol>
     * <li><b>Movement (Orthogonal):</b> Checks the "V-Shape" forward directions.
     * Adds a single step if empty, and a double step if it's the first move and the path is clear.</li>
     * <li><b>Captures (Diagonal):</b> Checks the diagonal forward directions.
     * Only adds these tiles if they contain an enemy piece.</li>
     * </ol>
     * </p>
     *
     * @param board The current game board state.
     * @param from  The starting position of the Pawn.
     * @return A list of valid {@link HexPosition}s (moves and captures).
     */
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

    /**
     * Validates if a specific move is legal for the Pawn.
     * Delegates to {@link #generateMoves(HexBoard, HexPosition)} to handle the complex
     * distinction between moving and capturing.
     *
     * @param board The game board.
     * @param start The starting position.
     * @param end   The target position.
     * @return {@code true} if the move is in the generated valid list.
     */
    @Override
    public boolean isValidMove(HexBoard board, HexPosition start, HexPosition end) {
        return generateMoves(board, start).contains(end);
    }

    /**
     * Retrieves the valid <b>Orthogonal</b> movement directions based on the player's color.
     * <p>
     * These define the "V-Shape" fork that pawns move along.
     * <ul>
     * <li><b>White:</b> North, North-East</li>
     * <li><b>Black:</b> South-East, South</li>
     * <li><b>Red:</b> South-West, North-West</li>
     * </ul>
     * </p>
     *
     * @return A list of orthogonal {@link HexDirection}s.
     */
    private List<HexDirection> getMoveDirections() {
        return switch (color) {
            // WHITE (Bottom): Moves Up (N) and Up-Right (NE)
            case WHITE -> List.of(HexDirection.NORTH,      HexDirection.NORTH_EAST);

            // BLACK (Top-Left): Rotated 120° -> Moves South-East and South
            case BLACK -> List.of(HexDirection.SOUTH_EAST, HexDirection.SOUTH);

            // RED (Top-Right): Rotated 240° -> Moves South-West and North-West
            case RED   -> List.of(HexDirection.SOUTH_WEST, HexDirection.NORTH_WEST);
        };
    }

    /**
     * Retrieves the valid <b>Diagonal</b> capture directions based on the player's color.
     * <p>
     * Pawns only use these directions when an enemy is present.
     * </p>
     *
     * @return A list of diagonal {@link HexDirection}s.
     */
    private List<HexDirection> getCaptureDirections() {
        return switch (color) {
            case WHITE -> List.of(HexDirection.DIAG_NORTH_WEST, HexDirection.DIAG_NORTH_EAST);
            case BLACK -> List.of(HexDirection.DIAG_EAST,       HexDirection.DIAG_SOUTH_EAST);
            case RED   -> List.of(HexDirection.DIAG_SOUTH_WEST, HexDirection.DIAG_WEST);
        };
    }
}