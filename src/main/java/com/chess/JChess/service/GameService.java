package com.chess.JChess.service;

import com.chess.JChess.logic.game.Game;
import com.chess.JChess.logic.board.HexBoard;
import com.chess.JChess.logic.board.HexCell;
import com.chess.JChess.logic.board.HexPosition;
import com.chess.JChess.logic.pieces.BasePiece;
import com.chess.JChess.logic.pieces.KingPiece;
import com.chess.JChess.model.dto.GameStatus;
import com.chess.JChess.model.PieceColor;
import com.chess.JChess.model.dto.MoveRequest;
import com.chess.JChess.model.dto.MoveResponse;
import com.chess.JChess.movement.MoveGenerator;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import com.chess.JChess.model.dto.HexCellDTO;

@Service
public class GameService {

    // In-memory storage for active games (Concept only. In production, use a database)
    private final Map<String, Game> activeGames = new ConcurrentHashMap<>();
    private final MoveGenerator moveGenerator = new MoveGenerator();

    public Game createGame(String whiteName, String blackName, String redName) {
        Game game = new Game();

        game.setWhitePlayerName(whiteName);
        game.setBlackPlayerName(blackName);
        game.setRedPlayerName(redName);

        activeGames.put(game.getGameId(), game);
        return game;
    }

    public Game getGame(String gameId) {
        return activeGames.get(gameId);
    }

    /**
     * CORE LOGIC: Process a move request from the frontend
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

        // Mark Pawn as Moved
        if (piece instanceof com.chess.JChess.logic.pieces.PawnPiece) {
            ((com.chess.JChess.logic.pieces.PawnPiece) piece).setHasMoved(true);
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

    private PieceColor getNextPlayer(PieceColor current) {
        return switch (current) {
            case WHITE -> PieceColor.BLACK;
            case BLACK -> PieceColor.RED;   // Updated to RED
            case RED   -> PieceColor.WHITE;
        };
    }

    /**
     * Simulation: "Try" the move on a temp board, check for check, then revert?
     * OR simply move, check, and undo. We will use Move-Check-Undo.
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
     * Checks if a specific player's King is under attack
     */
    public boolean isKingInCheck(HexBoard board, PieceColor kingColor) {
        // 1. Find the King
        HexPosition kingPos = findKing(board, kingColor);
        if (kingPos == null) return true; // Should never happen unless King is dead

        // 2. See if ANY enemy piece can attack that position
        // We iterate over all cells, find enemies, and see if they can hit the King.
        // Optimization: In a real engine, we'd cache piece locations.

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

    private HexPosition findKing(HexBoard board, PieceColor color) {
        for (HexCell cell : board.getCells().values()) {
            if (!cell.isEmpty()
                    && cell.getPiece().getType() == com.chess.JChess.model.PieceType.KING
                    && cell.getPiece().getColor() == color) {
                return cell.getPosition();
            }
        }
        return null;
    }

    public List<HexCellDTO> calculateValidMoves(String gameId, int q, int r, int s) {
        Game game = getGame(gameId);
        HexBoard board = game.getBoard();
        HexPosition startPos = new HexPosition(q, r, s);

        // 1. If no piece at start position, return empty
        if (!board.isOccupied(startPos)) {
            return Collections.emptyList();
        }

        // --- FIX: Get the piece object so we can pass it to the validator ---
        BasePiece piece = board.getPiece(startPos);
        List<HexCellDTO> validMoves = new ArrayList<>();

        // 2. Check every cell on the board: "Can I move here?"
        for (HexCell targetCell : board.getCells().values()) {
            HexPosition targetPos = targetCell.getPosition();

            // Skip moving to self
            if (targetPos.equals(startPos)) continue;

            // 3. Check validity using the helper method below
            // Note: We pass 'piece' here now!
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

    // --- ADD THIS HELPER METHOD ---
    private boolean checkMoveValidity(Game game, BasePiece piece, HexPosition start, HexPosition end) {
        // 1. General Rule: Cannot capture your own piece
        BasePiece targetPiece = game.getBoard().getPiece(end);
        if (targetPiece != null && targetPiece.getColor() == piece.getColor()) {
            return false;
        }

        // 2. Specific Rule: Delegate to the piece's own logic
        // This calls the abstract method we added to BasePiece earlier
        return piece.isValidMove(game.getBoard(), start, end);
    }
}