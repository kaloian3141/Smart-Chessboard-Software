package com.chessboard.chess_server.model.message.board;

import com.chessboard.chess_server.model.message.BoardMessage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Board's reply to a scan request.
 * position = FEN board section (just the piece placement, no turn/castling/etc).
 * Example: "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR"
 *
 * The server combines this with its tracked state (turn, castling rights, EP target)
 * to reconstruct the full picture and determine what move was played.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PositionMessage implements BoardMessage 
{
    private String position;
    private long timestamp;
}