package com.chessboard.chess_server.model.message.client;

import com.chessboard.chess_server.model.GameMode;
import com.chessboard.chess_server.model.message.ClientMessage;
import com.chessboard.chess_server.chess.pieces.Color;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Client starts a new game in the subscribed room.
 * humanColor is required for TRAINING, ignored for MATCH.
 * engineSkillLevel is required for TRAINING, ignored otherwise.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StartGameMessage implements ClientMessage 
{
    private String boardId;
    private GameMode mode;
    private Color humanColor;
    private Integer engineSkillLevel;
}