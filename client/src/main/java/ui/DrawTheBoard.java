package ui;

import chess.ChessGame;
import chess.ChessMove;
import chess.ChessPiece;
import chess.ChessPosition;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collection;

import static ui.EscapeSequences.*;

public class DrawTheBoard {

    //loops through the board:
    public void drawTheBoard(PrintStream out, ChessGame.TeamColor perspective, ChessGame game, Collection<ChessMove>
            movesList, ChessPosition selectedPosition) {

        drawCols(out, true, perspective);


        if (perspective == ChessGame.TeamColor.WHITE) {
            for (int row = 8; row >= 1; row--) {
                drawRow(out,row,perspective,game,movesList,selectedPosition);
            }
        }
        if (perspective == ChessGame.TeamColor.BLACK) {
            for (int row = 1; row <= 8; row++) {
                drawRow(out,row,perspective,game,movesList,selectedPosition);
            }
        }


        drawCols(out, false, perspective);
    }

    private static void drawCols(PrintStream out, boolean atTop, ChessGame.TeamColor perspective) {
        String[] columns;
        if (perspective == ChessGame.TeamColor.WHITE) {
            columns = new String[]{"  a ", "b ", "c ", "d ", "e ", "f ", "g ", "h "};
        }
        else {
            columns = new String[]{"  h ", "g ", "f ", "e ", "d ", "c ", "b ", "a "};
        }
        for (String col : columns) {
            out.print(" "+ col +" ");
        }
            out.println();

    }

    private static void drawRow(PrintStream out, int row, ChessGame.TeamColor perspective,
                                ChessGame game, Collection<ChessMove> movesList, ChessPosition selectedPosition) {

        out.print(row + " ");

        if (perspective == ChessGame.TeamColor.WHITE) {
            for (int col = 1; col <= 8; col++) {
                drawSquare(out, row, col, game, movesList, selectedPosition);
            }
        }

        if (perspective == ChessGame.TeamColor.BLACK) {
            for (int col = 8; col >= 1; col--) {
                drawSquare(out, row, col, game, movesList, selectedPosition);
            }
        }

        out.println(" " + row);
    }





    private static void drawSquare(PrintStream out, int row, int col,
                                   ChessGame game, Collection<ChessMove> movesList,ChessPosition selectedPosition){

        Collection<ChessPosition>  endPositions = new ArrayList<>();

        ChessPosition positionToCheck = new ChessPosition(row,col);

        for (ChessMove move : movesList) {
            endPositions.add(move.getEndPosition());
        }
        if(selectedPosition != null){
            endPositions.add(selectedPosition);
        }


        if (endPositions.contains(positionToCheck)) {
            out.print(SET_BG_COLOR_LIGHT_GREY);
        }else {
            if ((row + col) % 2 == 0) {
                out.print(SET_BG_COLOR_BLACK);
            }
            else {
                out.print(SET_BG_COLOR_GREEN);
            }
        }

        out.print("");
        ChessPiece piece = DrawTheBoard.getPiece(game,row,col);
        if (piece == null){
            out.print("    ");
        }
        else if (piece.getTeamColor()== ChessGame.TeamColor.WHITE) {
            if (piece.getPieceType() == ChessPiece.PieceType.KING) {
                out.print(WHITE_KING);
            }
            if (piece.getPieceType() == ChessPiece.PieceType.QUEEN) {
                out.print(WHITE_QUEEN);
            }

            if (piece.getPieceType() == ChessPiece.PieceType.KNIGHT) {
                out.print(WHITE_KNIGHT);
            }

            if (piece.getPieceType() == ChessPiece.PieceType.PAWN) {
                out.print(WHITE_PAWN);
            }

            if (piece.getPieceType() == ChessPiece.PieceType.ROOK) {
                out.print(WHITE_ROOK);
            }

            if (piece.getPieceType() == ChessPiece.PieceType.BISHOP) {
                out.print(WHITE_BISHOP);
            }
        }
            else if (piece.getTeamColor()== ChessGame.TeamColor.BLACK) {
                if (piece.getPieceType() == ChessPiece.PieceType.KING) {
                    out.print(BLACK_KING);
                }
                if (piece.getPieceType() == ChessPiece.PieceType.QUEEN) {
                    out.print(BLACK_QUEEN);
                }

                if (piece.getPieceType() == ChessPiece.PieceType.KNIGHT) {
                    out.print(BLACK_KNIGHT);
                }

                if (piece.getPieceType() == ChessPiece.PieceType.PAWN) {
                    out.print(BLACK_PAWN);
                }

                if (piece.getPieceType() == ChessPiece.PieceType.ROOK) {
                    out.print(BLACK_ROOK);
                }

                if (piece.getPieceType() == ChessPiece.PieceType.BISHOP) {
                    out.print(BLACK_BISHOP);
                }

        }


        out.print(RESET_BG_COLOR);
        }


    private static ChessPiece getPiece(ChessGame game, int row, int col) {


        ChessPosition chessPosition = new ChessPosition(row, col);
        ChessPiece chessPiece = game.getBoard().getPiece(chessPosition);

        return chessPiece;
    }



}
