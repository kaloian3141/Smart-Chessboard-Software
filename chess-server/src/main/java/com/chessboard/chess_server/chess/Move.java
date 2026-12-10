package com.chessboard.chess_server.chess;

import com.chessboard.chess_server.chess.pieces.Piece;

public class Move {

    private Square startSquare;
    private Square endSquare;
    private Piece pieceMoved;
    private Piece pieceCaptured;

    // en passant
    private boolean isEnPassant;
    private Square enPassantCapturingSquare;

    //pawn promotion 
    private boolean isPawnPromotion;
    private Piece pawnPromotionPiece;

    //castle
    private boolean kingSideCastle;
    private boolean queenSideCastle;

    // Previous engine state (for undo)
    private boolean prevCastleKingsideWhite;
    private boolean prevCastleQueensideWhite;
    private boolean prevCastleKingsideBlack;
    private boolean prevCastleQueensideBlack;
    private Square prevEnPassantTarget;


    // Normal move
    public Move(Square startSquare, Square endSquare) 
    {
        if(startSquare.getPiece() == null) 
        {
            throw new IllegalArgumentException("You can't move from empty square");
        }
        if(startSquare.getAlgebraicNotation().equals(endSquare.getAlgebraicNotation())) 
        {
            throw new IllegalArgumentException("Your move end square should be different from your move start square");
        }
        this.startSquare = startSquare;
        this.endSquare = endSquare;
        this.pieceMoved = this.startSquare.getPiece();
        this.pieceCaptured = this.endSquare.getPiece();
        this.isEnPassant = false;
        this.isPawnPromotion = false;
        this.pawnPromotionPiece = null;
        this.kingSideCastle = false;
        this.queenSideCastle = false;
        this.enPassantCapturingSquare = null;
    }

    // Copy constructor
    public Move(Move other) 
    {
        this.startSquare = other.startSquare;
        this.endSquare = other.endSquare;        
        this.pieceMoved = other.pieceMoved;
        this.pieceCaptured = other.pieceCaptured;
        this.isEnPassant = other.isEnPassant;
        this.isPawnPromotion = other.isPawnPromotion;
        this.pawnPromotionPiece = other.pawnPromotionPiece;
        this.kingSideCastle = other.kingSideCastle;
        this.queenSideCastle = other.queenSideCastle;
        this.enPassantCapturingSquare = other.enPassantCapturingSquare;
        this.prevCastleKingsideWhite = other.prevCastleKingsideWhite;
        this.prevCastleQueensideWhite = other.prevCastleQueensideWhite;
        this.prevCastleKingsideBlack = other.prevCastleKingsideBlack;
        this.prevCastleQueensideBlack = other.prevCastleQueensideBlack;
        this.prevEnPassantTarget = other.prevEnPassantTarget;
    }


    //getters

    public Square getStartSquare()
    {
        return this.startSquare;
    }

    public Square getEndSquare()
    {
        return this.endSquare;
    }

    public boolean getIsEnpassant()
    {
        return this.isEnPassant;
    }

    public boolean getIsPawnPromotion()
    {
        return this.isPawnPromotion;
    }

    public Piece getPawnPromotionPiece()
    {
        return this.pawnPromotionPiece;
    }

    public Piece getPieceMoved()
    {
        return this.pieceMoved;
    }

    public Piece getPieceCaptured()
    {
        return this.pieceCaptured;
    }

    public boolean getKingSideCastle()
    {
        return this.kingSideCastle;
    }

    public boolean getQueenSideCastle()
    {
        return this.queenSideCastle;
    }

    public Square getEnPassantCapturingSquare()
    {
        return this.enPassantCapturingSquare;
    }

    public boolean getPrevCastleKingsideWhite()
    {
        return this.prevCastleKingsideWhite;
    }

    public boolean getPrevCastleQueensideWhite() 
    { 
        return this.prevCastleQueensideWhite; 
    }

