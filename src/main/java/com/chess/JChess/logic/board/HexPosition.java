package com.chess.JChess.logic.board;


public record HexPosition(int x, int y, int z) {

    public HexPosition {
        if (x + y + z != 0) {
            throw new IllegalArgumentException("Invalid cube coordinate: x + y + z must equal 0");
        }
    }

    public HexPosition add(HexPosition other) {
        return new HexPosition(
                this.x + other.x(),
                this.y + other.y(),
                this.z + other.z()
        );
    }
}
