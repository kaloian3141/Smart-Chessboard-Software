package com.chessboard.chess_server.chess_logic_unit_tests;

import com.chessboard.chess_server.chess.ChessEngine;
import com.chessboard.chess_server.chess.Move;
import com.chessboard.chess_server.chess.Square;
import com.chessboard.chess_server.chess.pieces.*;
import com.chessboard.chess_server.chess.exceptions.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ChessEngineTest {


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

    private void play(ChessEngine engine, String from, String to) throws Exception 
    {
        Move m = findMove(engine, from, to);
        assertNotNull(m, "Expected legal move " + from + " -> " + to);
        engine.makeMove(m);
    }


    @Test
    void startingPosition_whiteToMove() 
    {
        ChessEngine engine = new ChessEngine();
        assertEquals(Color.WHITE, engine.getCurrentTurn());
    }

    @Test
    void startingPosition_has20LegalMoves() throws Exception 
    {
        ChessEngine engine = new ChessEngine();
        List<Move> moves = engine.getAllLegalMoves();
        assertEquals(20, moves.size());
    }

    @Test
    void startingPosition_whiteKingOnE1() throws Exception 
    {
        ChessEngine engine = new ChessEngine();
        Square kingSquare = engine.findKing(Color.WHITE);
        assertEquals("e1", kingSquare.getAlgebraicNotation());
    }

    @Test
    void startingPosition_blackKingOnE8() throws Exception 
    {
        ChessEngine engine = new ChessEngine();
        Square kingSquare = engine.findKing(Color.BLACK);
        assertEquals("e8", kingSquare.getAlgebraicNotation());
    }


    @Test
    void makeMove_switchesTurn() throws Exception 
    {
        ChessEngine engine = new ChessEngine();
        play(engine, "e2", "e4");
        assertEquals(Color.BLACK, engine.getCurrentTurn());
    }

    @Test
    void makeMove_movesPieceAndEmptiesStart() throws Exception 
    {
        ChessEngine engine = new ChessEngine();
        play(engine, "e2", "e4");
        assertFalse(engine.getBoard().getSquare("e2").hasPiece());
        assertTrue(engine.getBoard().getSquare("e4").hasPiece());
        assertInstanceOf(Pawn.class, engine.getBoard().getSquare("e4").getPiece());
    }

    @Test
    void makeMove_wrongColor_throws() throws Exception 
    {
        ChessEngine engine = new ChessEngine();
        Square e7 = engine.getBoard().getSquare("e7");
        Square e5 = engine.getBoard().getSquare("e5");
        Move illegal = new Move(e7, e5);
        assertThrows(WrongTurnException.class, () -> engine.makeMove(illegal));
    }

    @Test
    void undoMove_restoresPosition() throws Exception 
    {
        ChessEngine engine = new ChessEngine();
        Piece pawn = engine.getBoard().getSquare("e2").getPiece();
        play(engine, "e2", "e4");

        engine.undoMove();

        assertSame(pawn, engine.getBoard().getSquare("e2").getPiece());
        assertFalse(engine.getBoard().getSquare("e4").hasPiece());
        assertEquals(Color.WHITE, engine.getCurrentTurn());
    }

    @Test
    void undoMove_fromStartingPosition_throws() 
    {
        ChessEngine engine = new ChessEngine();
        assertThrows(GameStateException.class, engine::undoMove);
    }

    @Test
    void undoMove_restoresCapturedPiece() throws Exception 
    {
        ChessEngine engine = new ChessEngine();
        play(engine, "e2", "e4");
        play(engine, "d7", "d5");
        Piece capturedPawn = engine.getBoard().getSquare("d5").getPiece();

        play(engine, "e4", "d5");
        assertFalse(engine.getBoard().getSquare("e4").hasPiece());

        engine.undoMove();

        assertSame(capturedPawn, engine.getBoard().getSquare("d5").getPiece());
        assertTrue(engine.getBoard().getSquare("e4").hasPiece());
    }


    @Test
    void foolsMate_isCheckmate() throws Exception 
    {
        // 1. f3 e5 2. g4 Qh4#
        ChessEngine engine = new ChessEngine();
        play(engine, "f2", "f3");
        play(engine, "e7", "e5");
        play(engine, "g2", "g4");
        play(engine, "d8", "h4");

        assertTrue(engine.isCheckmate(), "Should be checkmate after fool's mate");
        assertTrue(engine.isInCheck(Color.WHITE));
    }

    @Test
    void notCheckmate_atStart() throws Exception 
    {
        ChessEngine engine = new ChessEngine();
        assertFalse(engine.isCheckmate());
        assertFalse(engine.isStalemate());
        assertFalse(engine.isInCheck(Color.WHITE));
        assertFalse(engine.isInCheck(Color.BLACK));
    }

    @Test
    void pinnedPiece_cannotMove_exposingKing() throws Exception 
    {
        // 1. e4 e5 2. Nf3 Nc6 3. Bb5 d6
        ChessEngine engine = new ChessEngine();
        play(engine, "e2", "e4");
        play(engine, "e7", "e5");
        play(engine, "g1", "f3");
        play(engine, "b8", "c6");
        play(engine, "f1", "b5");
        play(engine, "d7", "d6");      
        play(engine, "a2", "a3");

        Square c6 = engine.getBoard().getSquare("c6");
        boolean knightHasMove = false;
        for(Move m : engine.getAllLegalMoves()) 
        {
            if(m.getStartSquare() == c6) 
            {
                knightHasMove = true;
                break;
            }
        }
        assertFalse(knightHasMove, "Pinned knight should have no legal moves");
    }

    @Test
    void inCheck_mustEscape() throws Exception 
    {
        ChessEngine engine = new ChessEngine();
        play(engine, "e2", "e4");
        play(engine, "e7", "e5");
        play(engine, "d1", "h5");
        assertFalse(engine.isInCheck(Color.BLACK));

        play(engine, "b8", "c6");
        play(engine, "h5", "f7");

        assertTrue(engine.isInCheck(Color.BLACK),
                "Black should be in check after Qxf7+");
    }


    @Test
    void toUci_normalMove() throws Exception 
    {
        ChessEngine e = new ChessEngine();
        Move m = e.parseUci("e2e4");
        assertEquals("e2e4", m.toUci());
    }

    @Test
    void toUci_castling() throws Exception 
    {
        ChessEngine e = new ChessEngine();
        play(e, "e2", "e4");
        play(e, "b8", "c6");
        play(e, "f1", "c4");
        play(e, "c6", "b8");
        play(e, "g1", "f3");
        play(e, "b8", "c6");
        Move castle = e.parseUci("e1g1");
        assertEquals("e1g1", castle.toUci());
    }

    @Test
    void parseUci_roundTrip() throws Exception 
    {
        ChessEngine e = new ChessEngine();
        Move m1 = e.parseUci("g1f3");
        e.makeMove(m1);
        assertEquals(Color.BLACK, e.getCurrentTurn());
    }

    @Test
    void parseUci_invalid_returnsNull() throws Exception 
    {
        ChessEngine e = new ChessEngine();
        assertNull(e.parseUci("e2e5"));
        assertNull(e.parseUci("xx"));
    }
}
