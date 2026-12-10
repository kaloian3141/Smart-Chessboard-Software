package com.chessboard.chess_server.model.message.client;

import com.chessboard.chess_server.model.message.ClientMessage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Training mode: the engine has chosen its move. The player must execute
 * it on the physical board and press "Done".
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EngineMovePendingMessage implements ClientMessage 
{
    private String boardId;
    private String gameId;
    private String uci;
    private String san;
}