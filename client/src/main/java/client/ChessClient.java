package client;
import chess.ChessGame;
import chess.ChessMove;
import chess.ChessPiece;
import chess.ChessPosition;
import client.requests.*;
import client.results.*;
import exception.ResponseException;
import model.AuthData;
import model.GameData;
import server.ServerFacade;
import server.ServerMessageObserver;
import server.WsCommunicator;
import ui.DrawTheBoard;
import websocket.commands.*;
import websocket.messages.ErrorMessage;
import websocket.messages.LoadGameMessage;
import websocket.messages.NotificationMessage;
import websocket.messages.ServerMessage;

import java.net.http.WebSocket;
import java.util.*;

public class ChessClient implements ServerMessageObserver {

    ServerFacade server = new ServerFacade("http://localhost:8080");
    Scanner scanner = new Scanner(System.in);
    //read in with the scannerloop
    public void run(){

        String authToken = null;
        ArrayList<ListGameSingleResult> givenList = new ArrayList<>();
        while (true) {
            System.out.print(">>> ");
            String clientInput = scanner.nextLine();
            try {
                if (clientInput.equals("register")) {
                    System.out.println("Please provide: username, password, email separated by spaces");
                    String registerInput = scanner.nextLine();
                    String[] params = registerInput.split(" ");
                    RegisterRequest request = new RegisterRequest(params[0], params[1], params[2]);
                    RegisterResult result = server.register(request);
                    authToken = result.authToken();}
                if (clientInput.equals("quit")) {
                    break;}
                if (clientInput.equals("login")) {
                    System.out.println("Please provide: your username and password separated by spaces. " +
                            "If you don't have an account, you must first register");
                    String loginInput = scanner.nextLine();
                    String[] params = loginInput.split(" ");
                    LoginRequest request = new LoginRequest(params[0], params[1]);
                    LoginResult result = server.login(request);
                    authToken = result.authToken();}
                if (clientInput.equals("create game")) {
                    System.out.println("Please Provide the name of the game you would like to create");
                    String gameNameLine = scanner.nextLine();
                    CreateGameRequest request = new CreateGameRequest(authToken,gameNameLine);
                    server.createGame(request);
                    System.out.println("Game created successfully.");}
                if (clientInput.equals("list games")) {
                    System.out.println("We are attempting to get the list of games for you");
                    givenList = listGamesHelper(authToken);
                }
                if (clientInput.equals("play game")) {
                    givenList= listGamesHelper(authToken);
                    System.out.println("Please provide the game number and the color you'd like to be, separated by spaces.");
                    String joinGameInput = scanner.nextLine();
                    String[] params = joinGameInput.split(" ");
                    int gameNumber = Integer.parseInt(params[0]);
                    String color = params[1].toUpperCase();
                    client.results.ListGameSingleResult game = givenList.get(gameNumber-1);
                    int gameId = game.gameID();
                    JoinGameRequest request = new JoinGameRequest(authToken,color,gameId);
                    server.joinGame(request);
                    playGameHelper(authToken,gameId,color);
                    }
                if (clientInput.equals("observe game")) {
                    System.out.println("Please provide the game number from the game you would like to observe");
                    String observeGameInput = scanner.nextLine();
                    int gameNumber = Integer.parseInt(observeGameInput);
                    client.results.ListGameSingleResult game = givenList.get(gameNumber-1);
                    int gameId = game.gameID();
                    currentPerspective = "WHITE";
                    observerHelper(authToken,gameId,currentPerspective);
                }
                if (clientInput.equals("help")) {
                    if (authToken == null) {
                        System.out.println("Here are the available commands you can type:");
                        System.out.println("register: register yourself");
                        System.out.println("login: login with existing username and password");
                        System.out.println("quit: exits the program");
                        System.out.println("help - provides a list of possible commands");
                    }
                    else {
                        System.out.println("Here are the available commands you can type:");
                        System.out.println("create game: create a game of chess");
                        System.out.println("list games: list the currently created games");
                        System.out.println("play game: join a game that has been created");
                        System.out.println("observe game: observe a game");
                        System.out.println("logout: logs you out");
                        System.out.println("help - provides a list of possible commands");}}
                if (clientInput.equals("logout")) {
                    LogoutRequest request = new LogoutRequest(authToken);
                    server.logout(request);
                    authToken = null;
                    System.out.println("You have been logged out successfully.");}}
            catch (ResponseException e) {
                System.out.println("Error: Unable to complete request" + e.getMessage());}
            catch (NumberFormatException | IndexOutOfBoundsException e) {
                System.out.println("Error: Invalid Input. Please follow the instructions carefully" +
                        "you must give information in the correct order and with the correct spacing");
            };
        }
    }

    ChessGame currentGame = null;
    String currentPerspective = "";

