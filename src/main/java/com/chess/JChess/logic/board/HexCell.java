package com.chess.JChess.logic.board;

import com.chess.JChess.logic.pieces.BasePiece;
import lombok.Setter;

public class HexCell {

    private final HexPosition position;
    // FIXED
    @Setter
    private BasePiece piece; // FIXED

    public HexCell(HexPosition position) {
        this.position = position;
    }

    public HexPosition getPosition() {
        return position;
    }

    public BasePiece getPiece() {  // FIXED
        return piece;
    }

}
