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

import java.util.List;
import java.util.Map;

//Commit for Milestone1-CCD
@RestController
@RequestMapping("/api/game")
@CrossOrigin(origins = "http://localhost:3000")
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
    public ResponseEntity<String> createGame(@RequestBody Map<String, String> payload) {

        String white = payload.getOrDefault("white", "Player White");
        String black = payload.getOrDefault("black", "Player Black");
        String red   = payload.getOrDefault("red", "Player Red");
        Game game = gameService.createGame(white, black, red);
        return ResponseEntity.ok(game.getGameId());
    }

    /**
     * Get the current state of the board (for refreshing the UI).
     * Endpoint: GET /api/game/{gameId}
     */
    @GetMapping("/{gameId}")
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
    public ResponseEntity<MoveResponse> makeMove(@RequestBody MoveRequest request) {
        MoveResponse response = gameService.processMove(request);

        if (!response.valid()) {
            return ResponseEntity.badRequest().body(response);
        }

        return ResponseEntity.ok(response);
    }

    @PostMapping("/valid-moves")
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