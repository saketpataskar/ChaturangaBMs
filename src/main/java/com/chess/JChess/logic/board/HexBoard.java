package com.chess.JChess.logic.board;

import com.chess.JChess.logic.pieces.BasePiece;
import com.chess.JChess.model.dto.HexCellDTO;
import lombok.Getter;

import java.util.*;
import java.util.function.Predicate;

/**
 * Represents the hexagonal game board.
 * <p>
 * The board uses a <b>Cube Coordinate System</b> (q, r, s) where {@code q + r + s = 0}.
 * It manages the grid of cells, piece placement, and boundary checks.
 * </p>
 */
public class HexBoard {

    /**
     * The radius of the hexagonal board (distance from center to edge).
     */
    @Getter
    private final int radius;

    /**
     * Internal storage of board cells, mapped by their position coordinates.
     */
    private final Map<HexPosition, HexCell> cells = new HashMap<>();

    /**
     * Creates a new hexagonal board with the specified radius.
     * Automatically generates the grid of cells.
     *
     * @param radius The radius (number of rings) of the hexagon.
     */
    public HexBoard(int radius) {
        this.radius = radius;
        generateBoard();
    }

    /**
     * Retrieves the raw map of cells.
     *
     * @return The map of {@link HexPosition} to {@link HexCell}.
     */
    public Map<HexPosition, HexCell> getCells() {
        return cells;
    }

    /**
     * Generates the grid of hexagonal cells based on the board radius.
     * Ensures all generated positions satisfy the constraint {@code q + r + s = 0}.
     */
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

    /**
     * Checks if a given position falls within the board boundaries.
     *
     * @param pos The position to check.
     * @return {@code true} if the coordinates are within the radius.
     */
    public boolean isInsideBoard(HexPosition pos) {
        return Math.abs(pos.q()) <= radius &&
                Math.abs(pos.r()) <= radius &&
                Math.abs(pos.s()) <= radius;
    }

    /**
     * Checks if a position corresponds to a valid, existing cell on the board.
     *
     * @param pos The position to check.
     * @return {@code true} if the cell exists in the map.
     */
    public boolean isValidPosition(HexPosition pos) {
        return cells.containsKey(pos);
    }

    /**
     * Retrieves the cell object at a specific position.
     *
     * @param pos The coordinates.
     * @return The {@link HexCell} or {@code null} if out of bounds.
     */
    public HexCell getCell(HexPosition pos) {
        return cells.get(pos);
    }

    /**
     * Retrieves the piece located at a specific position.
     *
     * @param pos The coordinates to check.
     * @return The {@link BasePiece} located there, or {@code null} if empty/invalid.
     */
    public BasePiece getPiece(HexPosition pos) {
        HexCell cell = getCell(pos);
        return cell == null ? null : cell.getPiece();
    }

    /**
     * Places a piece on the board at the specified position.
     * Overwrites any existing piece at that location.
     *
     * @param pos   The target coordinates.
     * @param piece The piece to place.
     */
    public void placePiece(HexPosition pos, BasePiece piece) {
        HexCell cell = getCell(pos);
        if (cell != null) {
            cell.setPiece(piece);
        }
    }

    /**
     * Removes the piece from the specified position, leaving the cell empty.
     *
     * @param pos The coordinates to clear.
     */
    public void removePiece(HexPosition pos) {
        HexCell cell = getCell(pos);
        if (cell != null) {
            cell.setPiece(null);
        }
    }

    /**
     * Checks if a specific position is currently occupied by any piece.
     *
     * @param pos The coordinates to check.
     * @return {@code true} if a piece exists there.
     */
    public boolean isOccupied(HexPosition pos) {
        return getPiece(pos) != null;
    }

    /**
     * Returns a list of all cells that match a given condition.
     *
     * @param filter A predicate to filter cells (e.g., finding all occupied cells).
     * @return A list of matching {@link HexCell} objects.
     */
    public List<HexCell> filterCells(Predicate<HexCell> filter) {
        List<HexCell> result = new ArrayList<>();
        for (HexCell cell : cells.values()) {
            if (filter.test(cell)) {
                result.add(cell);
            }
        }
        return result;
    }

    /**
     * Converts the internal board state into a Data Transfer Object (DTO) for the frontend.
     *
     * @return A list of {@link HexCellDTO} representing the current board state.
     */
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

    /**
     * Checks if the straight-line path between two positions is clear of obstacles.
     * Used for sliding pieces like Rooks, Bishops, and Queens.
     * <p>
     * Uses linear interpolation (Lerp) to check every cell between start and end.
     * </p>
     *
     * @param start The starting position (exclusive).
     * @param end   The ending position (exclusive).
     * @return {@code true} if all cells strictly between start and end are empty.
     */
    public boolean isPathClear(HexPosition start, HexPosition end) {
        int distance = (Math.abs(start.q() - end.q())
                + Math.abs(start.r() - end.r())
                + Math.abs(start.s() - end.s())) / 2;

        for (int i = 1; i < distance; i++) {
            // Linear interpolation formula for hex grids to find intermediate cells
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