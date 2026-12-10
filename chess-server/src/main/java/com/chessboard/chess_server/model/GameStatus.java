package com.chessboard.chess_server.model;

public enum GameStatus {
    WAITING_FOR_BOARD,
    PLAYING,
    PAUSED_WRONG_MOVE,
    GAME_OVER
}