    @Override
    public void displayMessage(ServerMessage serverMessage) {
        if (serverMessage instanceof LoadGameMessage) {
            LoadGameMessage loadGameMessage = (LoadGameMessage) serverMessage;
            currentGame = loadGameMessage.getGame();
            if (currentPerspective.toUpperCase().equals("WHITE")) {
                DrawTheBoard currentGameBoard = new DrawTheBoard();
                currentGameBoard.drawTheBoard(System.out, ChessGame.TeamColor.WHITE, currentGame,Collections.EMPTY_LIST,null);
            } else if (currentPerspective.toUpperCase().equals("BLACK")) {
                DrawTheBoard board = new DrawTheBoard();
                board.drawTheBoard(System.out, ChessGame.TeamColor.BLACK, currentGame,Collections.EMPTY_LIST,null);
            }
        } else if (serverMessage instanceof NotificationMessage) {
            System.out.println(((NotificationMessage) serverMessage).getMessage());
        }else if (serverMessage instanceof ErrorMessage) {
            System.out.println(((ErrorMessage) serverMessage).getErrorMessage());
        }
    }

    private ArrayList<ListGameSingleResult> listGamesHelper(String authToken) throws ResponseException{
        ListGamesRequest request = new ListGamesRequest(authToken);
        ListGamesResult result = server.listGames(request);

        ArrayList<ListGameSingleResult> games = new ArrayList<>();

        int gameNumber = 1;
        for (ListGameSingleResult game : result.games()) {
            String whitePlayer = game.whiteUsername() == null ? "empty" : game.whiteUsername();
            String blackPlayer = game.blackUsername() == null ? "empty" : game.blackUsername();
            System.out.println(gameNumber + ". "+"Game Name: "+game.gameName()+", " +"White player: "+whitePlayer+","+
                    " Black player: "+blackPlayer);
            games.add(game);
            gameNumber++;}
        return games;
    };

