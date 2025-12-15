package com.chess.JChess.model.dto;

/**
 * Incoming payload when a player attempts a move.
 * Using q, r, s coordinates to match the HexPosition logic.
 */

public record MoveRequest(
        // Start Coordinate
        int fromQ,
        int fromR,
        int fromS,

        // Target Coordinate
        int toQ,
        int toR,
        int toS,

        // Metadata
        String playerId, // e.g., "WHITE"
        String gameId
) {}