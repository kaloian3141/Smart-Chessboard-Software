package com.chessboard.chess_server.model.message.board;

import com.chessboard.chess_server.model.message.BoardMessage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Board announces itself when the WebSocket opens.
 * Lets the server map the TCP connection to a logical boardId.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HelloMessage implements BoardMessage {
    private String boardId;
    private String firmwareVersion;
}