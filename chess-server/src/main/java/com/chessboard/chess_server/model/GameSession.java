package com.chessboard.chess_server.model;

import com.chessboard.chess_server.chess.ChessEngine;
import com.chessboard.chess_server.chess.Move;
import com.chessboard.chess_server.chess.pieces.Color;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.web.socket.WebSocketSession;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantLock;

@Getter
@RequiredArgsConstructor
public class GameSession 
{

    private final String boardId;

    private String gameId = UUID.randomUUID().toString();
    private ChessEngine engine = new ChessEngine();

    @Setter 
    private GameMode mode = GameMode.MATCH;

    @Setter 
    private GameStatus status = GameStatus.WAITING_FOR_BOARD;

    // Training-specific
    @Setter 
    private Move expectedEngineMove;
    
    @Setter
    private Color humanColor;
    private int engineSkillLevel = 20;

    // Connections
    @Setter private WebSocketSession boardConnection;

    @Getter(AccessLevel.NONE)
    private final Set<WebSocketSession> clientConnections = new HashSet<>();

    
    private final ReentrantLock lock = new ReentrantLock();


    public void setEngineSkillLevel(int level) 
    {
        if(level < 0 || level > 20) 
        {
            throw new IllegalArgumentException("Skill level must be 0..20, got " + level);
        }
        this.engineSkillLevel = level;
    }

    public Set<WebSocketSession> getClientConnections() 
    {
        return Collections.unmodifiableSet(clientConnections);
    }

    public void addClient(WebSocketSession session)
    { 
        clientConnections.add(session); 
    }

    public void removeClient(WebSocketSession session)
    { 
        clientConnections.remove(session);
    }

    public void newGame(GameMode mode, Color humanColor) 
    {
        this.gameId = UUID.randomUUID().toString();
        this.mode = mode;
        this.humanColor = humanColor;
        this.expectedEngineMove = null;
        this.status = GameStatus.PLAYING;
        this.engine = new ChessEngine();
    }


    public boolean isGameActive() 
    {
        return status == GameStatus.PLAYING || status == GameStatus.PAUSED_WRONG_MOVE;
    }

    public boolean isAwaitingEngineMoveExecution() 
    {
        return mode == GameMode.TRAINING && expectedEngineMove != null;
    }
}