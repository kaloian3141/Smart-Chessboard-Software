package com.chessboard.chess_server.chess;

import com.chessboard.chess_server.chess.pieces.*;
import com.chessboard.chess_server.chess.exceptions.*;

import java.util.ArrayList;
import java.util.List;

public class ChessEngine {
    private Board board;
    private List<Move> moveLog;
    private Color currentTurn;
    private GameResult gameResult;

    private boolean castleKingsideWhite = true;
    private boolean castleQueensideWhite = true;
    private boolean castleKingsideBlack = true;
    private boolean castleQueensideBlack = true;
    private Square enPassantTarget = null;

    public ChessEngine() 
    {
        this.board = new Board();
        this.moveLog = new ArrayList<>();
        this.currentTurn = Color.WHITE;
        this.gameResult = new GameResult();
    }

    public Board getBoard() 
    {
        return this.board;
    }

    public List<Move> getMoveLog() 
    {
        return this.moveLog;
    }

    public Color getCurrentTurn() 
    {
        return this.currentTurn;
    }

    public boolean canCastleKingside(Color color) 
    {
        return color == Color.WHITE ? castleKingsideWhite : castleKingsideBlack;
    }

    public boolean canCastleQueenside(Color color)
    {
        return color == Color.WHITE ? castleQueensideWhite : castleQueensideBlack;
    }

    public Square getEnPassantTarget() 
    {
        return enPassantTarget;
    }

    public void setCastlingRights(boolean kW, boolean qW, boolean kB, boolean qB) 
    {
        this.castleKingsideWhite = kW;
        this.castleQueensideWhite = qW;
        this.castleKingsideBlack = kB;
        this.castleQueensideBlack = qB;
    }

    public void setEnPassantTarget(Square target) 
    {
        this.enPassantTarget = target;
    }

    public void setCurrentTurn(Color turn) 
    {
        this.currentTurn = turn;
    }

    public void clearMoveLog() 
    {
        this.moveLog.clear();
    }

    private void updateStateForMove(Move move) throws InvalidSquareException 
    {
        move.setPrevCastleKingsideWhite(castleKingsideWhite);
        move.setPrevCastleQueensideWhite(castleQueensideWhite);
        move.setPrevCastleKingsideBlack(castleKingsideBlack);
        move.setPrevCastleQueensideBlack(castleQueensideBlack);
        move.setPrevEnPassantTarget(enPassantTarget);

        Piece movedPiece = move.getPieceMoved();
        if(movedPiece instanceof King) 
        {
            if(movedPiece.getColor() == Color.WHITE)
            {
                castleKingsideWhite = false;
                castleQueensideWhite = false;
            } 
            else 
            {
                castleKingsideBlack = false;
                castleQueensideBlack = false;
            }
        }

        if(movedPiece instanceof Rook) 
        {
            int r = move.getStartSquare().getRow();
            int c = move.getStartSquare().getCol();
            if(r == 7 && c == 0) castleQueensideWhite = false;
            if(r == 7 && c == 7) castleKingsideWhite = false;
            if(r == 0 && c == 0) castleQueensideBlack = false;
            if(r == 0 && c == 7) castleKingsideBlack = false;
        }

        Piece captured = move.getPieceCaptured();
        if(captured instanceof Rook) 
        {
            int r = move.getEndSquare().getRow();
            int c = move.getEndSquare().getCol();
            if(r == 7 && c == 0) castleQueensideWhite = false;
            if(r == 7 && c == 7) castleKingsideWhite = false;
            if(r == 0 && c == 0) castleQueensideBlack = false;
            if(r == 0 && c == 7) castleKingsideBlack = false;
        }

        if(movedPiece instanceof Pawn
                && Math.abs(move.getStartSquare().getRow() - move.getEndSquare().getRow()) == 2) 
        {
            int epRow = (move.getStartSquare().getRow() + move.getEndSquare().getRow()) / 2;
            int epCol = move.getEndSquare().getCol();
            enPassantTarget = board.getSquare(epRow, epCol);
        } 
        else 
        {
            enPassantTarget = null;
        }
    }

    private void restoreStateFromMove(Move move) 
    {
        castleKingsideWhite = move.getPrevCastleKingsideWhite();
        castleQueensideWhite = move.getPrevCastleQueensideWhite();
        castleKingsideBlack = move.getPrevCastleKingsideBlack();
        castleQueensideBlack = move.getPrevCastleQueensideBlack();
        enPassantTarget = move.getPrevEnPassantTarget();
    }

