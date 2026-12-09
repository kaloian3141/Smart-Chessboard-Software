package com.chessboard.chess_server.chess.pieces;

import java.util.List;

public abstract class Piece {
    protected Color color;
    protected boolean hasMoved;
    
    /**
     * Constructor for a chess piece.
     * 
     * @param color The color of the piece ("WHITE" or "BLACK")
     */
    public Piece(Color color) 
    {
        this.color = color;
        this.hasMoved = false;
        
    }
    
    /**
     * Get all possible move directions/patterns for this piece from a given position.
     * This returns the theoretical moves without considering board state.
     * 
     * @param fromRow Current row position (0-7)
     * @param fromCol Current column position (0-7)
     * @return List of possible move positions as int arrays [row, col]
     */
    public abstract List<int[]> getPossibleMoves(int fromRow, int fromCol);
    
    
    /**
     * Get the color of this piece.
     * 
     * @return "WHITE" or "BLACK"
     */
    public Color getColor() {
        return color;
    }
    
    /**
     * Check if this piece has moved.
     * 
     * @return true if the piece has moved, false otherwise
     */
    public boolean hasMoved() {
        return hasMoved;
    }
    
    /**
     * Mark this piece as having moved.
     */
    public void setMoved(boolean moved) {
        this.hasMoved = moved;
    }
    
    /**
     * Get the name of the piece type.
     * 
     * @return The class name of the piece
     */
    public String getType() {
        return this.getClass().getSimpleName();
    }
    
    public String getPieceLetter() {
        switch (this.getType()) 
        {
            case "King": return "K";
            case "Queen": return "Q";
            case "Rook": return "R";
            case "Bishop": return "B";
            case "Knight": return "N";
            default: return ""; 
        }
    }
    
}

