package com.chessboard.chess_server.chess.exceptions;
import com.chessboard.chess_server.chess.pieces.Color;
/**
 * Exception thrown when a player attempts to move a piece out of turn.
 */
public class WrongTurnException extends InvalidMoveException {
    
    public WrongTurnException(Color currentTurn, Color attemptedColor) {
        super(String.format("It's %s's turn, but %s attempted to move.", currentTurn.name(), attemptedColor.name()));
    }
    
    public WrongTurnException(String message) {
        super(message);
    }
}

