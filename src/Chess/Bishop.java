package Chess;

public class Bishop extends Piece{
    public Bishop(String color, Position position) {
        super(color, position);
    }

    @Override
    public boolean isValidMove(Position newPos, ChessBoard board) {

        int rowDiff = newPos.getRow() - position.getRow();
        int colDiff = newPos.getCol() - position.getCol();

        if (Math.abs(rowDiff) != Math.abs(colDiff)) {
            return false;
        }

        int stepRow = Integer.signum(rowDiff);
        int stepCol = Integer.signum(colDiff);

        int currentRow = position.getRow() + stepRow;
        int currentCol = position.getCol() + stepCol;

        while (currentRow != newPos.getRow() || currentCol != newPos.getCol()) {
            if (board.getPiece(new Position(currentRow, currentCol)) != null) {
                return false;
            }
            currentRow += stepRow;
            currentCol += stepCol;
        }

        Piece target = board.getPiece(newPos);
        return target == null || !target.getColor().equals(this.color);
    }

    public String toString() {
        return color.equals("white") ? "B" : "b";
    }
}
