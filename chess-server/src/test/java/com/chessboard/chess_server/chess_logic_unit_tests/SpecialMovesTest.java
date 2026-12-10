package com.chessboard.chess_server.chess_logic_unit_tests;

import com.chessboard.chess_server.chess.ChessEngine;
import com.chessboard.chess_server.chess.Move;
import com.chessboard.chess_server.chess.Square;
import com.chessboard.chess_server.chess.pieces.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SpecialMovesTest {

    private Move findMove(ChessEngine engine, String from, String to) throws Exception 
    {
        Square start = engine.getBoard().getSquare(from);
        Square end = engine.getBoard().getSquare(to);
        for(Move m : engine.getAllLegalMoves()) 
        {
            if(m.getStartSquare() == start && m.getEndSquare() == end) 
            {
                return m;
            }
        }
        return null;
    }

    private Move findPromotion(ChessEngine engine, String from, String to, Class<? extends Piece> promoType) throws Exception {
        Square start = engine.getBoard().getSquare(from);
        Square end = engine.getBoard().getSquare(to);
        for(Move m : engine.getAllLegalMoves()) 
        {
            if(m.getStartSquare() == start && m.getEndSquare() == end && m.getIsPawnPromotion()) 
            {
                if(promoType.isInstance(m.getPawnPromotionPiece())) 
                {
                    return m;
                }
            }
        }
        return null;
    }

    private void play(ChessEngine engine, String from, String to) throws Exception 
    {
        Move m = findMove(engine, from, to);
        assertNotNull(m, "Expected legal move " + from + " -> " + to);
        engine.makeMove(m);
    }


    @Test
    void kingsideCastle_white_works() throws Exception 
    {
        ChessEngine engine = new ChessEngine();
        play(engine, "e2", "e4");
        play(engine, "e7", "e5");
        play(engine, "g1", "f3");
        play(engine, "g8", "f6");
        play(engine, "f1", "c4");
        play(engine, "f8", "c5");

        Move castle = findMove(engine, "e1", "g1");
        assertNotNull(castle, "Kingside castle should be available");
        assertTrue(castle.getKingSideCastle());

        engine.makeMove(castle);

        assertInstanceOf(King.class, engine.getBoard().getSquare("g1").getPiece());
        assertInstanceOf(Rook.class, engine.getBoard().getSquare("f1").getPiece());
        assertFalse(engine.getBoard().getSquare("e1").hasPiece());
        assertFalse(engine.getBoard().getSquare("h1").hasPiece());
    }

    @Test
    void queensideCastle_white_works() throws Exception 
    {
        ChessEngine engine = new ChessEngine();
        play(engine, "d2", "d4");
        play(engine, "d7", "d5");
        play(engine, "b1", "c3");
        play(engine, "b8", "c6");
        play(engine, "c1", "f4");
        play(engine, "c8", "f5");
        play(engine, "d1", "d2");
        play(engine, "d8", "d7");

        Move castle = findMove(engine, "e1", "c1");
        assertNotNull(castle, "Queenside castle should be available");
        assertTrue(castle.getQueenSideCastle());

        engine.makeMove(castle);

        assertInstanceOf(King.class, engine.getBoard().getSquare("c1").getPiece());
        assertInstanceOf(Rook.class, engine.getBoard().getSquare("d1").getPiece());
    }

    @Test
    void castle_blocked_notLegal() throws Exception 
    {
        ChessEngine engine = new ChessEngine();
        play(engine, "e2", "e4");
        play(engine, "e7", "e5");
        play(engine, "g1", "f3");
        play(engine, "g8", "f6");

        Move castle = findMove(engine, "e1", "g1");
        assertNull(castle, "Cannot castle while bishop still on f1");
    }

    @Test
    void castle_afterKingMoved_notAllowed() throws Exception 
    {
        ChessEngine engine = new ChessEngine();
        play(engine, "e2", "e4");
        play(engine, "e7", "e5");
        play(engine, "g1", "f3");
        play(engine, "g8", "f6");
        play(engine, "f1", "c4");
        play(engine, "f8", "c5");
        play(engine, "e1", "e2");
        play(engine, "d7", "d6");
        play(engine, "e2", "e1");
        play(engine, "d6", "d5");

        Move castle = findMove(engine, "e1", "g1");
        assertNull(castle, "Cannot castle after king has moved, even if it returned");
    }

    @Test
    void castle_afterRookMoved_notAllowed() throws Exception 
    {
        ChessEngine engine = new ChessEngine();
        play(engine, "e2", "e4");
        play(engine, "e7", "e5");
        play(engine, "g1", "f3");
        play(engine, "g8", "f6");
        play(engine, "f1", "c4");
        play(engine, "f8", "c5");
        play(engine, "h1", "g1");
        play(engine, "d7", "d6");
        play(engine, "g1", "h1");
        play(engine, "d6", "d5");

        Move castle = findMove(engine, "e1", "g1");
        assertNull(castle, "Cannot kingside castle after h1 rook moved");
    }

    @Test
    void castle_whileInCheck_notAllowed() throws Exception 
    {
        // 1. e4 e5 2. Nf3 Nf6 3. Bc4 Bc5 4. d3 Ng4 5. Nc3 Bxf2+
        ChessEngine engine = new ChessEngine();
        play(engine, "e2", "e4");
        play(engine, "e7", "e5");
        play(engine, "g1", "f3");
        play(engine, "g8", "f6");
        play(engine, "f1", "c4");
        play(engine, "f8", "c5");
        play(engine, "d2", "d3");
        play(engine, "f6", "g4");
        play(engine, "b1", "c3");
        play(engine, "c5", "f2");

        assertTrue(engine.isInCheck(Color.WHITE), "White should be in check");

        Move castle = findMove(engine, "e1", "g1");
        assertNull(castle, "Cannot castle while in check even with clear path");
    }


    @Test
    void enPassant_availableAfterDoublePawnMove() throws Exception 
    {
        ChessEngine engine = new ChessEngine();
        play(engine, "e2", "e4");
        play(engine, "a7", "a6");
        play(engine, "e4", "e5");
        play(engine, "d7", "d5");

        Move ep = findMove(engine, "e5", "d6");
        assertNotNull(ep, "En passant should be available");
        assertTrue(ep.getIsEnpassant());
    }

    @Test
    void enPassant_notAvailable_oneMoveLater() throws Exception 
    {
        ChessEngine engine = new ChessEngine();
        play(engine, "e2", "e4");
        play(engine, "a7", "a6");
        play(engine, "e4", "e5");
        play(engine, "d7", "d5");
        play(engine, "a2", "a3");
        play(engine, "a6", "a5");

        Move ep = findMove(engine, "e5", "d6");
        assertNull(ep, "En passant should expire after one move");
    }

    @Test
    void enPassant_removesCapturedPawn() throws Exception 
    {
        ChessEngine engine = new ChessEngine();
        play(engine, "e2", "e4");
        play(engine, "a7", "a6");
        play(engine, "e4", "e5");
        play(engine, "d7", "d5");
        play(engine, "e5", "d6");
        assertInstanceOf(Pawn.class, engine.getBoard().getSquare("d6").getPiece());
        assertFalse(engine.getBoard().getSquare("d5").hasPiece(),
                "Captured black pawn should be removed from d5");
        assertFalse(engine.getBoard().getSquare("e5").hasPiece());
    }

    @Test
    void enPassant_notGeneratedTwice() throws Exception 
    {
        ChessEngine engine = new ChessEngine();
        play(engine, "e2", "e4");
        play(engine, "a7", "a6");
        play(engine, "e4", "e5");
        play(engine, "d7", "d5");

        int epCount = 0;
        for(Move m : engine.getAllLegalMoves()) 
        {
            if(m.getIsEnpassant()) 
            {
                epCount++;
            }
        }
        assertEquals(1, epCount, "There should be exactly one en passant move, not duplicated");
    }


    @Test
    void promotion_generates4Options() throws Exception 
    {
        ChessEngine engine = createWhitePawnOn7thRank();

        int promoCount = 0;
        boolean hasQueen = false, hasRook = false, hasBishop = false, hasKnight = false;
        for(Move m : engine.getAllLegalMoves()) 
        {
            if(m.getIsPawnPromotion()) 
            {
                promoCount++;
                Piece p = m.getPawnPromotionPiece();
                if (p instanceof Queen)  hasQueen = true;
                if (p instanceof Rook)   hasRook = true;
                if (p instanceof Bishop) hasBishop = true;
                if (p instanceof Knight) hasKnight = true;
            }
        }

        assertEquals(4, promoCount, "Should have 4 promotion options (Q, R, B, N)");
        assertTrue(hasQueen && hasRook && hasBishop && hasKnight,
                "All 4 piece types should be available");
    }

    @Test
    void promotion_queenAppearsOnBoard() throws Exception 
    {
        ChessEngine engine = createWhitePawnOn7thRank();
        Move promoteToQueen = findPromotion(engine, "a7", "a8", Queen.class);
        assertNotNull(promoteToQueen);

        engine.makeMove(promoteToQueen);

        assertInstanceOf(Queen.class, engine.getBoard().getSquare("a8").getPiece());
        assertEquals(Color.WHITE, engine.getBoard().getSquare("a8").getPiece().getColor());
    }

    @Test
    void promotion_knightAppearsOnBoard() throws Exception 
    {
        ChessEngine engine = createWhitePawnOn7thRank();
        Move promoteToKnight = findPromotion(engine, "a7", "a8", Knight.class);
        assertNotNull(promoteToKnight);

        engine.makeMove(promoteToKnight);

        assertInstanceOf(Knight.class, engine.getBoard().getSquare("a8").getPiece());
    }

    private ChessEngine createWhitePawnOn7thRank() throws Exception 
    {
        ChessEngine engine = new ChessEngine();
        engine.makeMove(findMove(engine, "a2", "a4"));
        engine.makeMove(findMove(engine, "b7", "b5"));
        engine.makeMove(findMove(engine, "a4", "b5"));
        engine.makeMove(findMove(engine, "b8", "c6"));
        engine.makeMove(findMove(engine, "b5", "b6"));
        engine.makeMove(findMove(engine, "a8", "b8"));
        engine.makeMove(findMove(engine, "b6", "a7"));
        engine.makeMove(findMove(engine, "b8", "b7"));
        return engine;
    }
}