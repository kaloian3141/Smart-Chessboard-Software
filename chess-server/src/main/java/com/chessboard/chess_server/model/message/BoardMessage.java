package com.chessboard.chess_server.model.message;

import com.chessboard.chess_server.model.message.board.HelloMessage;
import com.chessboard.chess_server.model.message.board.PositionMessage;
import com.chessboard.chess_server.model.message.board.ScanRequestMessage;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

/**
 * Messages exchanged over /ws/board (ESP32 <-> server).
 *
 * Jackson picks the concrete type from the "type" field in the JSON.
 * Serializing a concrete type auto-adds "type": "<name>".
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = HelloMessage.class, name = "hello"),
        @JsonSubTypes.Type(value = PositionMessage.class, name = "position"),
        @JsonSubTypes.Type(value = ScanRequestMessage.class, name = "scan")
})
public interface BoardMessage {
}