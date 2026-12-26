package com.chess.JChess.model.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ValidMovesRequest {
    private String gameId;
    private int q;
    private int r;
    private int s;
}