    public void makeMove(Move move) throws InvalidMoveException, InvalidSquareException 
    {
        if(this.currentTurn != move.getPieceMoved().getColor()) 
        {
            throw new WrongTurnException(this.currentTurn, move.getPieceMoved().getColor());
        }

        updateStateForMove(move);

        Piece pieceMoved = move.getPieceMoved();
        Square start = move.getStartSquare();
        Square end = move.getEndSquare();
        end.setPiece(pieceMoved);
        start.removePiece();
        if(move.getIsEnpassant()) 
        {
            move.getEnPassantCapturingSquare().removePiece();
        }
        if(move.getIsPawnPromotion()) 
        {
            end.setPiece(move.getPawnPromotionPiece());
        }
        // Handle castling - move the rook as well
        if(move.getKingSideCastle()) 
        {
            int row = start.getRow();
            Square rookStart = this.board.getSquare(row, 7);
            Square rookEnd = this.board.getSquare(row, 5);
            Piece rook = rookStart.getPiece();
            rookEnd.setPiece(rook);
            rookStart.removePiece();
        }
        if(move.getQueenSideCastle()) 
        {
            int row = start.getRow();
            Square rookStart = this.board.getSquare(row, 0);
            Square rookEnd = this.board.getSquare(row, 3);
            Piece rook = rookStart.getPiece();
            rookEnd.setPiece(rook);
            rookStart.removePiece();
        }

        this.currentTurn = this.currentTurn == Color.WHITE ? Color.BLACK : Color.WHITE;
        this.moveLog.add(move);
    }

    // undo move by returning to the board last state and removing last move from movelog
    public void undoMove() throws GameStateException, InvalidSquareException 
    {
        if(this.moveLog.isEmpty()) 
        {
            throw new GameStateException("Cannot undo move from starting position");
        }
        Move lastMove = this.moveLog.remove(this.moveLog.size() - 1);
        Piece pieceMoved = lastMove.getPieceMoved();
        Piece pieceCaptured = lastMove.getPieceCaptured();
        Square start = lastMove.getStartSquare();
        Square end = lastMove.getEndSquare();
        if(lastMove.getIsEnpassant()) 
        {
            start.setPiece(pieceMoved);
            end.removePiece();
            lastMove.getEnPassantCapturingSquare().setPiece(pieceCaptured);
            restoreStateFromMove(lastMove);
            this.currentTurn = this.currentTurn == Color.WHITE ? Color.BLACK : Color.WHITE;
            return;
        }
        // Handle undoing castling
        if(lastMove.getKingSideCastle() || lastMove.getQueenSideCastle()) 
        {
            int row = start.getRow();
            start.setPiece(pieceMoved);
            end.removePiece();

            if(lastMove.getKingSideCastle()) 
            {
                Square rookEnd = this.board.getSquare(row, 5);
                Square rookStart = this.board.getSquare(row, 7);
                Piece rook = rookEnd.getPiece();
                rookStart.setPiece(rook);
                rookEnd.removePiece();
            } 
            else 
            {
                Square rookEnd = this.board.getSquare(row, 3);
                Square rookStart = this.board.getSquare(row, 0);
                Piece rook = rookEnd.getPiece();
                rookStart.setPiece(rook);
                rookEnd.removePiece();
            }

            restoreStateFromMove(lastMove);
            this.currentTurn = this.currentTurn == Color.WHITE ? Color.BLACK : Color.WHITE;
            return;
        }
        // pawn promotion is the same undo move as normal move
        start.setPiece(pieceMoved);
        end.setPiece(pieceCaptured);
        restoreStateFromMove(lastMove);
        this.currentTurn = this.currentTurn == Color.WHITE ? Color.BLACK : Color.WHITE;
    }

    public Square findKing(Color color) throws InvalidSquareException, GameStateException 
    {
        for(int row = 0; row < 8; row++) 
        {
            for(int col = 0; col < 8; col++) 
            {
                Square square = this.board.getSquare(row, col);
                if(square.hasPiece()) 
                {
                    Piece piece = square.getPiece();
                    if(piece.getType().equals("King") && piece.getColor() == color) 
                    {
                        return square;
                    }
                }
            }
        }
        throw new GameStateException("King not found for color: " + color);
    }

