package Chess;

public class Position {
    private int row; // Row 0-7 (0 = top, 7 = bottom)
    private int col; // Column 0-7 (0 = 'a', 7 = 'h')

    public Position(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int getRow() { return row; }
    public int getCol() { return col; }

    public void setRow(int row) { this.row = row; }
    public void setCol(int col) { this.col = col; }

    public boolean equals(Object obj) {
        if (this == obj) return true;       // same object
        if (obj == null || getClass() != obj.getClass()) return false; // null or different class
        Position other = (Position) obj;
        return this.row == other.row && this.col == other.col;
    }
}


