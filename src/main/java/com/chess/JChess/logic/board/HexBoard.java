package com.chess.JChess.logic.board;

import com.chess.JChess.logic.pieces.BasePiece;
import com.chess.JChess.model.dto.HexCellDTO;
import lombok.Getter;

import java.util.*;
import java.util.function.Predicate;

public class HexBoard {

    @Getter
    private final int radius;

    // Use HexPosition as key
    private final Map<HexPosition, HexCell> cells = new HashMap<>();

    public HexBoard(int radius) {
        this.radius = radius;
        generateBoard();
    }

    // --- ADDED THIS METHOD TO FIX THE ERROR ---
    public Map<HexPosition, HexCell> getCells() {
        return cells;
    }
    // ------------------------------------------

    private void generateBoard() {
        for (int q = -radius; q <= radius; q++) {
            for (int r = -radius; r <= radius; r++) {
                int s = -q - r;
                if (Math.abs(s) <= radius) {
                    HexPosition pos = new HexPosition(q, r, s);
                    cells.put(pos, new HexCell(pos));
                }
            }
        }
    }

    public boolean isInsideBoard(HexPosition pos) {
        return Math.abs(pos.q()) <= radius &&
                Math.abs(pos.r()) <= radius &&
                Math.abs(pos.s()) <= radius;
    }

    public boolean isValidPosition(HexPosition pos) {
        return cells.containsKey(pos);
    }

    public HexCell getCell(HexPosition pos) {
        return cells.get(pos);
    }

    public BasePiece getPiece(HexPosition pos) {
        HexCell cell = getCell(pos);
        return cell == null ? null : cell.getPiece();
    }

    public void placePiece(HexPosition pos, BasePiece piece) {
        HexCell cell = getCell(pos);
        if (cell != null) {
            cell.setPiece(piece);
        }
    }

    public void removePiece(HexPosition pos) {
        HexCell cell = getCell(pos);
        if (cell != null) {
            cell.setPiece(null);
        }
    }

    public boolean isOccupied(HexPosition pos) {
        return getPiece(pos) != null;
    }

    public List<HexCell> filterCells(Predicate<HexCell> filter) {
        List<HexCell> result = new ArrayList<>();
        for (HexCell cell : cells.values()) {
            if (filter.test(cell)) {
                result.add(cell);
            }
        }
        return result;
    }

    public List<HexCellDTO> toDTO() {
        List<HexCellDTO> list = new ArrayList<>();

        for (HexCell cell : cells.values()) {
            BasePiece piece = cell.getPiece();
            list.add(new HexCellDTO(
                    cell.getPosition().q(),
                    cell.getPosition().r(),
                    cell.getPosition().s(),
                    piece != null ? piece.getType() : null,
                    piece != null ? piece.getColor() : null
            ));
        }
        return list;
    }

    // Add this to your HexBoard.java or a utility class
    public boolean isPathClear(HexPosition start, HexPosition end) {
        int distance = (Math.abs(start.q() - end.q())
                + Math.abs(start.r() - end.r())
                + Math.abs(start.s() - end.s())) / 2;

        int dq = end.q() - start.q();
        int dr = end.r() - start.r();
        int ds = end.s() - start.s();

        // Normalize direction to -1, 0, or 1
        int stepQ = Integer.compare(dq, 0); // moves closer to end q
        int stepR = Integer.compare(dr, 0);
        int stepS = Integer.compare(ds, 0);

        // Sometimes straight lines on hex grids result in step being "2" or logic varying.
        // A robust way for hex lerp (linear interpolation):
        for (int i = 1; i < distance; i++) {
            // Linear interpolation formula for hex grids
            double t = (double) i / distance;
            int q = (int) Math.round(start.q() + (end.q() - start.q()) * t);
            int r = (int) Math.round(start.r() + (end.r() - start.r()) * t);
            int s = (int) Math.round(start.s() + (end.s() - start.s()) * t);

            if (isOccupied(new HexPosition(q, r, s))) {
                return false; // Path blocked
            }
        }
        return true;
    }
}