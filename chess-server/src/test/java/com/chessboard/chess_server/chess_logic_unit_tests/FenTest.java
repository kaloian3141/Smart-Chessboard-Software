package com.chessboard.chess_server.chess_logic_unit_tests;

import com.chessboard.chess_server.chess.ChessEngine;
import com.chessboard.chess_server.chess.Fen;
import com.chessboard.chess_server.chess.Move;
import com.chessboard.chess_server.chess.Square;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FenTest {
    private Fen fen = new Fen();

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
    void startingPosition_fenIsStandard() throws Exception 
    {
        ChessEngine engine = new ChessEngine();
        String fenString = fen.exportFen(engine);
        assertEquals(
                "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1",
                fenString
        );
    }

    @Test
    void fenAfter_e4_hasEnPassantTarget() throws Exception 
    {
        ChessEngine engine = new ChessEngine();
        play(engine, "e2", "e4");
        assertEquals(
                "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1",
                fen.exportFen(engine)
        );
    }

    @Test
    void fenAfter_Nf3_hasNoEnPassant() throws Exception 
    {
        ChessEngine engine = new ChessEngine();
        play(engine, "g1", "f3");
        assertEquals(
                "rnbqkbnr/pppppppp/8/8/8/5N2/PPPPPPPP/RNBQKB1R b KQkq - 0 1",
                fen.exportFen(engine)
        );
    }

    @Test
    void fenAfter_e4_e5_blackToMove_whiteJustMoved() throws Exception 
    {
        ChessEngine engine = new ChessEngine();
        play(engine, "e2", "e4");
        play(engine, "e7", "e5");
        assertEquals(
                "rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR w KQkq e6 0 1",
                fen.exportFen(engine)
        );
    }

    @Test
    void fenAfter_whiteKingMoved_losesAllWhiteCastlingRights() throws Exception 
    {
        ChessEngine engine = new ChessEngine();
        play(engine, "e2", "e4");
        play(engine, "e7", "e5");
        play(engine, "e1", "e2");
        play(engine, "a7", "a6");

        String fenString = fen.exportFen(engine);
        String[] parts = fenString.split(" ");
        assertEquals("kq", parts[2], "White loses both castling rights after king moves");
    }

    @Test
    void fenAfter_h1RookMoved_losesWhiteKingsideOnly() throws Exception 
    {
        ChessEngine engine = new ChessEngine();
        play(engine, "h2", "h4");
        play(engine, "a7", "a6");
        play(engine, "h1", "h3");
        play(engine, "a6", "a5");

        String fenString = fen.exportFen(engine);
        String[] parts = fenString.split(" ");
        assertEquals("Qkq", parts[2], "White loses kingside only when h1 rook moves");
    }

    @Test
    void fenAfter_a1RookMoved_losesWhiteQueensideOnly() throws Exception 
    {
        ChessEngine engine = new ChessEngine();
        play(engine, "a2", "a4");
        play(engine, "h7", "h6");
        play(engine, "a1", "a3");
        play(engine, "h6", "h5");

        String fenString = fen.exportFen(engine);
        String[] parts = fenString.split(" ");
        assertEquals("Kkq", parts[2], "White loses queenside only when a1 rook moves");
    }

    @Test
    void fenHasSixSpaceSeparatedFields() throws Exception 
    {
        ChessEngine engine = new ChessEngine();
        play(engine, "e2", "e4");
        play(engine, "c7", "c5");

        String fenString = fen.exportFen(engine);
        String[] parts = fenString.split(" ");
        assertEquals(6, parts.length, "FEN must have 6 space-separated fields");
    }

    @Test
    void fenAllPieceLetters_correctMapping() throws Exception
     {
        ChessEngine engine = new ChessEngine();
        String fenString = fen.exportFen(engine);
        String boardPart = fenString.split(" ")[0];

        assertTrue(boardPart.startsWith("rnbqkbnr"),
                "Knight must be 'n' (not 'k' which would conflict with king)");
        assertTrue(boardPart.endsWith("RNBQKBNR"),
                "White back rank uses uppercase letters, knight is 'N'");
    }


    @Test
    void importThenExport_withEnPassantTarget_isRoundTrip() throws Exception 
    {
        String original = "rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR w KQkq e6 0 1";
        ChessEngine engine = new ChessEngine();
        fen.importFen(engine, original);
        assertEquals(original, fen.exportFen(engine));
    }

    @Test
    void importThenExport_startingPosition_isRoundTrip() throws Exception 
    {
        String original = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";
        ChessEngine engine = new ChessEngine();
        fen.importFen(engine, original);
        assertEquals(original, fen.exportFen(engine));
    }

    @Test
    void importThenExport_noCastlingRights_isRoundTrip() throws Exception 
    {
        String original = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w - - 0 1";
        ChessEngine engine = new ChessEngine();
        fen.importFen(engine, original);
        assertEquals(original, fen.exportFen(engine));
    }
}