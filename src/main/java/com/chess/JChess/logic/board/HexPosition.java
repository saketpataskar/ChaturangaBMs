package com.chess.JChess.logic.board;

public record HexPosition(int q, int r, int s) {
    public HexPosition {
        if (q + r + s != 0) {
            throw new IllegalArgumentException("Cube coordinates must satisfy q + r + s = 0");
        }
    }

    public HexPosition add(HexPosition other) {
        return new HexPosition(this.q + other.q, this.r + other.r, this.s + other.s);
    }

    public HexPosition scale(int factor) {
        return new HexPosition(this.q * factor, this.r * factor, this.s * factor);
    }

    @Override
    public String toString() {
        return String.format("[%d, %d, %d]", q, r, s);
    }
}