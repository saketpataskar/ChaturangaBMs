package com.chess.JChess.logic.game;

import com.chess.JChess.logic.board.HexBoard;
import com.chess.JChess.logic.board.HexBoardInitializer;
import com.chess.JChess.model.dto.GameStatus;
import com.chess.JChess.model.dto.PieceColor;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class Game {
    private final String gameId;
    private final HexBoard board;
    private PieceColor currentTurn;
    private GameStatus status;

    private String whitePlayerName;
    private String blackPlayerName;
    private String redPlayerName;

    public Game() {
        this.gameId = UUID.randomUUID().toString();

        // Initialize Board (Radius 6 for 3-player)
        this.board = new HexBoard(8);
        new HexBoardInitializer(this.board).initialize();

        // White always starts
        this.currentTurn = PieceColor.WHITE;
        this.status = GameStatus.WAITING_FOR_PLAYERS;
        this.whitePlayerName = "White";
        this.blackPlayerName = "Black";
        this.redPlayerName = "Red";
    }
}