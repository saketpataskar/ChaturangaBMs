package com.chess.JChess.model.dto;

import com.chess.JChess.model.PieceColor;
import java.util.List;

public record GameStateDTO(
        List<HexCellDTO> board,
        PieceColor currentPlayer,
        GameStatus status,
        PieceColor winner,
        String whitePlayerName,
        String blackPlayerName,
        String redPlayerName
) {}