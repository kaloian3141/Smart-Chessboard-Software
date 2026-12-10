package com.chessboard.chess_server.model.message.client;

import com.chessboard.chess_server.model.message.ClientMessage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Stockfish analysis of the current position.
 *
 * evaluationCentipawns: positive = white advantage, negative = black advantage.
 * mateIn: non-null when forced mate is detected (positive = white mates in N, negative = black).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnalysisMessage implements ClientMessage 
{
    private String boardId;
    private String fen;
    private Integer evaluationCentipawns;
    private Integer mateIn;
    private String bestMoveUci;
    private List<String> principalVariationUci;
    private int depth;
}