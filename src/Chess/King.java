package Chess;

public class King extends Piece{
    public King(String color, Position position) {
        super(color, position);
    }

    @Override
    public boolean isValidMove(Position newPos, ChessBoard board) {

        int rowDiff = newPos.getRow() - position.getRow();
        int colDiff = newPos.getCol() - position.getCol();

        if (Math.abs(rowDiff) <= 1 && Math.abs(colDiff) <= 1) {

            Piece target = board.getPiece(newPos);
            if (target != null && target.getColor().equals(color)) {
                return false;
            }

            if (board.squareIsAttacked(newPos, color)) {
                return false;
            }

            return true;
        }

        if (rowDiff == 0 && Math.abs(colDiff) == 2) {
            boolean kingside = colDiff > 0;
            return board.canCastle(color, kingside);
        }

        return false;
    }

    public String toString() {
        return color.equals("white") ? "K" : "k";
    }
}
