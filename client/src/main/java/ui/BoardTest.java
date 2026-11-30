package ui;

import chess.ChessGame;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;

public class BoardTest {

    public static void main(String[] args) {

        ChessGame game = new ChessGame();

        PrintStream out =
                new PrintStream(
                        System.out,
                        true,
                        StandardCharsets.UTF_8
                );

        DrawTheBoard board = new DrawTheBoard();

        board.drawTheBoard(out, ChessGame.TeamColor.BLACK,game, Collections.EMPTY_LIST,null);
    }
}
