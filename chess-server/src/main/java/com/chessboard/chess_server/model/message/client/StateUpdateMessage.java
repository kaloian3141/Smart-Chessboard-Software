package com.chessboard.chess_server.model.message.client;

import com.chessboard.chess_server.chess.pieces.Color;
import com.chessboard.chess_server.model.GameMode;
import com.chessboard.chess_server.model.GameStatus;
import com.chessboard.chess_server.model.message.ClientMessage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Full snapshot of the game state. Sent after every applied move and to any
 * new client that joins (so they can render the current position).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StateUpdateMessage implements ClientMessage {
    private String boardId;
    private String gameId;
    private GameMode mode;
    private GameStatus status;
    private String fen;
    private Color turn;
    private List<String> historyUci;
    private String lastMoveUci;
}