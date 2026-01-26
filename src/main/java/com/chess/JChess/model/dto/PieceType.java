package com.chess.JChess.model.dto;

public enum PieceType {

    KING("K"),
    QUEEN("Q"),
    ROOK("R"),
    BISHOP("B"),
    KNIGHT("N"),
    PAWN("P"),
    SUPER_PAWN("S"),

    // If you add special 3‑player pieces later:
    // ARCHER("A"),
    // CHANCELLOR("C"),
    // WIZARD("W"),

    EMPTY("");

    private String symbol;

    PieceType(String symbol) {
        this.symbol = symbol;
    }

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }
}
