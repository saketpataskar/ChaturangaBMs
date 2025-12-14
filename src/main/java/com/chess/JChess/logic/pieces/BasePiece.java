package com.chess.JChess.logic.pieces;

import com.chess.JChess.model.PieceColor;
import com.chess.JChess.model.PieceType;
import com.chess.JChess.logic.board.HexBoard;
import com.chess.JChess.logic.board.HexPosition;

import java.util.List;

public abstract class BasePiece {

    protected final PieceColor color;
    protected final PieceType type;

    public BasePiece(PieceColor color, PieceType type) {
        this.color = color;
        this.type = type;
    }

    public PieceColor getColor() { return color; }
    public PieceType getType() { return type; }

    public abstract List<HexPosition> generateMoves(HexBoard board, HexPosition from);
}