    // Check if a square is under attack by the specified color
    public boolean isSquareUnderAttack(int row, int col, Color byColor) throws InvalidSquareException {
        //Pawn attacks
        int pawnRow = byColor == Color.WHITE ? row + 1 : row - 1;
        if(pawnRow >= 0 && pawnRow < 8) 
        {
            for(int dCol : new int[]{-1, 1}) 
            {
                int c = col + dCol;
                if(c >= 0 && c < 8) 
                {
                    Piece p = board.getSquare(pawnRow, c).getPiece();
                    if(p instanceof Pawn && p.getColor() == byColor) return true;
                }
            }
        }

        //Knight attacks
        int[][] knightJumps = {
            {-2, -1}, {-2, 1}, {-1, -2}, {-1, 2},
            {1, -2}, {1, 2}, {2, -1}, {2, 1}
        };
        for(int[] jump : knightJumps) 
        {
            int r = row + jump[0];
            int c = col + jump[1];
            if(r >= 0 && r < 8 && c >= 0 && c < 8)
            {
                Piece p = board.getSquare(r, c).getPiece();
                if (p instanceof Knight && p.getColor() == byColor) return true;
            }
        }

        //Diagonal attacks (bishops and queens)
        int[][] diagonals = {{-1, -1}, {-1, 1}, {1, -1}, {1, 1}};
        for(int[] dir : diagonals) 
        {
            for(int i = 1; i < 8; i++) 
            {
                int r = row + dir[0] * i;
                int c = col + dir[1] * i;
                if(r < 0 || r >= 8 || c < 0 || c >= 8) break;
                Piece p = board.getSquare(r, c).getPiece();
                if(p != null) 
                {
                    if(p.getColor() == byColor && (p instanceof Bishop || p instanceof Queen)) 
                    {
                        return true;
                    }
                    break;
                }
            }
        }

        // Straight line attacks (rooks and queens)
        int[][] straights = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        for(int[] dir : straights) 
        {
            for(int i = 1; i < 8; i++) 
            {
                int r = row + dir[0] * i;
                int c = col + dir[1] * i;
                if(r < 0 || r >= 8 || c < 0 || c >= 8) break;
                Piece p = board.getSquare(r, c).getPiece();
                if(p != null) 
                {
                    if(p.getColor() == byColor && (p instanceof Rook || p instanceof Queen)) 
                    {
                        return true;
                    }
                    break;
                }
            }
        }
        //king attacks
        for(int dr = -1; dr <= 1; dr++) 
        {
            for(int dc = -1; dc <= 1; dc++) 
            {
                if(dr == 0 && dc == 0) continue;
                int r = row + dr;
                int c = col + dc;
                if(r >= 0 && r < 8 && c >= 0 && c < 8) 
                {
                    Piece p = board.getSquare(r, c).getPiece();
                    if (p instanceof King && p.getColor() == byColor) return true;
                }
            }
        }

        return false;
    }

    // Check if the king of the specified color is in check
    public boolean isInCheck(Color color) throws InvalidSquareException, GameStateException 
    {
        Square kingSquare = findKing(color);
        Color opponentColor = color == Color.WHITE ? Color.BLACK : Color.WHITE;
        return isSquareUnderAttack(kingSquare.getRow(), kingSquare.getCol(), opponentColor);
    }

