package com.chess.JChess.service;

import com.chess.JChess.logic.game.Game;
import com.chess.JChess.logic.board.HexBoard;
import com.chess.JChess.logic.board.HexCell;
import com.chess.JChess.logic.board.HexPosition;
import com.chess.JChess.logic.pieces.BasePiece;
import com.chess.JChess.model.dto.*;
import com.chess.JChess.movement.MoveGenerator;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service class responsible for managing game state, processing moves,
 * and enforcing the core rules of 3-Player Hexagonal Chess.
 * <p>
 * This service acts as the central logic engine, handling:
 * <ul>
 * <li>Game creation and retrieval.</li>
 * <li>Move validation (turn order, physics, king safety).</li>
 * <li>Turn rotation and game status updates (Check/Checkmate detection).</li>
 * </ul>
 * </p>
 */
@Service
public class GameService {

    /**
     * In-memory storage for active games, keyed by their unique Game ID.
     * Note: In a production environment, this should be replaced by a database.
     */
    private final Map<String, Game> activeGames = new ConcurrentHashMap<>();

    /**
     * Helper for generating raw physical moves for pieces.
     */
    private final MoveGenerator moveGenerator = new MoveGenerator();

    /**
     * Creates a new game instance with the specified player names.
     *
     * @param whiteName Name of the White player.
     * @param blackName Name of the Black player.
     * @param redName   Name of the Red player.
     * @return The newly created {@link Game} instance.
     */
    public Game createGame(String whiteName, String blackName, String redName) {
        Game game = new Game();

        game.setWhitePlayerName(whiteName);
        game.setBlackPlayerName(blackName);
        game.setRedPlayerName(redName);

        activeGames.put(game.getGameId(), game);
        return game;
    }

    /**
     * Retrieves an active game by its ID.
     *
     * @param gameId The unique identifier of the game.
     * @return The {@link Game} object, or {@code null} if not found.
     */
    public Game getGame(String gameId) {
        return activeGames.get(gameId);
    }

    /**
     * Processes a move request from the frontend.
     * <p>
     * This method executes the full move validation pipeline:
     * <ol>
     * <li><b>Turn Validation:</b> Ensures it is the correct player's turn.</li>
     * <li><b>Physics Validation:</b> Checks if the piece can physically move to the target.</li>
     * <li><b>Safety Validation:</b> Ensures the move does not leave the player's own King in check.</li>
     * </ol>
     * If valid, the move is executed, the board is updated, and the turn is rotated.
     * </p>
     *
     * @param request The {@link MoveRequest} containing move coordinates and game ID.
     * @return A {@link MoveResponse} indicating success or failure with a descriptive message.
     */
    public MoveResponse processMove(MoveRequest request) {
        Game game = activeGames.get(request.gameId());
        if (game == null) {
            return new MoveResponse(false, "Game not found", null, null);
        }

        // 1. Decode Coordinates
        HexPosition from = new HexPosition(request.fromQ(), request.fromR(), request.fromS());
        HexPosition to = new HexPosition(request.toQ(), request.toR(), request.toS());

        // 2. Validate Turn Order
        BasePiece piece = game.getBoard().getPiece(from);
        if (piece == null) {
            return new MoveResponse(false, "No piece at starting position", null, null);
        }
        if (piece.getColor() != game.getCurrentTurn()) {
            return new MoveResponse(false, "It is not " + piece.getColor() + "'s turn!", null, null);
        }

        // 3. Validate Physics (Can the piece physically move there?)
        List<HexPosition> possibleMoves = moveGenerator.generateMoves(game.getBoard(), from);
        if (!possibleMoves.contains(to)) {
            return new MoveResponse(false, "Illegal move for this piece", null, null);
        }

        // 4. Validate Safety (Does this move leave MY King in check?)
        if (wouldLeaveKingInCheck(game.getBoard(), from, to, piece.getColor())) {
            return new MoveResponse(false, "Move leaves King in check!", null, null);
        }

        // --- EXECUTE MOVE ---
        BasePiece captured = game.getBoard().getPiece(to); // Check if we ate something

        // Update Board (Move piece, clear old spot)
        game.getBoard().placePiece(to, piece);
        game.getBoard().removePiece(from);

        // Mark Pawns as moved (disabling their double-step option)
        if (piece instanceof com.chess.JChess.logic.pieces.PawnPiece) {
            ((com.chess.JChess.logic.pieces.PawnPiece) piece).setHasMoved(true);
        }
        else if (piece instanceof com.chess.JChess.logic.pieces.SuperPawnPiece) {
            ((com.chess.JChess.logic.pieces.SuperPawnPiece) piece).setHasMoved(true);
        }

        // --- POST MOVE LOGIC ---

        // 5. Rotate Turn (White -> Black -> Red)
        PieceColor nextPlayer = getNextPlayer(game.getCurrentTurn());
        game.setCurrentTurn(nextPlayer);

        // 6. Check Game Status (Is the NEXT player now in Check or Checkmate?)
        if (isKingInCheck(game.getBoard(), nextPlayer)) {
            // TODO: Add Checkmate detection here (Check if next player has 0 valid moves)
            game.setStatus(GameStatus.CHECK);
        } else {
            game.setStatus(GameStatus.IN_PROGRESS);
        }

        return new MoveResponse(
                true,
                "Move successful",
                game.getBoard().toDTO(),
                captured != null ? captured.getType() : null
        );
    }

