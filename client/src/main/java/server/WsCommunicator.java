package server;

import com.google.gson.Gson;
import exception.ResponseException;
import jakarta.websocket.*;
import websocket.commands.ConnectCommand;
import websocket.commands.LeaveCommand;
import websocket.commands.MakeMoveCommand;
import websocket.commands.ResignCommand;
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
            throw new ResponseException(500, ex.getMessage());
        }


    }

    @Override
    public void onOpen(Session session, EndpointConfig endpointConfig) {
    }

    @Override
    public void onClose(Session session, CloseReason closeReason) {
        System.out.println("Client websocket closed" + closeReason);
    }

    @Override
    public void onError(Session session, Throwable throwable) {
        System.out.println("Client websocket errored" + throwable.getMessage());
        throwable.printStackTrace();
    }

    public void sendConnectMessage(ConnectCommand connectCommand) throws ResponseException{
        String jsonCommand = new Gson().toJson(connectCommand);
        try {
            session.getBasicRemote().sendText(jsonCommand);
        } catch (IOException e) {
            throw new ResponseException(500,"could not send the connection command");
        }
    }

    public void sendMakeMoveMessage(MakeMoveCommand makeMoveCommand)throws ResponseException{
        String jsonCommand = new Gson().toJson(makeMoveCommand);
        try {
            session.getBasicRemote().sendText(jsonCommand);
        } catch (IOException e) {
            throw new ResponseException(500,"could not send the move");
        }
    }

    public void sendLeaveMessage(LeaveCommand leaveCommand)throws ResponseException{
        String jsonCommand = new Gson().toJson(leaveCommand);
        try {
            session.getBasicRemote().sendText(jsonCommand);
        } catch (IOException e) {
            throw new ResponseException(500,"could not send the leave command");
        }
    }

    public void sendResignMessage(ResignCommand resignCommand)throws ResponseException{
        String jsonCommand = new Gson().toJson(resignCommand);
        try {
            session.getBasicRemote().sendText(jsonCommand);
        } catch (IOException e) {
            throw new ResponseException(500,"could not send the resign command");
        }
    }
}
