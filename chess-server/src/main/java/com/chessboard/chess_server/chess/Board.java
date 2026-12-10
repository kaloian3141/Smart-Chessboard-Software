package com.chessboard.chess_server.chess;

import com.chessboard.chess_server.chess.pieces.*;
import com.chessboard.chess_server.chess.exceptions.InvalidSquareException;

public class Board
{
    private Square[][] squares;

    public Board() {
        this.squares = new Square[8][8];
        this.initEmptyBoard();
        this.setStartingPosition();
    }
    private void initEmptyBoard()
    {
        for(int row = 0; row < 8; row++) 
        {
            for(int col = 0; col < 8; col++) 
            {
                this.squares[row][col] = new Square(row, col);
            }
        }
    }

    private void setStartingPosition()
    {
         for(int col = 0; col < 8; col++) {
            this.squares[6][col].setPiece(new Pawn(Color.WHITE));
            this.squares[1][col].setPiece(new Pawn(Color.BLACK));
            if(col == 0 || col == 7)
            {
                this.squares[7][col].setPiece(new Rook(Color.WHITE));
                this.squares[0][col].setPiece(new Rook(Color.BLACK));
            }
            if(col == 1 || col == 6)
            {
                this.squares[7][col].setPiece(new Knight(Color.WHITE));
                this.squares[0][col].setPiece(new Knight(Color.BLACK));
            }
            if(col == 2 || col == 5)
            {
                this.squares[7][col].setPiece(new Bishop(Color.WHITE));
                this.squares[0][col].setPiece(new Bishop(Color.BLACK));
            }
            if(col == 3)
            {
                this.squares[7][col].setPiece(new Queen(Color.WHITE));
                this.squares[0][col].setPiece(new Queen(Color.BLACK));
            }
            if(col == 4)
            {
                this.squares[7][col].setPiece(new King(Color.WHITE));
                this.squares[0][col].setPiece(new King(Color.BLACK));
            }
        }

    }

    //get square by row and col
    public Square getSquare(int row, int col) throws InvalidSquareException {
        if(row < 0 || row > 7 || col < 0 || col > 7)
            throw new InvalidSquareException(row, col);
        return this.squares[row][col];
    }
    //get square by file and rank(e.g., d4)
    public Square getSquare(String square)
    {
        String files = "abcdefgh";
        String ranks = "87654321";
        int col = files.indexOf(square.charAt(0));
        int row = ranks.indexOf(square.charAt(1));
        return this.squares[row][col];
    }
    public Square[][] getSquares()
    {
        return this.squares;
    }

    public void clearboard()
    {
        for(int row = 0; row < 8; row++) 
        {
            for(int col = 0; col < 8; col++) 
            {
                this.squares[row][col].removePiece();
            }
        }
    }
}