    public boolean getPrevCastleKingsideBlack() 
    { 
        return this.prevCastleKingsideBlack; 
    }

    public boolean getPrevCastleQueensideBlack() 
    {
        return this.prevCastleQueensideBlack; 
    }

    public Square getPrevEnPassantTarget()
    { 
        return this.prevEnPassantTarget; 
    }

    //setters
    public void setEnpassant()
    {
        this.isEnPassant = true;
    }

    public void setPawnPromotion()
    {
        this.isPawnPromotion = true;
    }

    public void setPawnPromotionPiece(Piece piece)
    {
        this.pawnPromotionPiece = piece;
    }

    public void setPieceMoved(Piece piece)
    {
        this.pieceMoved = piece;
    }

    public void setPieceCaptured(Piece piece)
    {
        this.pieceCaptured = piece;
    }

    public void setEnPassantCapturingSquare(Square square)
    {
        this.enPassantCapturingSquare = square;
    }

    public void setKingSideCastle(boolean v) 
    { 
        this.kingSideCastle = v; 
    }

    public void setQueenSideCastle(boolean v) 
    { 
        this.queenSideCastle = v; 
    }

    public void setPrevCastleKingsideWhite(boolean v) 
    { 
        this.prevCastleKingsideWhite = v; 
    }

    public void setPrevCastleQueensideWhite(boolean v) 
    { 
        this.prevCastleQueensideWhite = v; 
    }

    public void setPrevCastleKingsideBlack(boolean v) 
    { 
        this.prevCastleKingsideBlack = v; 
    }

    public void setPrevCastleQueensideBlack(boolean v) 
    { 
        this.prevCastleQueensideBlack = v; 
    }

    public void setPrevEnPassantTarget(Square s) 
    {
        this.prevEnPassantTarget = s; 
    }

    public boolean areTwoMovesEqual(Move other)
    {
        if(startSquare == null) 
        { 
            if(other.startSquare != null) return false; 
        }
        else if(!startSquare.equals(other.startSquare))
        {
            return false;
        }

        if(endSquare == null) 
        { 
            if(other.endSquare != null) return false; 
        }
        else if(!endSquare.equals(other.endSquare))
        {
            return false;
        }
        if(pieceMoved == null) 
        { 
            if(other.pieceMoved != null) return false; 
        }
        else if(!pieceMoved.equals(other.pieceMoved)) 
        {
            return false;
        }

        if(this.isPawnPromotion != other.isPawnPromotion) return false;
        if(this.isPawnPromotion) 
        {
            if(this.pawnPromotionPiece == null || other.pawnPromotionPiece == null) 
            {
                return false;
            }
            if(!this.pawnPromotionPiece.getType().equals(other.pawnPromotionPiece.getType())) 
            {
                return false;
            }
        }


        return true;
    }

    public String toUci() 
    {
        String from = startSquare.getAlgebraicNotation();
        String to = endSquare.getAlgebraicNotation();
        if (isPawnPromotion && pawnPromotionPiece != null) {
            return from + to + pawnPromotionPiece.getPieceLetter().toLowerCase();
        }
        return from + to;
    }


    @Override
    public String toString() 
    {
        if(this.kingSideCastle)
        {
            return "0-0";
        }
        else if(this.queenSideCastle)
        {
            return "0-0-0";
        }
        StringBuilder sb = new StringBuilder();
        String pieceLetter = this.pieceMoved.getPieceLetter();
        
        if(pieceLetter.isEmpty())
        {
            pieceLetter = this.startSquare.getAlgebraicNotation() + " ";
        }
        sb.append(pieceLetter);
        String capturingText = (this.pieceCaptured != null) ? "x" : "";
        sb.append(capturingText);
        sb.append(endSquare.getAlgebraicNotation());
        if(isPawnPromotion) 
        {
            sb.append("=").append(this.pawnPromotionPiece.getPieceLetter());
        }
        return sb.toString();
    }

}

