package com.chessboard.chess_server.chess;

import com.chessboard.chess_server.chess.exceptions.InvalidSquareException;
import com.chessboard.chess_server.chess.exceptions.InvalidFenException;
import com.chessboard.chess_server.chess.pieces.Bishop;
import com.chessboard.chess_server.chess.pieces.Color;
import com.chessboard.chess_server.chess.pieces.King;
import com.chessboard.chess_server.chess.pieces.Knight;
import com.chessboard.chess_server.chess.pieces.Pawn;
import com.chessboard.chess_server.chess.pieces.Piece;
import com.chessboard.chess_server.chess.pieces.Queen;
import com.chessboard.chess_server.chess.pieces.Rook;

public class Fen {

    public void importFen(ChessEngine engine, String fen) throws Exception 
    {
        if(fen == null || fen.isBlank()) 
        {
            throw new InvalidFenException("FEN string is empty");
        }

        String[] parts = fen.trim().split("\\s+");
        if(parts.length < 4) 
        {
            throw new InvalidFenException("FEN must have at least 4 fields, got " + parts.length);
        }

        String boardPart = parts[0];
        String turnPart = parts[1];
        String castlingPart = parts[2];

        engine.getBoard().clearboard();

        loadBoard(engine.getBoard(), boardPart);

        Color turn;
        switch (turnPart) 
        {
            case "w": turn = Color.WHITE; break;
            case "b": turn = Color.BLACK; break;
            default: throw new InvalidFenException("Invalid turn field: '" + turnPart + "'");
        }
        engine.setCurrentTurn(turn);

        engine.clearMoveLog();

        applyCastlingRights(engine, castlingPart);

        applyEnPassantTarget(engine, parts[3]);
    }

     private void loadBoard(Board board, String boardPart) throws InvalidFenException, InvalidSquareException {
        String[] rows = boardPart.split("/");
        if(rows.length != 8) 
        {
            throw new InvalidFenException("Board section must have 8 ranks, got " + rows.length);
        }

        for(int row = 0; row < 8; row++) 
        {
            String rowStr = rows[row];
            int col = 0;

            for(int i = 0; i < rowStr.length(); i++) 
            {
                char ch = rowStr.charAt(i);

                if(Character.isDigit(ch)) 
                {
                    int empty = ch - '0';
                    if(empty < 1 || empty > 8) 
                    {
                        throw new InvalidFenException("Invalid empty-square count '" + ch + "' in rank " + (8 - row));
                    }
                    col += empty;
                    if(col > 8) 
                    {
                        throw new InvalidFenException("Rank " + (8 - row) + " extends beyond 8 files");
                    }
                } 
                else 
                {
                    if(col >= 8) 
                    {
                        throw new InvalidFenException("Too many squares in rank " + (8 - row));
                    }
                    Color color = Character.isUpperCase(ch) ? Color.WHITE : Color.BLACK;
                    Piece piece = createPiece(Character.toUpperCase(ch), color);
                    if(piece == null) 
                    {
                        throw new InvalidFenException("Unknown piece letter '" + ch + "' in rank " + (8 - row));
                    }
                    board.getSquare(row, col).setPiece(piece);
                    col++;
                }
            }

            if(col != 8) 
            {
                throw new InvalidFenException("Rank " + (8 - row) + " did not fill 8 files (got " + col + ")");
            }
        }
    }

    private Piece createPiece(char type, Color color)
    {
        switch (type) 
        {
            case 'P': return new Pawn(color);
            case 'N': return new Knight(color);
            case 'B': return new Bishop(color);
            case 'R': return new Rook(color);
            case 'Q': return new Queen(color);
            case 'K': return new King(color);
            default:  return null;
        }
    }

    private void applyCastlingRights(ChessEngine engine, String castlingPart) throws InvalidFenException {
        boolean kW = false, qW = false, kB = false, qB = false;

        if(!castlingPart.equals("-")) 
        {
            for(int i = 0; i < castlingPart.length(); i++) 
            {
                char ch = castlingPart.charAt(i);
                switch(ch) 
                {
                    case 'K': kW = true; break;
                    case 'Q': qW = true; break;
                    case 'k': kB = true; break;
                    case 'q': qB = true; break;
                    default:
                        throw new InvalidFenException("Invalid castling character: '" + ch + "'");
                }
            }
        }

        engine.setCastlingRights(kW, qW, kB, qB);
    }

    private void applyEnPassantTarget(ChessEngine engine, String epPart)
            throws InvalidFenException, InvalidSquareException 
    {

        if(epPart.equals("-")) 
        {
            engine.setEnPassantTarget(null);
            return;
        }

        if(epPart.length() != 2) 
        {
            throw new InvalidFenException("Invalid en passant target: '" + epPart + "'");
        }

        char file = epPart.charAt(0);
        char rank = epPart.charAt(1);
        if(file < 'a' || file > 'h' || (rank != '3' && rank != '6')) 
        {
            throw new InvalidFenException("Invalid en passant target: '" + epPart + "'");
        }

        int col = file - 'a';
        int row = '8' - rank;
        engine.setEnPassantTarget(engine.getBoard().getSquare(row, col));
    }


    public String exportFen(ChessEngine engine) throws InvalidSquareException 
    {
        StringBuilder fen = new StringBuilder();

        for(int row = 0; row < 8; row++)
        {
            int emptyCount = 0;
            for(int col = 0; col < 8; col++)
            {
                Square square = engine.getBoard().getSquare(row, col);
                if(square.hasPiece())
                {
                    if(emptyCount > 0) 
                    {
                        fen.append(emptyCount);
                        emptyCount = 0;
                    }
                    Piece piece = square.getPiece();
                    String letter = piece.getPieceLetter();
                    char pieceChar = letter.isEmpty() ? 'P' : letter.charAt(0);
                    if(piece.getColor() == Color.BLACK) 
                    {
                        pieceChar = Character.toLowerCase(pieceChar);
                    }
                    fen.append(pieceChar);
                } 
                else 
                {
                    emptyCount++;
                }
            }
            if(emptyCount > 0) 
            {
                fen.append(emptyCount);
            }
            if(row < 7) 
            {
                fen.append('/');
            }
        }

        fen.append(' ').append(engine.getCurrentTurn() == Color.WHITE ? 'w' : 'b');
        fen.append(' ').append(buildCastlingRights(engine));
        fen.append(' ').append(buildEnPassantTarget(engine));
        fen.append(" 0 1");

        return fen.toString();
    }

    private String buildCastlingRights(ChessEngine engine) 
    {
        StringBuilder castling = new StringBuilder();
        if(engine.canCastleKingside(Color.WHITE)) castling.append('K');
        if(engine.canCastleQueenside(Color.WHITE)) castling.append('Q');
        if(engine.canCastleKingside(Color.BLACK)) castling.append('k');
        if(engine.canCastleQueenside(Color.BLACK)) castling.append('q');
        return castling.length() == 0 ? "-" : castling.toString();
    }

    private String buildEnPassantTarget(ChessEngine engine) 
    {
        Square ep = engine.getEnPassantTarget();
        return ep == null ? "-" : ep.getAlgebraicNotation();
    }
}
