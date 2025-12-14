package com.chess.JChess.logic.board;

import com.chess.JChess.logic.pieces.BasePiece;
import com.chess.JChess.model.dto.HexCellDTO;
import lombok.Getter;

import java.util.*;
import java.util.function.Predicate;

public class HexBoard {

    @Getter
    private final int radius;
    private final Map<String, HexCell> cells = new HashMap<>();

    public HexBoard(int radius) {
        this.radius = radius;
        generateBoard();
    }

    private void generateBoard() {
        for (int q = -radius; q <= radius; q++) {
            for (int r = -radius; r <= radius; r++) {
                int s = -q - r;
                if (Math.abs(s) <= radius) {
                    HexPosition pos = new HexPosition(q, r, s);
                    cells.put(pos.key(), new HexCell(pos));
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
        return cells.containsKey(pos.key());
    }

    public HexCell getCell(HexPosition pos) {
        return cells.get(pos.key());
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

}
