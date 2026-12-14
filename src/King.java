public class King extends Piece{
    protected King(Coordinate c, Boolean isWhite, Table table, boolean moved) {
        super(c, isWhite, table);
    }

    @Override
    public boolean canMove(int toX, int toY) {
        if(Math.abs(toX - c.getX()) <= 1 && Math.abs(toY - c.getY()) <= 1) {
            Piece targetPiece = table.getPieceAt(toX, toY);
            return targetPiece == null || !isSameColor(targetPiece);
        }
        else if(toY == c.getY() && !getMoved() && toX % 5 == 1) {
            int dir = toX - c.getY() > 0 ? 1 : -1;
            int xcoord = dir == 1 ? table.getRow()-1 : 0;
            Piece piece = table.getPieceAt(c.getY(), table.getRow()-1);
            if(piece instanceof Rook && !piece.getMoved()) {
                for(int i = c.getY() + dir; i != xcoord; i += dir) {
                    if(!table.movePieceTo(this, i, toY)) {
                    }
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public void drawPiece() {
        System.out.print(isWhite ? "♔" : "♚");
    }
}
