package com.chess.JChess.model;
import com.chess.JChess.model.PieceType;
import com.chess.JChess.model.PieceColor;



/**
 * A simple model class representing a piece on the board.
 * No movement logic — that lives in the logic layer.
 */
public class Piece {

    private PieceType type;
    private PieceColor color;

    // Board position
    private int x; // column or axial coordinate (for hex)
    private int y; // row or axial coordinate (for hex)

    // Optional: for hexagonal 3-player chess you may add z coordinate later.
    // private int z;

    public Piece() {}

    public Piece(PieceType type, PieceColor color, int x, int y) {
        this.type = type;
        this.color = color;
        this.x = x;
        this.y = y;
    }

    public PieceType getType() {
        return type;
    }

    public void setType(PieceType type) {
        this.type = type;
    }

    public PieceColor getColor() {
        return color;
    }

    public void setColor(PieceColor color) {
        this.color = color;
    }

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    @Override
    public String toString() {
        return color + " " + type + " at (" + x + "," + y + ")";
    }
}
