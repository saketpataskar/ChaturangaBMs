package com.chess.JChess.logic.board;

public class HexDirection {

    // Cube coordinate directions
    public static final HexPosition[] DIRECTIONS = {
            new HexPosition(1, -1, 0),
            new HexPosition(1, 0, -1),
            new HexPosition(0, 1, -1),
            new HexPosition(-1, 1, 0),
            new HexPosition(-1, 0, 1),
            new HexPosition(0, -1, 1)
    };
}
