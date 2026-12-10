package com.chessboard.chess_server.model.message.board;

import com.chessboard.chess_server.model.message.BoardMessage;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Server -> board: "please read your sensors and reply with PositionMessage".
 * Sent when a player presses "Done" or when the clock registers a move.
 */
@Data
@NoArgsConstructor
public class ScanRequestMessage implements BoardMessage 
{
    
}