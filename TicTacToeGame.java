import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class TicTacToeGame extends JFrame implements KeyListener {
    private GameButton[][] buttons;
    private char currentPlayer;
    private int playerXWins;
    private int playerOWins;
    private JLabel playerXLabel;
    private JLabel playerOLabel;
    private JLabel currentPlayerLabel;
    private String playerXName;
    private String playerOName;
    private boolean isFullScreen = false;
    private Dimension normalSize = new Dimension(500, 650);
    private Point normalLocation;
    
    // Clean, modern colors
    private static final Color BACKGROUND = new Color(45, 45, 55);
    private static final Color CARD_BACKGROUND = new Color(60, 60, 70);
    private static final Color BUTTON_BACKGROUND = new Color(70, 70, 80);
    private static final Color ACCENT_BLUE = new Color(100, 150, 255);
    private static final Color ACCENT_RED = new Color(255, 100, 120);
    private static final Color TEXT_PRIMARY = new Color(240, 240, 240);
    private static final Color TEXT_SECONDARY = new Color(180, 180, 190);
    private static final Color BORDER_COLOR = new Color(120, 120, 130);
    private static final Color HOVER_COLOR = new Color(90, 90, 100);

    // Custom button class
    class GameButton extends JButton {
        private boolean isHovered = false;

        public GameButton() {
            super("");
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setFont(new Font("Arial", Font.BOLD, 48));
            setPreferredSize(new Dimension(120, 120));
            
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (getText().isEmpty()) {
                        isHovered = true;
                        repaint();
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    isHovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();

            // Background
            Color bgColor = isHovered && getText().isEmpty() ? HOVER_COLOR : BUTTON_BACKGROUND;
            g2d.setColor(bgColor);
            g2d.fillRoundRect(2, 2, width - 4, height - 4, 12, 12);

            // Border
            g2d.setColor(BORDER_COLOR);
            g2d.setStroke(new BasicStroke(2));
            g2d.drawRoundRect(2, 2, width - 4, height - 4, 12, 12);

            // Text - scale font based on button size
            if (!getText().isEmpty()) {
                Font scaledFont = getFont().deriveFont((float) Math.min(width, height) * 0.4f);
                g2d.setFont(scaledFont);
                
                FontMetrics fm = g2d.getFontMetrics();
                int textX = (width - fm.stringWidth(getText())) / 2;
                int textY = (height + fm.getAscent()) / 2 - 5;

                Color textColor = getText().equals("X") ? ACCENT_BLUE : ACCENT_RED;
                g2d.setColor(textColor);
                g2d.drawString(getText(), textX, textY);
            }

            g2d.dispose();
        }
    }

    public TicTacToeGame() {
        setupLookAndFeel();
        getPlayerNames();
        
        setTitle("Tic Tac Toe - " + playerXName + " vs " + playerOName + " (Press F11 for fullscreen)");
        setSize(normalSize);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true); // Allow resizing
        
        // Add key listener for fullscreen toggle
        addKeyListener(this);
        setFocusable(true);
        
        getContentPane().setBackground(BACKGROUND);

        buttons = new GameButton[3][3];
        currentPlayer = 'X';
        playerXWins = 0;
        playerOWins = 0;

        initializeComponents();
        setupUI();
        
        // Start in fullscreen by default
        SwingUtilities.invokeLater(() -> toggleFullScreen());
    }

    private void setupLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException | InstantiationException | 
                 IllegalAccessException | UnsupportedLookAndFeelException e) {
            System.err.println("Could not set system look and feel: " + e.getMessage());
        }
    }

    private void toggleFullScreen() {
        if (!isFullScreen) {
            // Save current state
            normalSize = getSize();
            normalLocation = getLocation();
            
            // Enter fullscreen
            dispose();
            setUndecorated(true);
            setExtendedState(JFrame.MAXIMIZED_BOTH);
            setVisible(true);
            isFullScreen = true;
            
            // Update title in status
            updateCurrentPlayerLabel();
        } else {
            // Exit fullscreen
            dispose();
            setUndecorated(false);
            setExtendedState(JFrame.NORMAL);
            setSize(normalSize);
            if (normalLocation != null) {
                setLocation(normalLocation);
            } else {
                setLocationRelativeTo(null);
            }
            setVisible(true);
            isFullScreen = false;
        }
        
        // Ensure focus for key events
        requestFocus();
    }

    // KeyListener implementation
    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_F11 || e.getKeyCode() == KeyEvent.VK_ESCAPE) {
            toggleFullScreen();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {}

    @Override
    public void keyTyped(KeyEvent e) {}

    private void getPlayerNames() {
        // Set dialog colors
        UIManager.put("OptionPane.background", CARD_BACKGROUND);
        UIManager.put("OptionPane.foreground", TEXT_PRIMARY);
        UIManager.put("Panel.background", CARD_BACKGROUND);
        UIManager.put("TextField.background", BUTTON_BACKGROUND);
        UIManager.put("TextField.foreground", TEXT_PRIMARY);
        
        playerXName = JOptionPane.showInputDialog(
            this, 
            "Enter name for Player X:", 
            "Player Setup", 
            JOptionPane.QUESTION_MESSAGE
        );
        if (playerXName == null || playerXName.trim().isEmpty()) {
            playerXName = "Player X";
        }

        playerOName = JOptionPane.showInputDialog(
            this, 
            "Enter name for Player O:", 
            "Player Setup", 
            JOptionPane.QUESTION_MESSAGE
        );
        if (playerOName == null || playerOName.trim().isEmpty()) {
            playerOName = "Player O";
        }
    }

    private void initializeComponents() {
        playerXLabel = createLabel(playerXName + ": 0", ACCENT_BLUE, 16);
        playerOLabel = createLabel(playerOName + ": 0", ACCENT_RED, 16);
        currentPlayerLabel = createLabel("Current Turn: " + playerXName, TEXT_PRIMARY, 18);
    }

    private JLabel createLabel(String text, Color color, int fontSize) {
        JLabel label = new JLabel(text, JLabel.CENTER);
        label.setForeground(color);
        label.setFont(new Font("Arial", Font.BOLD, fontSize));
        return label;
    }

    private void setupUI() {
        setLayout(new BorderLayout(10, 10));
        
        // Header panel
        JPanel headerPanel = new JPanel(new BorderLayout(10, 10));
        headerPanel.setBackground(BACKGROUND);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        
        JLabel titleLabel = createLabel("Tic Tac Toe", TEXT_PRIMARY, 24);
        
        JPanel scoresPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        scoresPanel.setBackground(BACKGROUND);
        
        JPanel playerXPanel = createInfoPanel(playerXLabel);
        JPanel playerOPanel = createInfoPanel(playerOLabel);
        
        scoresPanel.add(playerXPanel);
        scoresPanel.add(playerOPanel);
        
        JPanel currentPanel = createInfoPanel(currentPlayerLabel);
        
        headerPanel.add(titleLabel, BorderLayout.NORTH);
        headerPanel.add(scoresPanel, BorderLayout.CENTER);
        headerPanel.add(currentPanel, BorderLayout.SOUTH);
        
        // Game panel - use BorderLayout to center the grid
        JPanel gameContainer = new JPanel(new BorderLayout());
        gameContainer.setBackground(BACKGROUND);
        
        JPanel gamePanel = new JPanel(new GridLayout(3, 3, 8, 8));
        gamePanel.setBackground(BACKGROUND);
        gamePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Set maximum size to prevent buttons from getting too large
        gamePanel.setMaximumSize(new Dimension(600, 600));
        
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                buttons[i][j] = new GameButton();
                setupButtonEvents(buttons[i][j], i, j);
                gamePanel.add(buttons[i][j]);
            }
        }
        
        gameContainer.add(gamePanel, BorderLayout.CENTER);

        // Bottom panel
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        bottomPanel.setBackground(BACKGROUND);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        
        JButton newGameBtn = createButton("New Game", ACCENT_BLUE);
        newGameBtn.addActionListener(e -> resetGame());
        
        JButton resetScoresBtn = createButton("Reset Scores", ACCENT_RED);
        resetScoresBtn.addActionListener(e -> resetWinCounts());

        JButton changeNamesBtn = createButton("Change Names", TEXT_SECONDARY);
        changeNamesBtn.addActionListener(e -> changePlayerNames());
        
        JButton fullscreenBtn = createButton("Toggle Fullscreen (F11)", ACCENT_BLUE);
        fullscreenBtn.addActionListener(e -> toggleFullScreen());

        bottomPanel.add(newGameBtn);
        bottomPanel.add(resetScoresBtn);
        bottomPanel.add(changeNamesBtn);
        bottomPanel.add(fullscreenBtn);

        add(headerPanel, BorderLayout.NORTH);
        add(gameContainer, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JPanel createInfoPanel(JLabel label) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CARD_BACKGROUND);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        panel.add(label, BorderLayout.CENTER);
        return panel;
    }

    private JButton createButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(CARD_BACKGROUND);
        button.setForeground(color);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color, 1),
            BorderFactory.createEmptyBorder(8, 16, 8, 16)
        ));
        button.setFocusPainted(false);
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(HOVER_COLOR);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(CARD_BACKGROUND);
            }
        });
        
        return button;
    }

    private void setupButtonEvents(GameButton button, int row, int col) {
        button.addActionListener(e -> {
            buttonClicked(row, col);
            // Maintain focus for keyboard events
            requestFocus();
        });
    }

    private void changePlayerNames() {
        getPlayerNames();
        updateLabels();
        updateCurrentPlayerLabel();
        setTitle("Tic Tac Toe - " + playerXName + " vs " + playerOName + " (Press F11 for fullscreen)");
    }

    private void updateLabels() {
        playerXLabel.setText(playerXName + ": " + playerXWins);
        playerOLabel.setText(playerOName + ": " + playerOWins);
    }

    private void updateCurrentPlayerLabel() {
        String currentName = (currentPlayer == 'X') ? playerXName : playerOName;
        String modeText = isFullScreen ? " (Fullscreen - ESC to exit)" : " (F11 for fullscreen)";
        currentPlayerLabel.setText("Current Turn: " + currentName + modeText);
    }

    private void buttonClicked(int row, int col) {
        if (buttons[row][col].getText().equals("")) {
            buttons[row][col].setText(String.valueOf(currentPlayer));

            if (checkWin(row, col)) {
                String winnerName = (currentPlayer == 'X') ? playerXName : playerOName;
                
                JOptionPane.showMessageDialog(this, 
                    winnerName + " wins!",
                    "Game Over",
                    JOptionPane.INFORMATION_MESSAGE);
                updateWinCount();
                resetGame();
                
            } else if (isBoardFull()) {
                JOptionPane.showMessageDialog(this, 
                    "It's a draw!",
                    "Game Over",
                    JOptionPane.INFORMATION_MESSAGE);
                resetGame();
            } else {
                currentPlayer = (currentPlayer == 'X') ? 'O' : 'X';
                updateCurrentPlayerLabel();
            }
        }
    }

    private boolean checkWin(int row, int col) {
        return checkRowWin(row) || checkColWin(col) || checkDiagonalWin();
    }

    private boolean checkRowWin(int row) {
        return buttons[row][0].getText().equals(String.valueOf(currentPlayer)) &&
               buttons[row][1].getText().equals(String.valueOf(currentPlayer)) &&
               buttons[row][2].getText().equals(String.valueOf(currentPlayer));
    }

    private boolean checkColWin(int col) {
        return buttons[0][col].getText().equals(String.valueOf(currentPlayer)) &&
               buttons[1][col].getText().equals(String.valueOf(currentPlayer)) &&
               buttons[2][col].getText().equals(String.valueOf(currentPlayer));
    }

    private boolean checkDiagonalWin() {
        boolean mainDiag = buttons[0][0].getText().equals(String.valueOf(currentPlayer)) &&
                          buttons[1][1].getText().equals(String.valueOf(currentPlayer)) &&
                          buttons[2][2].getText().equals(String.valueOf(currentPlayer));
        
        boolean antiDiag = buttons[0][2].getText().equals(String.valueOf(currentPlayer)) &&
                          buttons[1][1].getText().equals(String.valueOf(currentPlayer)) &&
                          buttons[2][0].getText().equals(String.valueOf(currentPlayer));
        
        return mainDiag || antiDiag;
    }

    private boolean isBoardFull() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (buttons[i][j].getText().equals("")) {
                    return false;
                }
            }
        }
        return true;
    }

    private void updateWinCount() {
        if (currentPlayer == 'X') {
            playerXWins++;
        } else {
            playerOWins++;
        }
        updateLabels();
    }

    private void resetGame() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                buttons[i][j].setText("");
                buttons[i][j].repaint();
            }
        }
        currentPlayer = 'X';
        updateCurrentPlayerLabel();
        // Maintain focus after reset
        requestFocus();
    }

    private void resetWinCounts() {
        playerXWins = 0;
        playerOWins = 0;
        updateLabels();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new TicTacToeGame().setVisible(true);
        });
    }
}