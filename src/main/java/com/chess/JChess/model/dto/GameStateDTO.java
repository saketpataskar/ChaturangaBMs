package com.chess.JChess.model.dto;

import com.chess.JChess.model.PieceColor;
import java.util.List;

// No import needed for GameStatus because it is in the same package (model.dto)

public record GameStateDTO(
        List<HexCellDTO> board,
        PieceColor currentPlayer,
        GameStatus status,         // Uses com.chess.JChess.model.dto.GameStatus
        PieceColor winner
) {}