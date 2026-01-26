package com.chess.JChess.controller;

import com.chess.JChess.logic.game.Game;
import com.chess.JChess.model.dto.GameStateDTO;
import com.chess.JChess.model.dto.MoveRequest;
import com.chess.JChess.model.dto.MoveResponse;
import com.chess.JChess.service.GameService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.chess.JChess.model.dto.HexCellDTO;
import com.chess.JChess.model.dto.ValidMovesRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/game")
@CrossOrigin(origins = "http://localhost:3000")
@Tag(name = "Game Controller", description = "Manages the lifecycle of the 3-player chess game, including creating games, retrieving state, and processing moves.")
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    /**
     * Start a new game.
     * Endpoint: POST /api/game/create
     */
    @PostMapping("/create")
    @Operation(summary = "Create a new Game", description = "Initializes a new game session with three players (White, Black, Red) and returns the unique Game ID.")
    public ResponseEntity<String> createGame(@RequestBody Map<String, String> payload) {

        String white = payload.getOrDefault("white", "Player White");
        String black = payload.getOrDefault("black", "Player Black");
        String red   = payload.getOrDefault("red", "Player Red");
        Game game = gameService.createGame(white, black, red);
        //return ResponseEntity.ok(game.getGameId());
        return ResponseEntity.status(HttpStatus.CREATED).body(game.getGameId());
    }

    /**
     * Get the current state of the board (for refreshing the UI).
     * Endpoint: GET /api/game/{gameId}
     */
    @GetMapping("/{gameId}")
    @Operation(summary = "Get Game State", description = "Retrieves the current board layout, player turn, and game status for a specific Game ID.")
    public ResponseEntity<GameStateDTO> getGameState(@PathVariable String gameId) {
        Game game = gameService.getGame(gameId);
        if (game == null) {
            return ResponseEntity.notFound().build();
        }

        // Convert the internal Game model to a safe DTO for the frontend
        GameStateDTO dto = new GameStateDTO(
                game.getBoard().toDTO(),
                game.getCurrentTurn(),
                game.getStatus(),
                null,
                game.getWhitePlayerName(),
                game.getBlackPlayerName(),
                game.getRedPlayerName()
        );

        return ResponseEntity.ok(dto);
    }

    /**
     * Make a move.
     * Endpoint: POST /api/game/move
     */
    @PostMapping("/move")
    @Operation(summary = "Make a Move", description = "Attempts to move a piece from one hex to another. Validates the move according to 3-player rules.")
    public ResponseEntity<MoveResponse> makeMove(@RequestBody MoveRequest request) {
        MoveResponse response = gameService.processMove(request);

        if (!response.valid()) {
            return ResponseEntity.badRequest().body(response);
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(response);    }

    @PostMapping("/valid-moves")
    @Operation(summary = "Get Valid Moves", description = "Calculates all legal destination hexes for a piece at a specific coordinate.")
    public ResponseEntity<List<HexCellDTO>> getValidMoves(@RequestBody ValidMovesRequest request) {
        List<HexCellDTO> moves = gameService.calculateValidMoves(
                request.getGameId(),
                request.getQ(),
                request.getR(),
                request.getS()
        );
        return ResponseEntity.ok(moves);
    }
}