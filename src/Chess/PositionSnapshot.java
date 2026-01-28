package Chess;

public class PositionSnapshot {
    private String board;
    private boolean whiteToMove;
    private boolean whiteKingMoved, blackKingMoved;
    private boolean whiteKingsideRookMoved, whiteQueensideRookMoved;
    private boolean blackKingsideRookMoved, blackQueensideRookMoved;

    public PositionSnapshot(String board, boolean whiteToMove,
                            boolean whiteKingMoved, boolean blackKingMoved,
                            boolean whiteKingsideRookMoved, boolean whiteQueensideRookMoved,
                            boolean blackKingsideRookMoved, boolean blackQueensideRookMoved) {
        this.board = board;
        this.whiteToMove = whiteToMove;
        this.whiteKingMoved = whiteKingMoved;
        this.blackKingMoved = blackKingMoved;
        this.whiteKingsideRookMoved = whiteKingsideRookMoved;
        this.whiteQueensideRookMoved = whiteQueensideRookMoved;
        this.blackKingsideRookMoved = blackKingsideRookMoved;
        this.blackQueensideRookMoved = blackQueensideRookMoved;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        PositionSnapshot other = (PositionSnapshot) obj;
        return whiteToMove == other.whiteToMove &&
                whiteKingMoved == other.whiteKingMoved &&
                blackKingMoved == other.blackKingMoved &&
                whiteKingsideRookMoved == other.whiteKingsideRookMoved &&
                whiteQueensideRookMoved == other.whiteQueensideRookMoved &&
                blackKingsideRookMoved == other.blackKingsideRookMoved &&
                blackQueensideRookMoved == other.blackQueensideRookMoved &&
                board.equals(other.board);
    }

    @Override
    public int hashCode() {
        int result = board.hashCode();
        result = 31 * result + Boolean.hashCode(whiteToMove);
        result = 31 * result + Boolean.hashCode(whiteKingMoved);
        result = 31 * result + Boolean.hashCode(blackKingMoved);
        result = 31 * result + Boolean.hashCode(whiteKingsideRookMoved);
        result = 31 * result + Boolean.hashCode(whiteQueensideRookMoved);
        result = 31 * result + Boolean.hashCode(blackKingsideRookMoved);
        result = 31 * result + Boolean.hashCode(blackQueensideRookMoved);
        return result;
    }
}
