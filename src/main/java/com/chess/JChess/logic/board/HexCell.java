package com.chess.JChess.logic.board;

import com.chess.JChess.logic.pieces.BasePiece;
import com.chess.JChess.model.dto.HexCellDTO;
import lombok.Getter;
import lombok.Setter;

@Getter
public class HexCell {

    private final HexPosition position;
    @Setter
    private BasePiece piece;

    public HexCell(HexPosition position) {
        this.position = position;
    }

    public boolean isEmpty() {
        return piece == null;
    }

    // IMPORTANT: Maps this cell to the DTO for the frontend
    public HexCellDTO toDTO() {
        return new HexCellDTO(
                position.q(),
                position.r(),
                position.s(),
                (piece != null) ? piece.getType() : null,
                (piece != null) ? piece.getColor() : null
        );
    }
}