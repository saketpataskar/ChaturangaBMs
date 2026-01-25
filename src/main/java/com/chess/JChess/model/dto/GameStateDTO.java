package com.chess.JChess.model.dto;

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