    // --- Helper Logic ---

    /**
     * Determines the next player in the rotation sequence.
     * Order: WHITE -> BLACK -> RED -> WHITE.
     *
     * @param current The color of the player whose turn just ended.
     * @return The color of the next player.
     */
    private PieceColor getNextPlayer(PieceColor current) {
        return switch (current) {
            case WHITE -> PieceColor.BLACK;
            case BLACK -> PieceColor.RED;
            case RED   -> PieceColor.WHITE;
        };
    }

    /**
     * Simulates a move on the board to check if it results in self-check.
     * <p>
     * This method:
     * 1. Applies the move temporarily.
     * 2. Checks if the player's King is under attack.
     * 3. Reverts the move to restore the original board state.
     * </p>
     *
     * @param board The game board.
     * @param from  The starting position.
     * @param to    The destination position.
     * @param color The color of the player making the move.
     * @return {@code true} if the move puts the player's own King in danger.
     */
    private boolean wouldLeaveKingInCheck(HexBoard board, HexPosition from, HexPosition to, PieceColor color) {
        BasePiece movingPiece = board.getPiece(from);
        BasePiece targetPiece = board.getPiece(to); // Could be null or enemy

        // 1. Apply Temporary Move
        board.placePiece(to, movingPiece);
        board.removePiece(from);

        // 2. Check Safety
        boolean inCheck = isKingInCheck(board, color);

        // 3. Revert Move (Undo)
        board.placePiece(from, movingPiece);
        if (targetPiece != null) {
            board.placePiece(to, targetPiece);
        } else {
            board.removePiece(to);
        }

        return inCheck;
    }

    /**
     * Checks if a specific player's King is currently under attack (in Check).
     * <p>
     * Iterates through all enemy pieces on the board to see if any of them
     * can legally attack the King's current position.
     * </p>
     *
     * @param board     The current game board.
     * @param kingColor The color of the King to check.
     * @return {@code true} if the King is threatened by at least one enemy piece.
     */
    public boolean isKingInCheck(HexBoard board, PieceColor kingColor) {
        // 1. Find the King
        HexPosition kingPos = findKing(board, kingColor);
        if (kingPos == null) return true; // Should never happen unless King is dead

        // 2. See if ANY enemy piece can attack that position
        for (HexCell cell : board.getCells().values()) { // Access map values directly
            if (!cell.isEmpty() && cell.getPiece().getColor() != kingColor) {
                // It's an enemy. Can they hit the king?
                List<HexPosition> attacks = moveGenerator.generateMoves(board, cell.getPosition());
                if (attacks.contains(kingPos)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Locates the position of the King for a specific player.
     *
     * @param board The game board.
     * @param color The color of the King to find.
     * @return The {@link HexPosition} of the King, or {@code null} if not found.
     */
    private HexPosition findKing(HexBoard board, PieceColor color) {
        for (HexCell cell : board.getCells().values()) {
            if (!cell.isEmpty()
                    && cell.getPiece().getType() == PieceType.KING
                    && cell.getPiece().getColor() == color) {
                return cell.getPosition();
            }
        }
        return null;
    }

    /**
     * Calculates all valid destination cells for a piece at a specific location.
     * Used by the UI to highlight possible moves for the user.
     *
     * @param gameId The ID of the current game.
     * @param q      The q-coordinate of the piece.
     * @param r      The r-coordinate of the piece.
     * @param s      The s-coordinate of the piece.
     * @return A list of {@link HexCellDTO} representing valid move targets.
     */
    public List<HexCellDTO> calculateValidMoves(String gameId, int q, int r, int s) {
        Game game = getGame(gameId);
        HexBoard board = game.getBoard();
        HexPosition startPos = new HexPosition(q, r, s);

        // 1. If no piece at start position, return empty
        if (!board.isOccupied(startPos)) {
            return Collections.emptyList();
        }

        BasePiece piece = board.getPiece(startPos);
        List<HexCellDTO> validMoves = new ArrayList<>();

        // 2. Check every cell on the board: "Can I move here?"
        for (HexCell targetCell : board.getCells().values()) {
            HexPosition targetPos = targetCell.getPosition();

            // Skip moving to self
            if (targetPos.equals(startPos)) continue;

            // 3. Check validity
            boolean isPossible = checkMoveValidity(game, piece, startPos, targetPos);

            if (isPossible) {
                validMoves.add(new HexCellDTO(
                        targetPos.q(),
                        targetPos.r(),
                        targetPos.s(),
                        null,
                        null
                ));
            }
        }

        return validMoves;
    }

    /**
     * Validates if a piece can move from start to end based on general game rules.
     *
     * @param game  The game context.
     * @param piece The piece attempting to move.
     * @param start The starting position.
     * @param end   The target position.
     * @return {@code true} if the move is legal.
     */
    private boolean checkMoveValidity(Game game, BasePiece piece, HexPosition start, HexPosition end) {
        // 1. General Rule: Cannot capture your own piece
        BasePiece targetPiece = game.getBoard().getPiece(end);
        if (targetPiece != null && targetPiece.getColor() == piece.getColor()) {
            return false;
        }

        // 2. Specific Rule: Delegate to the piece's own logic
        return piece.isValidMove(game.getBoard(), start, end);
    }
}