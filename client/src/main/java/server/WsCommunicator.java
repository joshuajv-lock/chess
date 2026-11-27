package server;

import chess.ChessMove;
import com.google.gson.Gson;
import exception.ResponseException;
import jakarta.websocket.*;
import model.AuthData;
import model.GameData;
import websocket.messages.ErrorMessage;
import websocket.messages.LoadGameMessage;
import websocket.messages.NotificationMessage;
import websocket.messages.ServerMessage;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;

public class WsCommunicator extends Endpoint {
    Session session;
    ServerMessageObserver serverMessageObserver;

    public WsCommunicator(String url, ServerMessageObserver serverMessageObserver) throws ResponseException {

        try {
            url = url.replace("http", "ws");
            URI socketURI = new URI(url + "/ws");
            this.serverMessageObserver = serverMessageObserver;

            WebSocketContainer container = ContainerProvider.getWebSocketContainer();
            this.session = container.connectToServer(this, socketURI);

            // Set incoming message handler
            this.session.addMessageHandler(String.class, message -> {
                ServerMessage serverMessage = new Gson().fromJson(message, ServerMessage.class);

                ServerMessage.ServerMessageType serverMessageType = serverMessage.getServerMessageType();

                if (serverMessageType == ServerMessage.ServerMessageType.LOAD_GAME) {
                    LoadGameMessage loadGameMessage = new Gson().fromJson(message,LoadGameMessage.class);
                    serverMessageObserver.displayMessage(loadGameMessage);
                }

                if (serverMessageType == ServerMessage.ServerMessageType.NOTIFICATION) {
                    NotificationMessage notificationMessage = new Gson().fromJson(message,NotificationMessage.class);
                    serverMessageObserver.displayMessage(notificationMessage);
                }
                if(serverMessageType == ServerMessage.ServerMessageType.ERROR) {
                    ErrorMessage errorMessage = new Gson().fromJson(message,ErrorMessage.class);
                    serverMessageObserver.displayMessage(errorMessage);
                }


            });
        } catch (DeploymentException | IOException | URISyntaxException ex) {
            throw new ResponseException(ResponseException.Code.ServerError, ex.getMessage());
        }


    }

    @Override
    public void onOpen(Session session, EndpointConfig endpointConfig) {
    }

    public void sendConnectMessage(AuthData authData, GameData gameData){}

    public void sendMakeMoveMessage(AuthData authData, GameData gameData, ChessMove chessMove){}

    public void sendLeaveMessage(AuthData authData, GameData gameData){}

    public void sendResignMessage(AuthData authData, GameData gameData){}
}
