package com.chess.JChess.logic.board;

import com.chess.JChess.model.Piece;

public class HexCell {

    private final HexPosition position;
    private Piece piece;

    public HexCell(HexPosition position) {
        this.position = position;
        this.piece = null;
    }

    public HexPosition getPosition() {
        return position;
    }

    public Piece getPiece() {
        return piece;
    }

    public void setPiece(Piece piece) {
        this.piece = piece;
    }

    public boolean isOccupied() {
        return piece != null;
    }
}
