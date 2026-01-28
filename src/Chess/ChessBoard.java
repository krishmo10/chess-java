package Chess;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;



public class ChessBoard {
    // 2D array to store pieces
    // board[row][col]
    private Piece[][] board;
    private List<PositionSnapshot> history = new ArrayList<>();
    private int fiftyMoveCounter = 0;
    private boolean whiteToMove = true;
    private boolean whiteKingMoved = false;
    private boolean blackKingMoved = false;
    private boolean whiteKingsideRookMoved = false;
    private boolean whiteQueensideRookMoved = false;
    private boolean blackKingsideRookMoved = false;
    private boolean blackQueensideRookMoved = false;


    public ChessBoard() {
        board = new Piece[8][8];
        initializeBoard();
    }

    private void initializeBoard() {

        // ----------- Pawns -----------
        for (int col = 0; col < 8; col++) {
            board[6][col] = new Pawn("white", new Position(6, col));
            board[1][col] = new Pawn("black", new Position(1, col));
        }

        // ----------- Rooks -----------
        board[7][0] = new Rook("white", new Position(7,0));
        board[7][7] = new Rook("white", new Position(7,7));
        board[0][0] = new Rook("black", new Position(0,0));
        board[0][7] = new Rook("black", new Position(0,7));

        // ----------- Knights -----------
        board[7][1] = new Knight("white", new Position(7,1));
        board[7][6] = new Knight("white", new Position(7,6));
        board[0][1] = new Knight("black", new Position(0,1));
        board[0][6] = new Knight("black", new Position(0,6));

        // ----------- Bishops -----------
        board[7][2] = new Bishop("white", new Position(7,2));
        board[7][5] = new Bishop("white", new Position(7,5));
        board[0][2] = new Bishop("black", new Position(0,2));
        board[0][5] = new Bishop("black", new Position(0,5));

        // ----------- Queens -----------
        board[7][3] = new Queen("white", new Position(7,3));
        board[0][3] = new Queen("black", new Position(0,3));

        // ----------- Kings -----------
        board[7][4] = new King("white", new Position(7,4));
        board[0][4] = new King("black", new Position(0,4));
    }

    public Piece getPiece(Position pos) {
        return board[pos.getRow()][pos.getCol()];
    }

    public void setPiece(Position pos, Piece piece) {
        board[pos.getRow()][pos.getCol()] = piece;
        if (piece != null) piece.setPosition(pos);
    }

    public void movePiece(Position from, Position to, boolean realMove) {

        Piece piece = getPiece(from);
        if (piece == null) return;

        Piece captured = getPiece(to);

        // ---------- Normal move ----------
        setPiece(to, piece);
        setPiece(from, null);
        piece.setPosition(to);

        // ---------- Track rook movement for castling ----------
        if (piece instanceof Rook) {
            int row = from.getRow();
            int col = from.getCol();
            if (piece.getColor().equals("white")) {
                if (row == 7 && col == 0) whiteQueensideRookMoved = true;
                if (row == 7 && col == 7) whiteKingsideRookMoved = true;
            } else {
                if (row == 0 && col == 0) blackQueensideRookMoved = true;
                if (row == 0 && col == 7) blackKingsideRookMoved = true;
            }
        }

        // ---------- Castling ----------
        if (piece instanceof King && Math.abs(to.getCol() - from.getCol()) == 2) {
            int row = from.getRow();
            boolean kingside = to.getCol() > from.getCol();
            if (kingside) {
                Piece rook = getPiece(new Position(row, 7));
                setPiece(new Position(row, 5), rook);
                setPiece(new Position(row, 7), null);
                if (rook != null) rook.setPosition(new Position(row, 5));
                if (piece.getColor().equals("white")) whiteKingsideRookMoved = true;
                else blackKingsideRookMoved = true;
            } else {
                Piece rook = getPiece(new Position(row, 0));
                setPiece(new Position(row, 3), rook);
                setPiece(new Position(row, 0), null);
                if (rook != null) rook.setPosition(new Position(row, 3));
                if (piece.getColor().equals("white")) whiteQueensideRookMoved = true;
                else blackQueensideRookMoved = true;
            }

            if (piece.getColor().equals("white")) whiteKingMoved = true;
            else blackKingMoved = true;
        }

        // ---------- Update fifty-move counter ----------
        updateFiftyMoveCounter(piece, captured);

        if (realMove) {
            // ---------- Pawn promotion ----------
            if (piece instanceof Pawn) {
                Pawn pawn = (Pawn) piece;
                if ((pawn.getColor().equals("white") && to.getRow() == 0) ||
                        (pawn.getColor().equals("black") && to.getRow() == 7)) {
                    handlePawnPromotion(pawn, to);
                }
            }

            // ---------- Flip turn ----------
            whiteToMove = !whiteToMove;

            // ---------- Record snapshot for threefold repetition ----------
            recordBoardHistory();


        }
    }


