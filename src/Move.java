public class Move {
    public Coordinate oldCoords;
    public Coordinate newCoords;
    public boolean oldMoveStatus;
    public Piece movedPiece;
    public Piece attackedPiece;
    public Piece castledRook;
    public Coordinate oldRookCoords;
    public Piece promotedPiece;
    public Move(Coordinate oldCoords, Coordinate newCoords, boolean oldMoveStatus, Piece movedPiece,Piece attackedPiece) {
        this.oldCoords = oldCoords;
        this.newCoords = newCoords;
        this.oldMoveStatus = oldMoveStatus;
        this.movedPiece = movedPiece;
        this.attackedPiece = attackedPiece;
    }
}