    //play game helper function/loop
    public void playGameHelper(String authToken, int gameID, String color) throws ResponseException {
        currentPerspective = color;
        WsCommunicator wsCommunicator = new WsCommunicator("http://localhost:8080",this);
        ConnectCommand connectCommand = new ConnectCommand(authToken, gameID);
        wsCommunicator.sendConnectMessage(connectCommand);


        boolean connectedToGame = true;
        while (connectedToGame){
            try {
                String clientInput = scanner.nextLine();

                if (clientInput.equals("help")) {
                    System.out.println("help - provides a list of possible commands");
                    System.out.println("move - allows you to make a move");
                    System.out.println("resign - forfeits and ends the game");
                    System.out.println("leave - leaves the game");
                    System.out.println("redraw - draws the current board scenario for you");
                    System.out.println("highlight - shows available moves");
                };
                if (clientInput.equals("move")) {
                    System.out.println("Please provide your pieces starting position and desired position seperated by spaces \n" +
                            "Ex: e2 e4\n" +
                            "If your pawn has reached the other teams last row please insert the piece you would like as well\n" +
                            "Ex: e2 e1 QUEEN");
                    String moveInput = scanner.nextLine();
                    String[] params = moveInput.split(" ");
                    String givenStartingPosition = params[0];
                    String givenEndingPosition = params[1];
                    String[] sRowCol = givenStartingPosition.split("");
                    String[] eRowCol = givenEndingPosition.split("");
                    int sCol = givenStartingPosition.charAt(0) -'a' + 1;
                    int sRow = Integer.parseInt(sRowCol[1]);
                    int eCol = givenEndingPosition.charAt(0) -'a' + 1;
                    int eRow = Integer.parseInt(eRowCol[1]);
                    ChessPosition startingPosition = new ChessPosition(sRow,sCol);
                    ChessPosition endingPosition = new ChessPosition(eRow,eCol);
                    ChessPiece.PieceType promotionPiece = null;

                    if (params.length == 3) {
                        String desiredPiece = params[2].toUpperCase();
                        promotionPiece = ChessPiece.PieceType.valueOf(desiredPiece);
                    }
                    ChessMove move = new ChessMove(startingPosition,endingPosition,promotionPiece);
                    MakeMoveCommand makeMoveCommand = new MakeMoveCommand(authToken,gameID,move);
                    wsCommunicator.sendMakeMoveMessage(makeMoveCommand);
                };
                if (clientInput.equals("resign")) {

                    System.out.println("Confirm you would like to forfeit the game by typing the word \"forfeit\" " +
                            "as shown, the key is case sensitive");
                    if (scanner.nextLine().equals("forfeit")){
                        ResignCommand resignCommand = new ResignCommand(authToken, gameID);
                        wsCommunicator.sendResignMessage(resignCommand);
                    }
                    else {
                        continue;
                    }
                };
                if (clientInput.equals("leave")) {
                    LeaveCommand leaveCommand = new LeaveCommand(authToken, gameID);
                    wsCommunicator.sendLeaveMessage(leaveCommand);
                    connectedToGame=false;
                };
                if (clientInput.equals("redraw")) {
                    System.out.println("Please provide the perspective from which you'd like" +
                            "to view the board (white or black)");
                    String redrawInput = scanner.nextLine().toUpperCase();
                    if (redrawInput.equals("WHITE")) {
                        DrawTheBoard currentGameBoard = new DrawTheBoard();
                        currentGameBoard.drawTheBoard(System.out, ChessGame.TeamColor.WHITE,currentGame,Collections.EMPTY_LIST,null);
                        currentPerspective = "WHITE";
                    }
                    else if (redrawInput.equals("BLACK")) {
                        DrawTheBoard board = new DrawTheBoard();
                        board.drawTheBoard(System.out, ChessGame.TeamColor.BLACK,currentGame,Collections.EMPTY_LIST,null);
                        currentPerspective = "BLACK";
                    } else {
                        System.out.println("please write either white or black");
                    }
                };
                if (clientInput.equals("highlight")) {
                    System.out.println("Please provide the position of the piece for which you\n" +
                            "you would like to see available moves");
                    String givenPosition = scanner.nextLine();
                    String[] sRowCol = givenPosition.split("");
                    int sCol = givenPosition.charAt(0) -'a' + 1;
                    int sRow = Integer.parseInt(sRowCol[1]);
                    ChessPosition originOfHighlight = new ChessPosition(sRow,sCol);
                    Collection<ChessMove> movesToHighlight = currentGame.validMoves(originOfHighlight);
                    DrawTheBoard currentGameBoard = new DrawTheBoard();
                    if (currentPerspective.equals("WHITE")) {
                        currentGameBoard.drawTheBoard(System.out, ChessGame.TeamColor.WHITE,currentGame,movesToHighlight,originOfHighlight);
                    }
                    if (currentPerspective.equals("BLACK")) {
                        currentGameBoard.drawTheBoard(System.out, ChessGame.TeamColor.BLACK,currentGame,movesToHighlight,originOfHighlight);
                    }

                };
            }
            catch (IndexOutOfBoundsException | IllegalArgumentException e) {
                System.out.println("Invalid Input. please follow the instructions exactly\n" +
                        "if you are if you are not sure what to type you may type help for options");
            }

        };
    }
    public void observerHelper(String authToken, int gameID, String color) throws ResponseException {
        currentPerspective = color;
        WsCommunicator wsCommunicator = new WsCommunicator("http://localhost:8080",this);
        ConnectCommand connectCommand = new ConnectCommand(authToken, gameID);
        wsCommunicator.sendConnectMessage(connectCommand);


        boolean connectedToGame = true;
        while (connectedToGame){
            String clientInput = scanner.nextLine();

            if (clientInput.equals("help")) {
                System.out.println("help - provides a list of possible commands");
                System.out.println("leave - leaves the game");
                System.out.println("redraw - draws the current board scenario for you");
                System.out.println("highlight - shows available moves");
            };
            if (clientInput.equals("leave")) {
                LeaveCommand leaveCommand = new LeaveCommand(authToken, gameID);
                wsCommunicator.sendLeaveMessage(leaveCommand);
                connectedToGame=false;
            };
            if (clientInput.equals("redraw")) {
                System.out.println("Please provide the perspective from which you'd like" +
                        "to view the board (white or black)");
                String redrawInput = scanner.nextLine().toUpperCase();
                if (redrawInput.equals("WHITE")) {
                    DrawTheBoard currentGameBoard = new DrawTheBoard();
                    currentGameBoard.drawTheBoard(System.out, ChessGame.TeamColor.WHITE,currentGame,Collections.EMPTY_LIST, null);
                    currentPerspective = "WHITE";
                }
                else if (redrawInput.equals("BLACK")) {
                    DrawTheBoard board = new DrawTheBoard();
                    board.drawTheBoard(System.out, ChessGame.TeamColor.BLACK,currentGame,Collections.EMPTY_LIST, null);
                    currentPerspective = "BLACK";
                } else {
                    System.out.println("please write either white or black");
                }
            };
            if (clientInput.equals("highlight")) {
                System.out.println("Please provide the position of the piece for which you\n" +
                        "you would like to see available moves");
                String givenPosition = scanner.nextLine();
                String[] sRowCol = givenPosition.split("");
                int sCol = givenPosition.charAt(0) -'a' + 1;
                int sRow = Integer.parseInt(sRowCol[1]);
                ChessPosition originOfHighlight = new ChessPosition(sRow,sCol);
                Collection<ChessMove> movesToHighlight = currentGame.validMoves(originOfHighlight);
                DrawTheBoard currentGameBoard = new DrawTheBoard();
                if (currentPerspective.equals("WHITE")) {
                    currentGameBoard.drawTheBoard(System.out, ChessGame.TeamColor.WHITE,currentGame,movesToHighlight,originOfHighlight);
                }
                if (currentPerspective.equals("BLACK")) {
                    currentGameBoard.drawTheBoard(System.out, ChessGame.TeamColor.BLACK,currentGame,movesToHighlight,originOfHighlight);
                }

            };
        };
    }
}
