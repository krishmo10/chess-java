package Chess;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;



public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        ChessBoard board = new ChessBoard();

        while (true) {
            board.printBoard();
            boolean whiteToMove = board.isWhiteToMove();
            String player = whiteToMove ? "White" : "Black";
            String enemyColor = whiteToMove ? "black" : "white";

            System.out.print(player + " move: ");
            String input = sc.nextLine().trim();

            // ---------- Castling ----------
            if (input.equalsIgnoreCase("O-O") || input.equalsIgnoreCase("0-0")) {
                if (board.canCastle(player.toLowerCase(), true)) {
                    Position kingPos = board.findKing(player.toLowerCase());
                    Position to = new Position(kingPos.getRow(), kingPos.getCol() + 2);

                    // LEGALITY CHECK
                    if (board.isLegalMove(kingPos, to)) {
                        board.movePiece(kingPos, to, true);
                    } else {
                        System.out.println("Illegal castling move.");
                        continue;
                    }
                } else {
                    System.out.println("Cannot castle kingside.");
                    continue;
                }

            } else if (input.equalsIgnoreCase("O-O-O") || input.equalsIgnoreCase("0-0-0")) {
                if (board.canCastle(player.toLowerCase(), false)) {
                    Position kingPos = board.findKing(player.toLowerCase());
                    Position to = new Position(kingPos.getRow(), kingPos.getCol() - 2);

                    // LEGALITY CHECK
                    if (board.isLegalMove(kingPos, to)) {
                        board.movePiece(kingPos, to, true);
                    } else {
                        System.out.println("Illegal castling move.");
                        continue;
                    }
                } else {
                    System.out.println("Cannot castle queenside.");
                    continue;
                }

            } else {
                // ---------- Regular moves ----------
                Position[] move = parseAlgebraicMove(input, board, whiteToMove);
                if (move == null) {
                    System.out.println("Invalid move. Try again.");
                    continue;
                }

                Position from = move[0];
                Position to = move[1];

                if (board.isLegalMove(from, to)) {
                    board.movePiece(from, to, true);
                } else {
                    System.out.println("Illegal move (king would be in check). Try again.");
                    continue;
                }
            }

            // ---------- Checkmate ----------
            if (board.isCheckmate(enemyColor)) {
                System.out.println(enemyColor.substring(0,1).toUpperCase() + enemyColor.substring(1) + " is checkmated!");
                System.out.println(player + " wins!");
                break;
            }

            // ---------- Check ----------
            if (board.isKingInCheck(enemyColor)) {
                System.out.println(enemyColor.substring(0,1).toUpperCase() + enemyColor.substring(1) + " is in check!");
            }

            // ---------- Draw conditions ----------
            if (board.isStalemate(enemyColor)) {
                System.out.println(enemyColor.substring(0,1).toUpperCase() + enemyColor.substring(1) + " is stalemated!");
                System.out.println("Game ends in a draw!");
                break;
            }
            if (board.isThreefoldRepetition()) {
                System.out.println("Threefold repetition detected! Game ends in a draw.");
                break;
            }
            if (board.isFiftyMoveRule()) {
                System.out.println("Fifty-move rule triggered! Game ends in a draw.");
                break;
            }
            if (board.isInsufficientMaterial()) {
                System.out.println("Insufficient material! Game ends in a draw.");
                break;
            }
        }

        sc.close();
    }

    // ---------------- Parse algebraic chess moves ----------------
    public static Position[] parseAlgebraicMove(String input, ChessBoard board, boolean whiteToMove) {
        input = input.trim();
        boolean isCapture = input.contains("x");
        input = input.replace("x", "");

        if (input.length() < 2) return null;

        // ---------- Target square ----------
        int toCol = input.charAt(input.length() - 2) - 'a';
        int toRow = 8 - (input.charAt(input.length() - 1) - '0');
        Position to = new Position(toRow, toCol);

        int startIdx = 0;
        Character disambiguateFile = null;
        Character disambiguateRank = null;

        // ---------- Determine piece type ----------
        char firstChar = input.charAt(0);
        boolean pieceSpecified = Character.isUpperCase(firstChar); // uppercase = piece
        char pieceChar = pieceSpecified ? Character.toLowerCase(firstChar) : ' '; // ' ' = pawn
        if (pieceSpecified) startIdx = 1;

        // ---------- Check for disambiguation ----------
        if (input.length() - startIdx > 2) {
            char dis = input.charAt(startIdx);
            if (dis >= 'a' && dis <= 'h') disambiguateFile = dis;
            else if (dis >= '1' && dis <= '8') disambiguateRank = dis;
        }

        List<Position> candidates = new ArrayList<>();

        // ---------- Find valid piece ----------
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Position pos = new Position(row, col);
                Piece p = board.getPiece(pos);
                if (p == null) continue;
                if (!p.getColor().equals(whiteToMove ? "white" : "black")) continue;

                // Match piece type
                if (pieceChar == 'n' && !(p instanceof Knight)) continue;
                if (pieceChar == 'b' && !(p instanceof Bishop)) continue;
                if (pieceChar == 'r' && !(p instanceof Rook)) continue;
                if (pieceChar == 'q' && !(p instanceof Queen)) continue;
                if (pieceChar == 'k' && !(p instanceof King)) continue;

                // If no piece letter, it must be a pawn
                if (pieceChar == ' ' && !(p instanceof Pawn)) continue;

                // Disambiguation
                if (disambiguateFile != null && col != disambiguateFile - 'a') continue;
                if (disambiguateRank != null && row != 8 - (disambiguateRank - '0')) continue;

                // ---------- Pawn captures ----------
                if (p instanceof Pawn && isCapture) {
                    int rowDiff = to.getRow() - row;
                    int colDiff = to.getCol() - col;
                    int direction = p.getColor().equals("white") ? -1 : 1;
                    Piece target = board.getPiece(to);
                    if (Math.abs(colDiff) == 1 && rowDiff == direction &&
                            target != null && !target.getColor().equals(p.getColor())) {
                        candidates.add(pos);
                        continue;
                    }
                }
                // ---------- Other moves ----------
                else if (p.isValidMove(to, board)) {
                    candidates.add(pos);
                }
            }
        }

        if (candidates.size() == 1) {
            return new Position[]{candidates.get(0), to};
        } else {
            return null; // ambiguous or invalid move
        }
    }
}



