package com.chess.JChess.logic.board;

import com.chess.JChess.logic.pieces.*;
        import com.chess.JChess.model.PieceColor;

public class HexBoardInitializer {

    private final HexBoard board;

    public HexBoardInitializer(HexBoard board) {
        this.board = board;
    }

    public void initialize() {
        placePlayerPieces(PieceColor.WHITE, -board.getRadius(), true);
        placePlayerPieces(PieceColor.BLACK,  board.getRadius(), false);
        placePlayerPieces(PieceColor.RED,    0, true);  // depends on your third player's side
    }

    private void placePlayerPieces(PieceColor color, int fixedLine, boolean placeByQ) {

        for (HexCell cell : board.filterCells(c -> {
            if (placeByQ) return c.getPosition().q() == fixedLine;
            return c.getPosition().r() == fixedLine;
        })) {
            HexPosition pos = cell.getPosition();

            if (isPawnRank(pos, fixedLine, placeByQ)) {
                board.placePiece(pos, new PawnPiece(color));
            } else if (isMainRank(pos, fixedLine, placeByQ)) {
                board.placePiece(pos, getMainPieceForStartingRow(pos, color));
            }
        }
    }

    private boolean isPawnRank(HexPosition pos, int fixed, boolean byQ) {
        return byQ ? pos.q() == fixed + 1 : pos.r() == fixed + 1;
    }

    private boolean isMainRank(HexPosition pos, int fixed, boolean byQ) {
        return byQ ? pos.q() == fixed : pos.r() == fixed;
    }

    private BasePiece getMainPieceForStartingRow(HexPosition pos, PieceColor color) {
        int r = pos.r();

        if (r == -2) return new RookPiece(color);
        if (r == -1) return new KnightPiece(color);
        if (r == 0)  return new KingPiece(color);
        if (r == 1)  return new QueenPiece(color);
        if (r == 2)  return new BishopPiece(color);

        return null;
    }
}
