package com.chessboard.chess_server.model.message.client;

import com.chessboard.chess_server.chess.GameResult;
import com.chessboard.chess_server.model.message.ClientMessage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Game ended — checkmate, stalemate, resignation, etc.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GameOverMessage implements ClientMessage 
{
    private String boardId;
    private String gameId;
    private GameResult.ResultType result;
    private String reason;
    private String finalFen;
}