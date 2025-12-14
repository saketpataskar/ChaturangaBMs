package com.chess.JChess.logic.board;

import java.util.ArrayList;
import java.util.List;

public class HexUtils {

    // Manhattan distance for cube hex grid
    public static int distance(HexPosition a, HexPosition b) {
        return (Math.abs(a.x() - b.x()) +
                Math.abs(a.y() - b.y()) +
                Math.abs(a.z() - b.z())) / 2;
    }

    // Returns all valid neighbors (6 directions)
    public static List<HexPosition> neighbors(HexBoard board, HexPosition pos) {
        List<HexPosition> list = new ArrayList<>();

        for (HexPosition dir : HexDirection.DIRECTIONS) {
            HexPosition next = new HexPosition(
                    pos.x() + dir.x(),
                    pos.y() + dir.y(),
                    pos.z() + dir.z()
            );
            if (board.exists(next)) {
                list.add(next);
            }
        }
        return list;
    }

    // Slide in a direction (used by rook/queen)
    public static List<HexPosition> slide(HexBoard board, HexPosition start, HexPosition direction) {
        List<HexPosition> result = new ArrayList<>();

        HexPosition current = start;
        while (true) {
            current = current.add(direction);

            if (!board.exists(current)) break;

            result.add(current);
            HexCell cell = board.getCell(current);

            // stop if a piece is blocking
            if (cell.isOccupied()) break;
        }
        return result;
    }
}

