import java.util.ArrayList;
import java.util.List;

public class Table {
    List<Piece> pieces = new ArrayList<Piece>();
    public List<Move> moves = new ArrayList<>();
    private int row;
    private int column;
    public boolean isWhiteTurn = true;
    private boolean isGameOver = false;

    private String gameResult = null;

    public boolean isGameOver() {
        return isGameOver;
    }
    public String getGameResult() {
        return gameResult;
    }
    public Table(int row, int column, boolean whiteTurn) {
        this.pieces.add(new Rook(new Coordinate(0, 0), false, this));
        this.pieces.add(new Knight(new Coordinate(1, 0), false, this));
        this.pieces.add(new Bishop(new Coordinate(2, 0), false, this));
        this.pieces.add(new Queen(new Coordinate(3, 0), false, this));
        this.pieces.add(new King(new Coordinate(4, 0), false, this, false));
        this.pieces.add(new Bishop(new Coordinate(5, 0), false, this));
        this.pieces.add(new Knight(new Coordinate(6, 0), false, this));
        this.pieces.add(new Rook(new Coordinate(7, 0), false, this));
        for (int y = 0; y < 8; y++) {
            this.pieces.add(new Pawn(new Coordinate(y, 1), false, this, false));
        }
        for (int y = 0; y < 8; y++) {
            this.pieces.add(new Pawn(new Coordinate(y, 6), true, this, false));
        }
        this.pieces.add(new Rook(new Coordinate(0, 7), true, this));
        this.pieces.add(new Knight(new Coordinate(1, 7), true, this));
        this.pieces.add(new Bishop(new Coordinate(2, 7), true, this));
        this.pieces.add(new Queen(new Coordinate(3, 7), true, this));
        this.pieces.add(new King(new Coordinate(4, 7), true, this, false));
        this.pieces.add(new Bishop(new Coordinate(5, 7), true, this));
        this.pieces.add(new Knight(new Coordinate(6, 7), true, this));
        this.pieces.add(new Rook(new Coordinate(7, 7), true, this));
        this.row = row;
        this.column = column;
        this.isWhiteTurn = whiteTurn;
    }
    int getRow() {
        return row;
    }
    int getColumn() {
        return column;
    }
    public boolean isTherePieceAt(int x, int y) {
        for (Piece piece : pieces) {
            if (piece.getC().getX() == x && piece.getC().getY() == y) {
                return true;
            }
        }
        return false;
    }

    public List<Coordinate> getAllMoves(Piece piece){
        List<Coordinate> moves = new ArrayList<>();
        for(int x=0; x<column; x++) {
            for(int y=0; y<row; y++) {
                if(simulateMove(piece, x, y)) {
                    moves.add(new Coordinate(x,y));
                }
            }
        }
        return moves;
    }

    public Piece getPieceAt(int x, int y) {
        if(x < 0 || x >= column || y < 0 || y >= row) {
            return null;
        }
        for (Piece piece : pieces) {
            if (piece.getC().getX() == x && piece.getC().getY() == y) {
                return piece;
            }
        }
        return null;
    }

    public boolean deleteAt(int x, int y) {
        for (Piece piece : pieces) {
            if (piece.getC().getX() == x && piece.getC().getY() == y) {
                pieces.remove(piece);
                return true;
            }
        }
        return false;
    }
    public boolean canBeAttacked(int x, int y, boolean isWhite){
        for(Piece piece : pieces) {
            if(piece.isWhite != isWhite && piece.canMove(x, y) ) return true;
        }
        return false;
    }

    public Move makeMove(Piece piece, int x, int y){
        return makeMove(piece, x, y,null);
    }

    public Move makeMove(Piece piece, int x, int y, Piece promotedPiece){
        Move newMove = new Move(new Coordinate(piece.getC().getX(),piece.getC().getY()), new Coordinate(x,y), piece.getMoved(), piece, getPieceAt(x,y));
        boolean deleted = deleteAt(x,y);
        newMove.promotedPiece = promotedPiece;
        piece.afterMove(newMove);
        piece.setC(new Coordinate(x, y));
        piece.setMoved(true);
        return newMove;
    }

    public void undoMove(Move m){
        m.movedPiece.setC(m.oldCoords);
        m.movedPiece.setMoved(m.oldMoveStatus);
        if(m.attackedPiece != null) {pieces.add(m.attackedPiece);}
        if(m.castledRook != null) {
            m.castledRook.setMoved(false);
            m.castledRook.setC(m.oldRookCoords);
        }
        if(m.promotedPiece != null) {
            pieces.remove(m.promotedPiece);
            pieces.add(m.movedPiece);
        }

    }

    public boolean simulateMove(Piece piece,int x,int y) {
        if(!piece.canMove(x,y)) {
            return false;
        }
        boolean isLegal = true;
        Move m = makeMove(piece, x, y);
        if(isInCheck(piece.isWhite)) isLegal = false;
        undoMove(m);
        return isLegal;
    }

    public Move movePieceTo(Piece piece, int toX, int toY) {
        return movePieceTo(piece, toX, toY, null);
    }

    public Move movePieceTo(Piece piece, int toX, int toY, Piece promotedPiece) {
        if(!simulateMove(piece, toX, toY)) {
            return null;
        }
        Move m = makeMove(piece, toX, toY, promotedPiece);
        moves.add(m);
        if(isCheckMate(!piece.isWhite)) {
            System.out.println((piece.isWhite ? "White" : "Black") + " wins by checkmate!");
            isGameOver = true;
            gameResult = (piece.isWhite ? "Világos" : "Sötét") + " nyert mattal!";
        }
        if(isItDraw(!piece.isWhite)) {
            System.out.println("It's a draw!");
            isGameOver = true;
            gameResult = "Döntetlen (patt)!";
        }
        isWhiteTurn = !isWhiteTurn;
        return m;
    }

    public void listPieces() {
        for (Piece piece : pieces) {
            System.out.println("Piece at (" + piece.getC().getX() + ", " + piece.getC().getY() + ")");
        }
    }

    public void drawTable() {
        javax.swing.SwingUtilities.invokeLater(() -> {
            javax.swing.JFrame frame = new javax.swing.JFrame("Chess Board");
            frame.setDefaultCloseOperation(javax.swing.JFrame.EXIT_ON_CLOSE);
            frame.setSize(800, 800);
            frame.add(new ChessBoardPanel(this));
            frame.setVisible(true);
        });
    }

    public boolean isInCheck(boolean isWhite) {
        Piece king = null;
        for(Piece piece : pieces) {
            if(piece instanceof King && piece.getIsWhite() == isWhite) {
                king = piece;
                break;
            }
        }
        if(king == null) return false;
        return canBeAttacked(king.getC().getX(), king.getC().getY(), isWhite);
    }

    public boolean hasAnyLegalMoves(boolean isWhite) {
        for(Piece piece :new ArrayList<>(pieces)) {
            if(piece.isWhite == isWhite && !getAllMoves(piece).isEmpty()) return false;
        }
        return true;
    }

    public boolean isItDraw(boolean isWhite) {
        if(isInCheck(isWhite)) return false;
        return hasAnyLegalMoves(isWhite);
    }

    public boolean isCheckMate(boolean isWhite){
        if(!isInCheck(isWhite)) return false;
        return hasAnyLegalMoves(isWhite);
    }
}
