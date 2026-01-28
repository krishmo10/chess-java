package Chess;

public class Queen extends Piece{
    public Queen(String color, Position position) {
        super(color, position);
    }

    @Override
    public boolean isValidMove(Position newPos, ChessBoard board) {

        int rowDiff = newPos.getRow() - position.getRow();
        int colDiff = newPos.getCol() - position.getCol();

        boolean isStraight = (rowDiff == 0 || colDiff == 0); // Rook-like
        boolean isDiagonal = Math.abs(rowDiff) == Math.abs(colDiff); // Bishop-like

        if (!isStraight && !isDiagonal) {
            return false;
        }

        int stepRow = Integer.signum(rowDiff);
        int stepCol = Integer.signum(colDiff);

        int currentRow = position.getRow() + stepRow;
        int currentCol = position.getCol() + stepCol;

        while (currentRow != newPos.getRow() || currentCol != newPos.getCol()) {
            if (board.getPiece(new Position(currentRow, currentCol)) != null) {
                return false; // Path blocked
            }
            currentRow += stepRow;
            currentCol += stepCol;
        }

        Piece target = board.getPiece(newPos);
        return target == null || !target.getColor().equals(this.color);
    }
    public String toString() {
        return color.equals("white") ? "Q" : "q";
    }
}
