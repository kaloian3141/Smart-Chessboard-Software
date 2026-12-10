package com.chessboard.chess_server.model.message.client;

import com.chessboard.chess_server.model.message.ClientMessage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Player (or clock) signals end of turn. The server will ask the board
 * to scan and process whatever move was made.
 *
 * remainingMs is optional — reserved for when the physical chess clock is wired in.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TurnEndMessage implements ClientMessage {
    private String boardId;
    private Long remainingMs;
}