    // filter those move if the put the king in check or not
    public List<Move> getAllLegalMoves() throws InvalidSquareException, GameStateException 
    {
        List<Move> possibleMoves = this.getAllPossibleMoves();
        List<Move> legalMoves = new ArrayList<>();

        for(Move move : possibleMoves) 
        {
            // Special handling for castling - check that king doesn't castle through check
            if(move.getKingSideCastle() || move.getQueenSideCastle()) 
            {
                Color kingColor = move.getPieceMoved().getColor();
                Color opponentColor = kingColor == Color.WHITE ? Color.BLACK : Color.WHITE;
                int row = move.getStartSquare().getRow();
                int startCol = move.getStartSquare().getCol();

                // King cannot castle out of check
                if(isInCheck(kingColor)) 
                {
                    continue;
                }

                // Check intermediate square(s)
                boolean passesThroughCheck = false;
                if(move.getKingSideCastle()) 
                {
                    if(isSquareUnderAttack(row, startCol + 1, opponentColor)) 
                    {
                        passesThroughCheck = true;
                    }
                } 
                else 
                {
                    if(isSquareUnderAttack(row, startCol - 1, opponentColor)) 
                    {
                        passesThroughCheck = true;
                    }
                }

                if(passesThroughCheck) 
                {
                    continue;
                }
            }
            try
            {
                makeMoveTesting(move);

                if(!isInCheck(move.getPieceMoved().getColor())) 
                {
                    legalMoves.add(move);
                }

                undoMoveTesting();
            } 
            catch(Exception e) 
            {
                try 
                {
                    if(!this.moveLog.isEmpty()) 
                    {
                        undoMoveTesting();
                    }
                } 
                catch(Exception undoError) 
                {
                    // Ignore undo errors
                }
            }
        }

        return legalMoves;
    }

    // Make a move for testing purposes (doesn't switch turns)
    private void makeMoveTesting(Move move) throws InvalidSquareException 
    {
        updateStateForMove(move);

        Piece pieceMoved = move.getPieceMoved();
        Square start = move.getStartSquare();
        Square end = move.getEndSquare();
        end.setPiece(pieceMoved);
        start.removePiece();

        if(move.getIsEnpassant()) 
        {
            move.getEnPassantCapturingSquare().removePiece();
        }
        if(move.getIsPawnPromotion()) 
        {
            end.setPiece(move.getPawnPromotionPiece());
        }
        if(move.getKingSideCastle()) 
        {
            int row = start.getRow();
            Square rookStart = this.board.getSquare(row, 7);
            Square rookEnd = this.board.getSquare(row, 5);
            Piece rook = rookStart.getPiece();
            rookEnd.setPiece(rook);
            rookStart.removePiece();
        }
        if(move.getQueenSideCastle()) 
        {
            int row = start.getRow();
            Square rookStart = this.board.getSquare(row, 0);
            Square rookEnd = this.board.getSquare(row, 3);
            Piece rook = rookStart.getPiece();
            rookEnd.setPiece(rook);
            rookStart.removePiece();
        }

        this.moveLog.add(move);
    }

    // Undo a move for testing purposes (doesn't switch turns)
    private void undoMoveTesting() throws InvalidSquareException 
    {
        if(this.moveLog.isEmpty())
        {
            return;
        }

        Move lastMove = this.moveLog.remove(this.moveLog.size() - 1);
        Piece pieceMoved = lastMove.getPieceMoved();
        Piece pieceCaptured = lastMove.getPieceCaptured();
        Square start = lastMove.getStartSquare();
        Square end = lastMove.getEndSquare();

        if(lastMove.getIsEnpassant()) 
        {
            start.setPiece(pieceMoved);
            end.removePiece();
            lastMove.getEnPassantCapturingSquare().setPiece(pieceCaptured);
            restoreStateFromMove(lastMove);
            return;
        }

        if(lastMove.getKingSideCastle() || lastMove.getQueenSideCastle())
        {
            int row = start.getRow();
            start.setPiece(pieceMoved);
            end.removePiece();

            if(lastMove.getKingSideCastle())
            {
                Square rookEnd = this.board.getSquare(row, 5);
                Square rookStart = this.board.getSquare(row, 7);
                Piece rook = rookEnd.getPiece();
                rookStart.setPiece(rook);
                rookEnd.removePiece();
            } 
            else
            {
                Square rookEnd = this.board.getSquare(row, 3);
                Square rookStart = this.board.getSquare(row, 0);
                Piece rook = rookEnd.getPiece();
                rookStart.setPiece(rook);
                rookEnd.removePiece();
            }
            restoreStateFromMove(lastMove);
            return;
        }

        start.setPiece(pieceMoved);
        end.setPiece(pieceCaptured);
        restoreStateFromMove(lastMove);
    }

    // Check if the current player is in checkmate
    public boolean isCheckmate() throws InvalidSquareException, GameStateException 
    {
        return getAllLegalMoves().isEmpty() && isInCheck(this.currentTurn);
    }

    // Check if the game is a stalemate
    public boolean isStalemate() throws InvalidSquareException, GameStateException 
    {
        return getAllLegalMoves().isEmpty() && !isInCheck(this.currentTurn);
    }

