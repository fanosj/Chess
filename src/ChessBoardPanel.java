import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class ChessBoardPanel extends JPanel {
    private Table table;
    private int squareSize;
    private int selectedX = -1;
    private int selectedY = -1;
    private List<Coordinate> highlightedSquares = new ArrayList<>();

    public ChessBoardPanel(Table table) {
        this.table = table;
        this.squareSize = getWidth() / table.getColumn();

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if(!table.isGameOver()) {
                    int x = e.getX() / squareSize;
                    int y = e.getY() / squareSize;

                    if (selectedX == -1) {
                        if (table.isTherePieceAt(x, y) && table.getPieceAt(x, y).isWhite == table.isWhiteTurn) {
                            highlightedSquares = table.getAllMoves(table.getPieceAt(x, y));
                            selectedX = x;
                            selectedY = y;
                        }
                    } else {
                        Piece piece = table.getPieceAt(selectedX, selectedY);
                        if (table.simulateMove(piece, x, y) && piece instanceof Pawn && (y == 0 || y == table.getRow() - 1)) {
                            String[] options = {"Vezér", "Bástya", "Futó", "Huszár"};
                            int choice = JOptionPane.showOptionDialog(
                                    ChessBoardPanel.this,
                                    "Mivé alakuljon a gyalog?",
                                    "Promóció",
                                    JOptionPane.DEFAULT_OPTION,
                                    JOptionPane.QUESTION_MESSAGE,
                                    null,
                                    options,
                                    options[0]);
                            Coordinate target = new Coordinate(x, y);
                            Piece promotedPiece = switch (choice) {
                                case 1 -> new Rook(target, piece.getIsWhite(), table);
                                case 2 -> new Bishop(target, piece.getIsWhite(), table);
                                case 3 -> new Knight(target, piece.getIsWhite(), table);
                                default -> new Queen(target, piece.getIsWhite(), table);
                            };
                            table.movePieceTo(piece, x, y, promotedPiece);
                        } else {
                            table.movePieceTo(piece, x, y);
                        }
                        highlightedSquares.clear();
                        selectedX = -1;
                        selectedY = -1;
                    }
                    repaint();
                    if(table.isGameOver()) {
                        SwingUtilities.invokeLater(() -> showGameOverDialog());
                    }
                }
            }
        });
    }

    private void showGameOverDialog() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel title = new JLabel("Vége a játéknak", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));

        JLabel result = new JLabel(table.getGameResult(), SwingConstants.CENTER);
        result.setFont(result.getFont().deriveFont(16f));

        panel.add(title, BorderLayout.NORTH);
        panel.add(result, BorderLayout.CENTER);

        JOptionPane.showMessageDialog(this, panel, "Játék vége", JOptionPane.PLAIN_MESSAGE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        squareSize = getWidth() / table.getColumn();

        for(int i = 0; i < table.getRow(); i++) {
            for(int j = 0; j < table.getColumn(); j++) {
                int x = i * squareSize;
                int y = j * squareSize;

                g.setColor((i + j) % 2 == 0 ? Color.WHITE : Color.GRAY);
                g.fillRect(x, y, squareSize, squareSize);
                g.setColor(Color.BLACK);
                g.drawRect(x, y, squareSize, squareSize);

                Piece piece = table.getPieceAt(i, j);
                if(piece != null) {
                    g.setColor(piece.getIsWhite() ? Color.WHITE : Color.BLACK);
                    g.fillOval(x + 5, y + 5, squareSize - 10, squareSize - 10);
                    g.setColor(piece.getIsWhite() ? Color.BLACK : Color.WHITE);
                    g.drawString(piece.getClass().getSimpleName().substring(0, 1), x + squareSize/2 - 5, y + squareSize/2 + 5);
                }

                if(selectedX == i && selectedY == j) {
                    g.setColor(new Color(0, 255, 0, 100));
                    g.fillRect(x, y, squareSize, squareSize);
                }
                for(Coordinate coord : highlightedSquares) {
                    if (coord.getX() == i && coord.getY() == j) {
                        g.setColor(new Color(255, 255, 0, 100));
                        g.fillRect(x, y, squareSize, squareSize);
                    }
                }
            }
        }
    }
}
