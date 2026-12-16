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
        else if(toY == c.getY() && !getMoved() && Math.abs(toX - c.getX()) == 2) {
            int dir = toX - c.getX() > 0 ? 1 : -1;
            int xcoord = dir == 1 ? c.getX() + 3 : c.getX() -4;
            Piece piece = table.getPieceAt(xcoord, c.getY());
            if(piece instanceof Rook && !piece.getMoved()) {
                for(int i = c.getX(); i != toX; i += dir) {
                    if(table.canBeAttacked(i, toY, isWhite)) return false;
                }
                for (int i = c.getX() + dir; i != xcoord; i += dir)
                    if (table.isTherePieceAt(i, c.getY())) return false;
                return true;
            }
        }
        return false;
    }

    @Override
    public void afterMove(Move m) {
        if (Math.abs(m.oldCoords.getX() - m.newCoords.getX()) == 2) {
            int dir = Integer.signum(m.newCoords.getX() - m.oldCoords.getX());
            Piece rook = table.getPieceAt(dir > 0 ? table.getColumn() - 1 : 0, c.getY());
            m.castledRook = rook;
            m.oldRookCoords = new Coordinate(rook.c.getX(), rook.c.getY());
            rook.setC(new Coordinate(m.newCoords.getX() - dir, c.getY()));
            rook.setMoved(true);
        }
    }

    @Override
    public void drawPiece() {
        System.out.print(isWhite ? "♔" : "♚");
    }
}