    // getting all moves that follow the basic rules of chess (how every piece moves) + pawn promotion + en passant
    public List<Move> getAllPossibleMoves() throws InvalidSquareException 
    {
        List<Move> possibleMoves = new ArrayList<>();
        for(int row = 0; row < 8; row++) 
        {
            for(int col = 0; col < 8; col++) 
            {
                Square currentSquare = this.board.getSquare(row, col);
                Piece currentPiece = currentSquare.getPiece();
                if(currentPiece == null) continue;
                if(currentPiece.getColor() != this.currentTurn) continue;

                if(currentPiece instanceof Pawn)  
                { 
                    getPawnMoves(currentSquare, this.board, possibleMoves);
                }
                else if(currentPiece instanceof Rook)   
                { 
                    getRookMoves(currentSquare, this.board, possibleMoves);
                }
                else if(currentPiece instanceof Bishop) 
                { 
                    getBishopMoves(currentSquare, this.board, possibleMoves);
                }
                else if(currentPiece instanceof Queen)
                { 
                    getQueenMoves(currentSquare, this.board, possibleMoves);
                }
                else if (currentPiece instanceof Knight) 
                { 
                    getKnightMoves(currentSquare, this.board, possibleMoves);
                }
                else if (currentPiece instanceof King)   
                { 
                    getKingMoves(currentSquare, this.board, possibleMoves);
                }
            }
        }
        return possibleMoves;
    }

    public void getPawnMoves(Square startSquare, Board board, List<Move> possibleMoves) throws InvalidSquareException 
    {
        Pawn pawn = (Pawn) startSquare.getPiece();
        List<int[]> possiblePawnMoves = pawn.getPossibleMoves(startSquare.getRow(), startSquare.getCol());

        for(int[] move : possiblePawnMoves) 
        {
            int newRow = move[0];
            int newCol = move[1];

            Square targetSquare = board.getSquare(newRow, newCol);
            Piece targetPiece = targetSquare.getPiece();

            boolean sameColumn = (newCol == startSquare.getCol());
            boolean diagonalMove = Math.abs(newCol - startSquare.getCol()) == 1;
            boolean moveAdded = false;
            if(sameColumn) 
            {
                if(targetPiece != null) continue;
                if(Math.abs(newRow - startSquare.getRow()) == 2)
                {
                    int midRow = (newRow + startSquare.getRow()) / 2;
                    if(board.getSquare(midRow, newCol).getPiece() != null) continue;
                }
                possibleMoves.add(new Move(startSquare, targetSquare));
                moveAdded = true;
            }

            if(diagonalMove)
            {
                // Regular capture (en passant handled separately below)
                if(targetPiece == null) continue;
                if(targetPiece.getColor() != pawn.getColor()) 
                {
                    possibleMoves.add(new Move(startSquare, targetSquare));
                    moveAdded = true;
                }
            }
            if(moveAdded)
            {
                Move last = possibleMoves.get(possibleMoves.size() - 1);
                int moveRow = last.getEndSquare().getRow();
                if(moveRow == 0 || moveRow == 7) 
                {
                    last.setPawnPromotion();
                    last.setPawnPromotionPiece(new Queen(last.getPieceMoved().getColor()));
                    Move pawnToRook = new Move(last);
                    pawnToRook.setPawnPromotionPiece(new Rook(last.getPieceMoved().getColor()));
                    Move pawnToBishop = new Move(last);
                    pawnToBishop.setPawnPromotionPiece(new Bishop(last.getPieceMoved().getColor()));
                    Move pawnToKnight = new Move(last);
                    pawnToKnight.setPawnPromotionPiece(new Knight(last.getPieceMoved().getColor()));
                    possibleMoves.add(pawnToRook);
                    possibleMoves.add(pawnToBishop);
                    possibleMoves.add(pawnToKnight);
                }
            }
        }

        // En passant — uses the engine's enPassantTarget flag directly
        if(enPassantTarget != null) 
        {
            int epRow = enPassantTarget.getRow();
            int epCol = enPassantTarget.getCol();
            int direction = pawn.getColor() == Color.WHITE ? -1 : 1;
            int captureFromRow = epRow - direction;

            if(startSquare.getRow() == captureFromRow
                    && Math.abs(startSquare.getCol() - epCol) == 1) 
            {

                Square capturedPawnSquare = board.getSquare(captureFromRow, epCol);
                Piece capturedPiece = capturedPawnSquare.getPiece();

                if(capturedPiece instanceof Pawn && capturedPiece.getColor() != pawn.getColor()) 
                {
                    Move enPassantMove = new Move(startSquare, enPassantTarget);
                    enPassantMove.setEnpassant();
                    enPassantMove.setPieceCaptured(capturedPiece);
                    enPassantMove.setEnPassantCapturingSquare(capturedPawnSquare);
                    possibleMoves.add(enPassantMove);
                }
            }
        }
    }

