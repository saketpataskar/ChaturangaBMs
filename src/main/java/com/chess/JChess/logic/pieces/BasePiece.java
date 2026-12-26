package com.chess.JChess.logic.pieces;

import com.chess.JChess.logic.board.HexBoard;
import com.chess.JChess.logic.board.HexPosition;
import com.chess.JChess.model.dto.PieceColor;
import com.chess.JChess.model.dto.PieceType;
import lombok.Getter;

import java.util.List;

@Getter
public abstract class BasePiece {

    protected final PieceColor color;
    protected final PieceType type;

    public BasePiece(PieceColor color, PieceType type) {
        this.color = color;
        this.type = type;
    }

    // Abstract method that every piece must implement
    public abstract List<HexPosition> generateMoves(HexBoard board, HexPosition from);
    // Inside BasePiece.java
    public abstract boolean isValidMove(HexBoard board, HexPosition start, HexPosition end);
}