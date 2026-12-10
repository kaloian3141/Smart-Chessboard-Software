package com.chessboard.chess_server.model.message.client;

import com.chessboard.chess_server.model.message.ClientMessage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Client subscribes to a board's room. After this, the client receives
 * all broadcasts for that board (state updates, analysis, warnings).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class JoinRoomMessage implements ClientMessage 
{
    private String boardId;
}