    public void getRookMoves(Square startSquare, Board board, List<Move> possibleMoves) throws InvalidSquareException 
   {
        Rook rook = (Rook) startSquare.getPiece();
        List<int[]> possibleRookMoves = rook.getPossibleMoves(startSquare.getRow(), startSquare.getCol());
        boolean directionBlocked = false;
        int[] lastDirection = {1000, 1000};
        for(int[] move : possibleRookMoves) 
        {
            int newRow = move[0];
            int newCol = move[1];
            int dRow = move[2];
            int dCol = move[3];
            if(lastDirection[0] != dRow || lastDirection[1] != dCol) 
            {
                directionBlocked = false;
                lastDirection[0] = dRow;
                lastDirection[1] = dCol;
            }
            if(directionBlocked) continue;
            Square targetSquare = board.getSquare(newRow, newCol);
            Piece targetPiece = targetSquare.getPiece();
            if(targetPiece == null) 
            {
                possibleMoves.add(new Move(startSquare, targetSquare));
            } 
            else 
            {
                if(targetPiece.getColor() != rook.getColor()) 
                {
                    possibleMoves.add(new Move(startSquare, targetSquare));
                }
                directionBlocked = true;
            }
        }
    }

    public void getQueenMoves(Square startSquare, Board board, List<Move> possibleMoves) throws InvalidSquareException 
    {
        Queen queen = (Queen) startSquare.getPiece();
        List<int[]> possibleQueenMoves = queen.getPossibleMoves(startSquare.getRow(), startSquare.getCol());
        boolean directionBlocked = false;
        int[] lastDirection = {1000, 1000};
        for(int[] move : possibleQueenMoves) 
        {
            int newRow = move[0];
            int newCol = move[1];
            int dRow = move[2];
            int dCol = move[3];
            if(lastDirection[0] != dRow || lastDirection[1] != dCol) 
            {
                directionBlocked = false;
                lastDirection[0] = dRow;
                lastDirection[1] = dCol;
            }
            if(directionBlocked) continue;
            Square targetSquare = board.getSquare(newRow, newCol);
            Piece targetPiece = targetSquare.getPiece();
            if(targetPiece == null) 
            {
                possibleMoves.add(new Move(startSquare, targetSquare));
            }
            else
            {
                if(targetPiece.getColor() != queen.getColor()) 
                {
                    possibleMoves.add(new Move(startSquare, targetSquare));
                }
                directionBlocked = true;
            }
        }
    }

    public void getBishopMoves(Square startSquare, Board board, List<Move> possibleMoves) throws InvalidSquareException 
    {
        Bishop bishop = (Bishop) startSquare.getPiece();
        List<int[]> possibleBishopMoves = bishop.getPossibleMoves(startSquare.getRow(), startSquare.getCol());
        boolean directionBlocked = false;
        int[] lastDirection = {1000, 1000};
        for(int[] move : possibleBishopMoves) 
        {
            int newRow = move[0];
            int newCol = move[1];
            int dRow = move[2];
            int dCol = move[3];
            if(lastDirection[0] != dRow || lastDirection[1] != dCol) 
            {
                directionBlocked = false;
                lastDirection[0] = dRow;
                lastDirection[1] = dCol;
            }
            if(directionBlocked) continue;
            Square targetSquare = board.getSquare(newRow, newCol);
            Piece targetPiece = targetSquare.getPiece();
            if(targetPiece == null) 
            {
                possibleMoves.add(new Move(startSquare, targetSquare));
            } 
            else 
            {
                if(targetPiece.getColor() != bishop.getColor()) 
                {
                    possibleMoves.add(new Move(startSquare, targetSquare));
                }
                directionBlocked = true;
            }
        }
    }

