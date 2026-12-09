package com.chessboard.chess_server.chess.pieces;

public enum Color {
    WHITE, 
    BLACK;

    public Color opposite() 
    { 
        return this == WHITE ? BLACK : WHITE; 
    }
}