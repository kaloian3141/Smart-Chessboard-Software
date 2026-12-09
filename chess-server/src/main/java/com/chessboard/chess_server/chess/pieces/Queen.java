package com.chessboard.chess_server.chess.pieces;

import java.util.ArrayList;
import java.util.List;

public class Queen extends Piece {
    
    public Queen(Color color) {
        super(color);
    }
    
    @Override
    public List<int[]> getPossibleMoves(int fromRow, int fromCol) {
        List<int[]> moves = new ArrayList<>();
        
        // All 8 directions (horizontal, vertical, diagonal)
        int[][] directions = {
            {0, 1}, {0, -1}, {1, 0}, {-1, 0},
            {1, 1}, {1, -1}, {-1, 1}, {-1, -1}
        };
        
        for (int[] dir : directions) {
            int dRow = dir[0];
            int dCol = dir[1];
            
            for (int i = 1; i < 8; i++) {
                int newRow = fromRow + (dRow * i);
                int newCol = fromCol + (dCol * i);
                
                if (newRow < 0 || newRow >= 8 || newCol < 0 || newCol >= 8) {
                    break;
                }
                
                moves.add(new int[]{newRow, newCol, dRow, dCol});
            }
        }
        
        return moves;
    }
    

}

