package com.chessboard.chess_server.model.message;

import com.chessboard.chess_server.model.message.client.*;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

/**
 * Messages exchanged over /ws/client (browser <-> server).
 * Covers both inbound (from clients) and outbound (broadcast to clients).
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
@JsonSubTypes({
        // Inbound: client -> server
        @JsonSubTypes.Type(value = JoinRoomMessage.class, name = "joinRoom"),
        @JsonSubTypes.Type(value = StartGameMessage.class, name = "startGame"),
        @JsonSubTypes.Type(value = TurnEndMessage.class, name = "turnEnd"),

        // Outbound: server -> clients
        @JsonSubTypes.Type(value = StateUpdateMessage.class, name = "stateUpdate"),
        @JsonSubTypes.Type(value = AnalysisMessage.class, name = "analysis"),
        @JsonSubTypes.Type(value = EngineMovePendingMessage.class, name = "engineMovePending"),
        @JsonSubTypes.Type(value = WarningMessage.class, name = "warning"),
        @JsonSubTypes.Type(value = GameOverMessage.class, name = "gameOver")
})
public interface ClientMessage {
}