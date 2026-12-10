package com.chessboard.chess_server.chess.exceptions;

public class InvalidFenException extends Exception 
{

    public InvalidFenException(String message) 
    {
        super(message);
    }

    public InvalidFenException(String message, Throwable cause) 
    {
        super(message, cause);
    }
}