package Chess;



public class Knight extends Piece{
    public Knight(String color, Position position) {
        super(color, position);
    }

    @Override
    public boolean isValidMove(Position newPos, ChessBoard board) {

        int rowDiff = Math.abs(newPos.getRow() - position.getRow());
        int colDiff = Math.abs(newPos.getCol() - position.getCol());

        boolean isLShape =
                (rowDiff == 2 && colDiff == 1) ||
                        (rowDiff == 1 && colDiff == 2);

        if (!isLShape) {
            return false;
        }

        Piece target = board.getPiece(newPos);


        return target == null || !target.getColor().equals(this.color);
    }
    public String toString() {
        return color.equals("white") ? "N" : "n";
    }


}
