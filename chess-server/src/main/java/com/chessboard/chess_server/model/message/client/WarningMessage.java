package com.chessboard.chess_server.model.message.client;

import com.chessboard.chess_server.model.message.ClientMessage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Something is wrong with the scanned position — most commonly, the player
 * made the wrong move for the engine in training mode. UI should show this
 * prominently and the game is paused until the position is corrected.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WarningMessage implements ClientMessage {
    private String boardId;
    private String expectedUci;
    private String actualUci;
    private String message;
}