    public void printBoard() {
        for (int row = 0; row < 8; row++) {
            System.out.print(8 - row + " "); // row number
            for (int col = 0; col < 8; col++) {
                Piece piece = board[row][col];
                System.out.print(piece == null ? ". " : piece + " ");
            }
            System.out.println();
        }
        System.out.println("  a b c d e f g h");
    }
    public boolean isKingInCheck(String color) {
        Position kingPos = findKing(color);
        if (kingPos == null) {
            return false;
        }

        String enemyColor = color.equals("white") ? "black" : "white";

        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece p = getPiece(new Position(r, c));
                if (p != null && p.getColor().equals(enemyColor)) {
                    if (p.isValidMove(kingPos, this)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }


    public boolean hasAnyLegalMove(String color) {
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece piece = board[r][c];
                if (piece == null || !piece.getColor().equals(color)) continue;

                int fromRow = r;
                int fromCol = c;

                for (int r2 = 0; r2 < 8; r2++) {
                    for (int c2 = 0; c2 < 8; c2++) {
                        if (r2 == fromRow && c2 == fromCol) continue;

                        Position to = new Position(r2, c2);

                        if (!piece.isValidMove(to, this)) continue;

                        Piece captured = board[r2][c2];
                        Position oldPos = piece.getPosition() == null
                                ? null
                                : new Position(piece.getPosition().getRow(),
                                piece.getPosition().getCol());

                        board[r2][c2] = piece;
                        board[fromRow][fromCol] = null;

                        if (oldPos != null) {
                            piece.setPosition(new Position(r2, c2));
                        }

                        boolean kingSafe = !isKingInCheck(color);

                        board[fromRow][fromCol] = piece;
                        board[r2][c2] = captured;
                        if (oldPos != null) {
                            piece.setPosition(oldPos);
                        }

                        if (kingSafe) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    public boolean isCheckmate(String color) {
        return isKingInCheck(color) && !hasAnyLegalMove(color);
    }


    public boolean isStalemate(String color) {
        return !isKingInCheck(color) && !hasAnyLegalMove(color);
    }
    public void recordBoardHistory() {
        StringBuilder boardStr = new StringBuilder();

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece p = getPiece(new Position(row, col));
                if (p == null) boardStr.append(".");
                else {
                    char c;
                    if (p instanceof Pawn) c = 'p';
                    else if (p instanceof Rook) c = 'r';
                    else if (p instanceof Knight) c = 'n';
                    else if (p instanceof Bishop) c = 'b';
                    else if (p instanceof Queen) c = 'q';
                    else c = 'k';
                    if (p.getColor().equals("white")) c = Character.toUpperCase(c);
                    boardStr.append(c);
                }
            }
        }

        PositionSnapshot snapshot = new PositionSnapshot(
                boardStr.toString(),
                whiteToMove,
                whiteKingMoved, blackKingMoved,
                whiteKingsideRookMoved, whiteQueensideRookMoved,
                blackKingsideRookMoved, blackQueensideRookMoved
        );

        history.add(snapshot);
    }

    public boolean isThreefoldRepetition() {
        if (history.isEmpty()) return false;

        PositionSnapshot lastSnapshot = history.get(history.size() - 1);
        int count = 0;

        for (PositionSnapshot snap : history) {
            if (snap.equals(lastSnapshot)) count++;
        }

        return count >= 3;
    }

    public void updateFiftyMoveCounter(Piece moved, Piece captured) {
        // Reset if a pawn moved or a piece was captured
        if (moved instanceof Pawn || captured != null) {
            fiftyMoveCounter = 0;
        } else {
            fiftyMoveCounter++;
        }
    }

    public boolean isFiftyMoveRule() {
        return fiftyMoveCounter >= 50;
    }

    public boolean isInsufficientMaterial() {
        int whiteBishops = 0, blackBishops = 0;
        int whiteKnights = 0, blackKnights = 0;
        int totalPieces = 0;

        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece p = getPiece(new Position(r, c));
                if (p == null || p instanceof King) continue;
                totalPieces++;
                if (p instanceof Bishop) {
                    if (p.getColor().equals("white")) whiteBishops++;
                    else blackBishops++;
                } else if (p instanceof Knight) {
                    if (p.getColor().equals("white")) whiteKnights++;
                    else blackKnights++;
                } else {
                    // Any other piece means sufficient material
                    return false;
                }
            }
        }

        if (totalPieces == 0) return true;

        if (totalPieces == 1) return true;

        if (totalPieces == 2 && whiteBishops == 1 && blackBishops == 1) return true;

        return false;
    }

    public void handlePawnPromotion(Pawn pawn, Position pos) {
        Scanner sc = new Scanner(System.in);
        String choice = "";
        while (true) {
            System.out.print("Promote pawn to (Q, R, B, N): ");
            choice = sc.nextLine().trim().toUpperCase();
            if ("QRBN".contains(choice)) break;
            System.out.println("Invalid choice. Try again.");
        }

        Piece newPiece = null;
        String color = pawn.getColor();

        switch (choice) {
            case "Q": newPiece = new Queen(color, pos); break;
            case "R": newPiece = new Rook(color, pos); break;
            case "B": newPiece = new Bishop(color, pos); break;
            case "N": newPiece = new Knight(color, pos); break;
        }

        setPiece(pos, newPiece);
        System.out.println("Pawn promoted to " + choice + "!");

    }
    public boolean canCastle(String color, boolean kingside) {
        int row = color.equals("white") ? 7 : 0;

        if (color.equals("white")) {
            if (whiteKingMoved) return false;
            if (kingside && whiteKingsideRookMoved) return false;
            if (!kingside && whiteQueensideRookMoved) return false;
        } else {
            if (blackKingMoved) return false;
            if (kingside && blackKingsideRookMoved) return false;
            if (!kingside && blackQueensideRookMoved) return false;
        }

        int rookCol = kingside ? 7 : 0;
        int startCol = kingside ? 5 : 1;
        int endCol = kingside ? 6 : 2;

        for (int c = startCol; c <= endCol; c++) {
            if (getPiece(new Position(row, c)) != null) return false;
        }

        int step = kingside ? 1 : -1;
        Position kingPos = findKing(color); // helper method
        for (int c = kingPos.getCol(); c != kingPos.getCol() + 2; c += step) {
            Position testPos = new Position(row, c);
            Piece temp = getPiece(testPos);
            setPiece(testPos, getPiece(kingPos));
            setPiece(kingPos, null);
            boolean inCheck = isKingInCheck(color);
            setPiece(kingPos, getPiece(testPos));
            setPiece(testPos, temp);

            if (inCheck) return false;
        }

        return true;
    }

    public Position findKing(String color) {
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece p = getPiece(new Position(r, c));
                if (p instanceof King && p.getColor().equals(color)) {
                    return new Position(r, c);
                }
            }
        }
        return null; // should never happen
    }
    public boolean isWhiteToMove() {
        return whiteToMove;
    }

    public boolean squareIsAttacked(Position pos, String kingColor) {
        String enemy = kingColor.equals("white") ? "black" : "white";

        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece p = getPiece(new Position(r, c));
                if (p != null && p.getColor().equals(enemy)) {
                    if (p.isValidMove(pos, this)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public boolean isLegalMove(Position from, Position to) {
        Piece piece = getPiece(from);
        if (piece == null) return false;

        // First: piece-specific movement rules
        if (!piece.isValidMove(to, this)) return false;

        // Simulate move
        Piece captured = getPiece(to);
        setPiece(to, piece);
        setPiece(from, null);

        Position oldPos = piece.getPosition();
        piece.setPosition(to);

        boolean kingSafe = !isKingInCheck(piece.getColor());

        // Undo
        setPiece(from, piece);
        setPiece(to, captured);
        piece.setPosition(oldPos);

        return kingSafe;
    }


}
