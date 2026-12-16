public class Pawn extends Piece {
    public Pawn(Coordinate c, Boolean isWhite,Table table, boolean moved) {
        super(c, isWhite,table);
    }
    @Override
    public boolean canMove(int toX, int toY) {
        int direction = isWhite ? -1 : 1;
        Move m = table.moves.isEmpty() ? null : table.moves.getLast();
        if(toX == c.getX() && (toY-c.getY() == direction || (toY - c.getY() == 2*direction && !moved))) {
            int toYcopy = toY;
            while(toYcopy != c.getY()) {
                if(table.isTherePieceAt(c.getX(), toYcopy)) return false;
                toYcopy -= direction;
            }
            return true;
        }
        else if(table.isTherePieceAt(toX,toY) && toY-c.getY() == direction && Math.abs(toX-c.getX()) == 1 && isWhite != table.getPieceAt(toX,toY).isWhite) {
            return true;
        }
        else if(m != null && m.movedPiece instanceof Pawn && Math.abs(m.oldCoords.getY() - m.newCoords.getY()) == 2
                && c.getY() == m.newCoords.getY() && Math.abs(c.getX() - m.newCoords.getX()) == 1
                && isWhite != m.movedPiece.isWhite && toX == m.newCoords.getX() && toY == m.newCoords.getY() + direction) {
            return true;
        }
        return false;
    }

    @Override
    public void afterMove(Move m){
        if (m.oldCoords.getX() != m.newCoords.getX() && m.attackedPiece == null) {
            Piece captured = table.getPieceAt(m.newCoords.getX(), m.oldCoords.getY());
            table.pieces.remove(captured);
            m.attackedPiece = captured;
        }
        if(m.promotedPiece != null) {
            Piece p = m.promotedPiece;
            p.setMoved(true);
            p.setC(m.newCoords);
            table.pieces.add(p);
            table.pieces.remove(this);
        }
    }
    @Override
    public void drawPiece() {
        System.out.print(isWhite ? "♙" : "♟");
    }
}
