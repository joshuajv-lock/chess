package server;

import websocket.messages.ServerMessage;

public interface ServerMessageObserver {
    void displayMessage(ServerMessage serverMessage);
}
