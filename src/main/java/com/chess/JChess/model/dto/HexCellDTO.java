package com.chess.JChess.model.dto;

import com.chess.JChess.model.PieceColor;
import com.chess.JChess.model.PieceType;

public class HexCellDTO {

    private int q;
    private int r;
    private int s;

    private PieceType pieceType;
    private PieceColor pieceColor;

    public HexCellDTO(int q, int r, int s, PieceType pieceType, PieceColor pieceColor) {
        this.q = q;
        this.r = r;
        this.s = s;
        this.pieceType = pieceType;
        this.pieceColor = pieceColor;
    }

    public int getQ() { return q; }
    public int getR() { return r; }
    public int getS() { return s; }

    public PieceType getPieceType() { return pieceType; }
    public PieceColor getPieceColor() { return pieceColor; }
}

