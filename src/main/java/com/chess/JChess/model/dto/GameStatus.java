package com.chess.JChess.model.dto;

public enum GameStatus {

    // --- Pre-Game ---
    WAITING_FOR_PLAYERS,  // Lobby is open, waiting for 3rd person
    STARTING,             // All players joined, board initializing

    // --- Active Gameplay ---
    IN_PROGRESS,          // Normal state
    CHECK,                // Optional: Use if you want the UI to flash "CHECK!" globally

    // --- End Game Scenarios ---
    CHECKMATE,            // A king has been checkmated
    STALEMATE,            // Current player has no moves but is not in check (Draw)
    RESIGNATION,          // A player gave up
    TIMEOUT,              // A player's clock ran out

    // --- Specific 3-Player Outcomes ---
    // Useful if your rules allow the game to continue after one person dies
    PLAYER_ELIMINATED,

    // --- Final States ---
    DRAW,                 // Agreed draw or repetition
    FINISHED              // Generic completion (look at GameStateDTO.winner for who won)
}