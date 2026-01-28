package Chess;


public class Pawn extends Piece{
    public Pawn(String color, Position position) {
        super(color, position);
    }

    public boolean isValidMove(Position newPos, ChessBoard board) {
        int rowDiff = newPos.getRow() - position.getRow();
        int colDiff = newPos.getCol() - position.getCol();
        int direction = color.equals("white") ? -1 : 1;

        if (colDiff == 0) {
            if (rowDiff == direction && board.getPiece(newPos) == null) {
                return true;
            }

            boolean onStartRank =
                    (color.equals("white") && position.getRow() == 6) ||
                            (color.equals("black") && position.getRow() == 1);

            if (onStartRank &&
                    rowDiff == 2 * direction &&
                    board.getPiece(new Position(position.getRow() + direction, position.getCol())) == null &&
                    board.getPiece(newPos) == null) {
                return true;
            }

            return false;
        }

        if (Math.abs(colDiff) == 1 && rowDiff == direction) {
            Piece target = board.getPiece(newPos);
            return target != null && !target.getColor().equals(color);
        }

        return false;
    }




    public String toString() {
        return color.equals("white") ? "P" : "p";
    }
}
