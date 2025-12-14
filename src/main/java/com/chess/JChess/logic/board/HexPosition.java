package com.chess.JChess.logic.board;

public record HexPosition(int q, int r, int s) {

    public HexPosition {
        if (q + r + s != 0) {
            throw new IllegalArgumentException("Invalid cube coordinate: q + r + s must equal 0");
        }
    }

    public HexPosition add(HexPosition other) {
        return new HexPosition(
                this.q + other.q(),
                this.r + other.r(),
                this.s + other.s()
        );
    }

    public String key() {
        return q + "," + r + "," + s;
    }
}