    public void getKnightMoves(Square startSquare, Board board, List<Move> possibleMoves) throws InvalidSquareException 
    {
        Knight knight = (Knight) startSquare.getPiece();
        List<int[]> possibleKnightMoves = knight.getPossibleMoves(startSquare.getRow(), startSquare.getCol());
        for(int[] move : possibleKnightMoves) 
        {
            int newRow = move[0];
            int newCol = move[1];
            Square targetSquare = board.getSquare(newRow, newCol);
            Piece targetPiece = targetSquare.getPiece();
            if(targetPiece == null) 
            {
                possibleMoves.add(new Move(startSquare, targetSquare));
            } 
            else 
            {
                if(targetPiece.getColor() != knight.getColor()) 
                {
                    possibleMoves.add(new Move(startSquare, targetSquare));
                }
            }
        }
    }

    public void getKingMoves(Square startSquare, Board board, List<Move> possibleMoves) throws InvalidSquareException 
    {
        King king = (King) startSquare.getPiece();
        List<int[]> possibleKingMoves = king.getPossibleMoves(startSquare.getRow(), startSquare.getCol());
        for(int[] move : possibleKingMoves) 
        {
            int newRow = move[0];
            int newCol = move[1];
            Square targetSquare = board.getSquare(newRow, newCol);
            Piece targetPiece = targetSquare.getPiece();
            if(targetPiece == null) 
            {
                possibleMoves.add(new Move(startSquare, targetSquare));
            } 
            else 
            {
                if(targetPiece.getColor() != king.getColor()) 
                {
                    possibleMoves.add(new Move(startSquare, targetSquare));
                }
            }
        }

        // Castling — now uses engine flags (no more king.hasMoved() / rook.hasMoved())
        int kingRow = startSquare.getRow();
        int kingCol = startSquare.getCol();

        if(canCastleKingside(king.getColor())) 
        {
            boolean pathClear = true;
            for(int col = kingCol + 1; col < 7; col++) 
            {
                if(board.getSquare(kingRow, col).hasPiece()) 
                {
                    pathClear = false;
                    break;
                }
            }
            if(pathClear) 
            {
                Square targetSquare = board.getSquare(kingRow, kingCol + 2);
                Move castleMove = new Move(startSquare, targetSquare);
                castleMove.setKingSideCastle(true);
                possibleMoves.add(castleMove);
            }
        }

        if(canCastleQueenside(king.getColor())) 
        {
            boolean pathClear = true;
            for(int col = 1; col < kingCol; col++) 
            {
                if(board.getSquare(kingRow, col).hasPiece())
                {
                    pathClear = false;
                    break;
                }
            }
            if(pathClear) 
            {
                Square targetSquare = board.getSquare(kingRow, kingCol - 2);
                Move castleMove = new Move(startSquare, targetSquare);
                castleMove.setQueenSideCastle(true);
                possibleMoves.add(castleMove);
            }
        }
    }

    public void resign() 
    {
        GameResult.ResultType resultType = this.currentTurn == Color.WHITE
                ? GameResult.ResultType.BLACK_RESIGNED
                : GameResult.ResultType.WHITE_RESIGNED;

        this.gameResult.setResult(resultType, this.currentTurn + " resigned");
    }


    public Move parseUci(String uci) throws InvalidSquareException, GameStateException 
    {
        if(uci == null || uci.length() < 4) return null;

        Square start = board.getSquare(uci.substring(0, 2));
        Square end = board.getSquare(uci.substring(2, 4));
        if(start.getPiece() == null) return null;

        Move candidate = new Move(start, end);

        if(uci.length() >= 5) 
        {
            Piece promoPiece = createPromotionPiece(uci.charAt(4), start.getPiece().getColor());
            if (promoPiece == null) return null;
            candidate.setPawnPromotion();
            candidate.setPawnPromotionPiece(promoPiece);
        }

        for(Move legal : getAllLegalMoves()) 
        {
            if(candidate.areTwoMovesEqual(legal)) return legal;
        }
        return null;
    }

    private Piece createPromotionPiece(char letter, Color color) 
    {
        switch(Character.toLowerCase(letter)) 
        {
            case 'q': return new Queen(color);
            case 'r': return new Rook(color);
            case 'b': return new Bishop(color);
            case 'n': return new Knight(color);
            default:  return null;
        }
    }
}