package com.chess.JChess.logic.board;

import java.util.HashMap;
import java.util.Map;

public class HexBoard {

    private final int radius;
    private final Map<String, HexCell> cells = new HashMap<>();

    public HexBoard(int radius) {
        this.radius = radius;
        initializeBoard();
    }

    private void initializeBoard() {
        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                int z = -x - y;

                if (Math.abs(z) <= radius) {
                    HexPosition pos = new HexPosition(x, y, z);
                    cells.put(key(x, y, z), new HexCell(pos));
                }
            }
        }
    }

    private String key(int x, int y, int z) {
        return x + "," + y + "," + z;
    }

    public boolean exists(HexPosition pos) {
        return cells.containsKey(key(pos.x(), pos.y(), pos.z()));
    }

    public HexCell getCell(HexPosition pos) {
        return cells.get(key(pos.x(), pos.y(), pos.z()));
    }

    public int getRadius() {
        return radius;
    }
}
