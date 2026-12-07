package gui;

// Board.java — the game window and the board panel.
// GameWindow builds the frame (HUD, buttons, on-screen D-pad, keys,
// pause, game-over dialog) and drives the timer. Board draws the
// board: checkerboard floor, walls, rocks, apple, shield, and the snake
// gliding smoothly between cells. Both talk to GuiEngine only.

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.WindowConstants;
import static gui.GuiMain.*;

// -------------------------------------------------------- game window
class GameWindow {
        private final User user;
        private final Level level;
        private Progress progress;
        private final GuiMain app;
        private final GuiEngine engine;
        private JFrame frame;
        private Board board;
        private Timer timer;
        private boolean paused = false;
        private boolean finished = false;
        private JLabel scoreLabel;
        private JLabel applesLabel;
        private JLabel movesLabel;
        private JLabel timeLabel;
        private JLabel shieldLabel;
        private JLabel messageLabel;

        GameWindow(User user, Level level, Progress progress, GuiMain app) {
            this.user = user;
            this.level = level;
            this.progress = progress;
            this.app = app;
            this.engine = new GuiEngine(user, level, progress);
            this.engine.reset();
        }

        void open() {
            frame = new JFrame("SNAKE GAME");
            styleFrame(frame, "LEVEL " + level.getNumber());
            frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

            JPanel root = new JPanel(new GridBagLayout());
            root.setBackground(BG);
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 0; c.fill = GridBagConstraints.HORIZONTAL; c.insets = new Insets(4, 8, 4, 8);

            JPanel hud = new JPanel(new GridLayout(2, 4, 8, 2));
            hud.setBackground(PANEL);
            hud.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(LIME, 3),
                    BorderFactory.createEmptyBorder(8, 12, 8, 12)));
            scoreLabel = label("SCORE: 0", 13, TEXT);
            applesLabel = label("APPLES: 0/" + level.getApplesNeeded(), 13, TEXT);
            movesLabel = label("MOVES: UNLIMITED", 13, TEXT);
            timeLabel = label("TIME: 120s", 13, TEXT);
            JLabel playerLabel = label("PLAYER: " + user.getName().toUpperCase(), 12, MUTED);
            JLabel levelLabel = label("LEVEL " + level.getNumber() + ": " + level.describe().toUpperCase(), 12, MUTED);
            shieldLabel = label("", 12, CYAN);
            JLabel controlsLabel = label("WASD / ARROWS - P PAUSE - B MENU - Q QUIT", 11, MUTED);
            hud.add(playerLabel); hud.add(levelLabel); hud.add(shieldLabel); hud.add(controlsLabel);
            hud.add(scoreLabel); hud.add(applesLabel); hud.add(movesLabel); hud.add(timeLabel);
            c.gridy = 0; root.add(hud, c);

            board = new Board(engine);
            board.setBorder(BorderFactory.createLineBorder(WALL, 4));
            // Do NOT stretch the board: it is exactly 30x15 cells, and
            // stretching it would leave a blank strip on the right.
            c.fill = GridBagConstraints.NONE;
            c.gridy = 1; root.add(board, c);
            c.fill = GridBagConstraints.HORIZONTAL;

            messageLabel = label("EAT " + level.getApplesNeeded() + " APPLES TO CLEAR THE LEVEL!", 12, GOLD);
            messageLabel.setHorizontalAlignment(SwingConstants.CENTER);
            c.gridy = 2; root.add(messageLabel, c);

            JPanel bottom = new JPanel(new GridBagLayout());
            bottom.setBackground(BG);
            GridBagConstraints b = new GridBagConstraints();
            b.insets = new Insets(2, 4, 2, 4);
            JButton pauseBtn = pixelButton("Pause (P)", CYAN);
            JButton menuBtn = pixelButton("Menu (B)", CYAN);
            JButton quitBtn = pixelButton("Quit (Q)", RED);
            pauseBtn.addActionListener(e -> togglePause());
            menuBtn.addActionListener(e -> backToMenu());
            quitBtn.addActionListener(e -> System.exit(0));
            b.gridx = 0; bottom.add(pauseBtn, b);
            b.gridx = 1; bottom.add(menuBtn, b);
            b.gridx = 2; bottom.add(quitBtn, b);
            // On-screen D-pad, for mouse-only play and demos.
            JPanel dpad = new JPanel(new GridBagLayout());
            dpad.setBackground(BG);
            GridBagConstraints d = new GridBagConstraints();
            d.insets = new Insets(1, 1, 1, 1);
            JButton up = pixelButton("^", LIME); JButton down = pixelButton("v", LIME);
            JButton left = pixelButton("<", LIME); JButton right = pixelButton(">", LIME);
            up.addActionListener(e -> { engine.getMovement().changeDirection("w"); board.requestFocusInWindow(); });
            down.addActionListener(e -> { engine.getMovement().changeDirection("s"); board.requestFocusInWindow(); });
            left.addActionListener(e -> { engine.getMovement().changeDirection("a"); board.requestFocusInWindow(); });
            right.addActionListener(e -> { engine.getMovement().changeDirection("d"); board.requestFocusInWindow(); });
            d.gridx = 1; d.gridy = 0; dpad.add(up, d);
            d.gridx = 0; d.gridy = 1; dpad.add(left, d);
            d.gridx = 1; d.gridy = 1; dpad.add(down, d);
            d.gridx = 2; d.gridy = 1; dpad.add(right, d);
            b.gridx = 3; b.insets = new Insets(2, 20, 2, 4); bottom.add(dpad, b);
            c.gridy = 3; root.add(bottom, c);

            frame.add(root);
            frame.pack();
            frame.setLocationRelativeTo(null);
            bindKeys();
            // Close the old window BEFORE showing this one, so two windows
            // never sit on top of each other, even for a moment.
            if (app.currentFrame != null) app.currentFrame.dispose();
            app.currentFrame = frame;
            frame.setVisible(true);
            frame.toFront();
            board.requestFocusInWindow();
            startTimer();
        }

        private void bindKeys() {
            // WHEN_IN_FOCUSED_WINDOW so keys work even after clicking a button.
            board.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("W"), "up");
            board.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_W, 0), "up");
            board.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_S, 0), "down");
            board.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_A, 0), "left");
            board.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_D, 0), "right");
            board.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_P, 0), "pause");
            board.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_B, 0), "menu");
            board.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_Q, 0), "quit");
            board.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("S"), "down");
            board.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("A"), "left");
            board.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("D"), "right");
            board.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0), "up");
            board.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0), "down");
            board.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), "left");
            board.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), "right");
            board.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("P"), "pause");
            board.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(" "), "pause");
            board.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "pause");
            board.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("B"), "menu");
            board.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("Q"), "quit");
            board.getActionMap().put("up", new MoveAction("w"));
            board.getActionMap().put("down", new MoveAction("s"));
            board.getActionMap().put("left", new MoveAction("a"));
            board.getActionMap().put("right", new MoveAction("d"));
            board.getActionMap().put("pause", new javax.swing.AbstractAction() {
                private static final long serialVersionUID = 1L;
                @Override public void actionPerformed(java.awt.event.ActionEvent e) { togglePause(); }
            });
            board.getActionMap().put("menu", new javax.swing.AbstractAction() {
                private static final long serialVersionUID = 1L;
                @Override public void actionPerformed(java.awt.event.ActionEvent e) { backToMenu(); }
            });
            board.getActionMap().put("quit", new javax.swing.AbstractAction() {
                private static final long serialVersionUID = 1L;
                @Override public void actionPerformed(java.awt.event.ActionEvent e) { System.exit(0); }
            });
        }

        private class MoveAction extends javax.swing.AbstractAction {
            private static final long serialVersionUID = 1L;
            private final String key;
            MoveAction(String key) { this.key = key; }
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                if (!paused && !finished) engine.getMovement().changeDirection(key);
            }
        }

        private void startTimer() {
            timer = new Timer(engine.tickDelayMillis(), e -> tick());
            timer.start();
        }

        private void tick() {
            if (paused || finished) return;
            if (engine.checkTimeLimit()) { endRound(); return; }
            board.snapshotBeforeStep();
            engine.step();
            board.afterStep();
            updateHud();
            if (engine.getScore().isGameOver()) endRound();
        }

        private void updateHud() {
            Score s = engine.getScore();
            scoreLabel.setText("SCORE: " + s.getPoints());
            applesLabel.setText("APPLES: " + s.getApples() + "/" + level.getApplesNeeded());
            movesLabel.setText("MOVES: " + (s.hasMoveLimit() ? String.valueOf(s.getMovesLeft()) : "UNLIMITED"));
            long left = engine.secondsLeft();
            timeLabel.setText("TIME: " + left + "s");
            timeLabel.setForeground(left <= 20 ? RED : TEXT);
            shieldLabel.setText(s.hasShield() ? "[ SHIELD ON ]" : "");
            PowerUp pu = engine.getPowerUp();
            String msg = engine.getMessage();
            if (pu != null) msg += "   |   ON BOARD: S = SHIELD (GONE IN " + pu.getLifeLeft() + " MOVES)";
            messageLabel.setText(msg.toUpperCase());
        }

        private void togglePause() {
            if (finished) return;
            paused = !paused;
            if (paused) {
                if (timer != null) timer.stop();
                showPauseDialog();
            } else {
                if (timer != null) timer.start();
                board.requestFocusInWindow();
            }
        }

        private void showPauseDialog() {
            JDialog d = new JDialog(frame, "PAUSED", true);
            d.getContentPane().setBackground(BG);
            JLabel t = label("PAUSED", 20, LIME);
            t.setHorizontalAlignment(SwingConstants.CENTER);
            JButton resume = pixelButton("Resume");
            JButton menu = pixelButton("Back to Main Menu", CYAN);
            JButton quit = pixelButton("Quit", RED);
            resume.addActionListener(e -> { d.dispose(); paused = false; if (timer != null) timer.start(); board.requestFocusInWindow(); });
            menu.addActionListener(e -> { d.dispose(); backToMenu(); });
            quit.addActionListener(e -> System.exit(0));
            JPanel root = new JPanel(new GridBagLayout());
            root.setBackground(BG);
            root.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 0; c.fill = GridBagConstraints.HORIZONTAL; c.insets = new Insets(6, 6, 6, 6);
            c.gridy = 0; root.add(t, c);
            c.gridy = 1; root.add(resume, c);
            c.gridy = 2; root.add(menu, c);
            c.gridy = 3; root.add(quit, c);
            d.add(root);
            d.pack();
            d.setLocationRelativeTo(frame);
            d.setVisible(true);
            // If the dialog was closed without Resume, stay paused.
            if (paused && timer != null && !timer.isRunning() && !finished) {
                // keep paused; the timer restarts only from Resume.
            }
        }

        private void backToMenu() {
            if (timer != null) timer.stop();
            finished = true;
            frame.dispose();
            app.backToMenu();
        }

        private void endRound() {
            if (finished) return;
            finished = true;
            if (timer != null) timer.stop();
            board.afterStep();
            updateHud();
            Score s = engine.getScore();
            int stars = engine.starsForRound();
            engine.save(stars);
            try {
                progress = Progress.load(user);
            } catch (IOException ignored) {
            }
            app.currentProgress = progress;
            showGameOverDialog(s, stars);
        }

        private void showGameOverDialog(Score s, int stars) {
            JDialog d = new JDialog(frame, s.isWon() ? "LEVEL COMPLETE" : "GAME OVER", true);
            d.getContentPane().setBackground(BG);
            boolean hasNext = s.isWon() && level.getNumber() < Level.COUNT;
            JLabel title = label(s.isWon() ? "LEVEL COMPLETE!" : "GAME OVER", 20, s.isWon() ? LIME : RED);
            title.setHorizontalAlignment(SwingConstants.CENTER);
            JLabel reason = label(s.getReason().toUpperCase(), 12, TEXT);
            reason.setHorizontalAlignment(SwingConstants.CENTER);
            JLabel finalScore = label("FINAL SCORE: " + s.getPoints() + "   MOVES: " + s.getMoves(), 13, TEXT);
            finalScore.setHorizontalAlignment(SwingConstants.CENTER);
            JLabel starsLabel = label(s.isWon()
                    ? "STARS: " + StarRating.showGui(stars) + "  " + StarRating.show(stars)
                    : "STARS: " + StarRating.showGui(0), 14, GOLD);
            starsLabel.setHorizontalAlignment(SwingConstants.CENTER);
            JLabel champ = label(level.getNumber() == Level.COUNT && s.isWon() && !s.isPartialClear()
                    ? "YOU CLEARED ALL LEVELS - SNAKE GAME CHAMPION!" : " ", 12, GOLD);
            champ.setHorizontalAlignment(SwingConstants.CENTER);
            JLabel guest = label(user instanceof GuestUser ? "(GUEST SCORES AND PROGRESS ARE NOT SAVED.)" : " ", 11, MUTED);
            guest.setHorizontalAlignment(SwingConstants.CENTER);

            JButton nextBtn = hasNext ? pixelButton("Next Level") : null;
            JButton againBtn = pixelButton(s.isWon() ? "Replay Level" : "Play Again");
            JButton menuBtn = pixelButton("Back to Main Menu", CYAN);
            JButton quitBtn = pixelButton("Quit", RED);
            if (nextBtn != null) nextBtn.addActionListener(e -> {
                d.dispose(); frame.dispose(); app.showGame(Level.of(level.getNumber() + 1));
            });
            againBtn.addActionListener(e -> { d.dispose(); frame.dispose(); app.showGame(level); });
            menuBtn.addActionListener(e -> { d.dispose(); frame.dispose(); app.backToMenu(); });
            quitBtn.addActionListener(e -> System.exit(0));

            JPanel root = new JPanel(new GridBagLayout());
            root.setBackground(BG);
            root.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 0; c.fill = GridBagConstraints.HORIZONTAL; c.insets = new Insets(5, 5, 5, 5);
            int row = 0;
            c.gridy = row++; root.add(title, c);
            c.gridy = row++; root.add(reason, c);
            c.gridy = row++; root.add(finalScore, c);
            c.gridy = row++; root.add(starsLabel, c);
            c.gridy = row++; root.add(champ, c);
            c.gridy = row++; root.add(guest, c);
            if (nextBtn != null) { c.gridy = row++; root.add(nextBtn, c); }
            c.gridy = row++; root.add(againBtn, c);
            c.gridy = row++; root.add(menuBtn, c);
            c.gridy = row++; root.add(quitBtn, c);
            d.add(root);
            d.pack();
            d.setLocationRelativeTo(frame);
            d.setVisible(true);
        }
    }

    
// -------------------------------------------------------- board panel
class Board extends JPanel {
        private static final long serialVersionUID = 1L;
        static final int CELL = 24;
        private final GuiEngine engine;
        private java.util.List<Position> prevBody = new ArrayList<>();
        private long lastTickAt = System.currentTimeMillis();
        private final Timer repaintTimer;

        Board(GuiEngine engine) {
            this.engine = engine;
            setPreferredSize(new Dimension(GuiEngine.W * CELL, GuiEngine.H * CELL));
            setBackground(BOARD_A);
            setFocusable(true);
            snapshotFromEngine();
            repaintTimer = new Timer(30, e -> repaint());
            repaintTimer.start();
        }

        @Override
        public void removeNotify() {
            // The 30 ms repaint timer belongs to this board only. Without
            // this, every game window ever opened keeps repainting forever.
            repaintTimer.stop();
            super.removeNotify();
        }

        void snapshotFromEngine() {
            prevBody = copyBody(engine.getSnake().getBody());
        }

        void snapshotBeforeStep() {
            prevBody = copyBody(engine.getSnake().getBody());
            lastTickAt = System.currentTimeMillis();
        }

        void afterStep() {
            lastTickAt = System.currentTimeMillis();
            repaint();
        }

        private java.util.List<Position> copyBody(java.util.List<Position> body) {
            java.util.List<Position> copy = new ArrayList<>();
            for (Position p : body) copy.add(new Position(p.x, p.y));
            return copy;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            // Checkerboard floor.
            for (int y = 0; y < GuiEngine.H; y++) {
                for (int x = 0; x < GuiEngine.W; x++) {
                    g.setColor((x + y) % 2 == 0 ? BOARD_A : BOARD_B);
                    g.fillRect(x * CELL, y * CELL, CELL, CELL);
                }
            }
            // Walls: solid blocks with a lighter top pixel row.
            g.setColor(WALL);
            for (int x = 0; x < GuiEngine.W; x++) {
                g.fillRect(x * CELL, 0, CELL, CELL);
                g.fillRect(x * CELL, (GuiEngine.H - 1) * CELL, CELL, CELL);
            }
            for (int y = 0; y < GuiEngine.H; y++) {
                g.fillRect(0, y * CELL, CELL, CELL);
                g.fillRect((GuiEngine.W - 1) * CELL, y * CELL, CELL, CELL);
            }
            g.setColor(WALL_TOP);
            for (int x = 0; x < GuiEngine.W; x++) g.fillRect(x * CELL, 0, CELL, 3);
            for (int y = 0; y < GuiEngine.H; y++) g.fillRect(0, y * CELL, 3, CELL);

            // Rocks.
            for (Obstacle o : engine.getObstacles()) {
                Position p = o.getPosition();
                int px = p.x * CELL, py = p.y * CELL;
                g.setColor(ROCK);
                g.fillRect(px + 2, py + 2, CELL - 4, CELL - 4);
                g.setColor(new Color(0x61, 0x61, 0x61));
                g.fillRect(px + 5, py + 5, 5, 5);
                g.fillRect(px + 14, py + 13, 5, 5);
                g.setColor(Color.WHITE);
                g.fillRect(px + 4, py + 3, 6, 2);
            }

            // Apple: chunky red square, white shine pixel, dark base.
            Apple apple = engine.getApple();
            if (apple != null) {
                Position p = apple.getPosition();
                int px = p.x * CELL, py = p.y * CELL;
                g.setColor(APPLE);
                g.fillRect(px + 4, py + 4, CELL - 8, CELL - 8);
                g.setColor(Color.WHITE);
                g.fillRect(px + 6, py + 6, 5, 5);
                g.setColor(new Color(0xB7, 0x1C, 0x1C));
                g.fillRect(px + 4, py + CELL - 7, CELL - 8, 3);
                g.setColor(new Color(0x2E, 0x7D, 0x32));
                g.fillRect(px + 11, py + 1, 3, 4);
            }

            // Shield power-up: cyan square, white pixel S.
            PowerUp pu = engine.getPowerUp();
            if (pu != null) {
                Position p = pu.getPosition();
                int px = p.x * CELL, py = p.y * CELL;
                g.setColor(CYAN);
                g.fillRect(px + 3, py + 3, CELL - 6, CELL - 6);
                g.setColor(Color.WHITE);
                g.setFont(pixelFont(15));
                g.drawString("S", px + 7, py + 18);
            }

            // Snake: smooth glide between cells (logic still moves one
            // whole cell per tick — only the drawing is smooth), chunky
            // square segments, bright head fading to a dark tail.
            java.util.List<Position> body = engine.getSnake().getBody();
            float alpha = Math.min(1f, (System.currentTimeMillis() - lastTickAt)
                    / (float) engine.tickDelayMillis());
            int dx = engine.getMovement().getDx();
            int dy = engine.getMovement().getDy();
            for (int i = body.size() - 1; i >= 0; i--) {
                Position curr = body.get(i);
                Position prev = prevBody.isEmpty() ? curr
                        : i < prevBody.size() ? prevBody.get(i)
                        : prevBody.get(prevBody.size() - 1);
                float fx = prev.x + (curr.x - prev.x) * alpha;
                float fy = prev.y + (curr.y - prev.y) * alpha;
                int px = Math.round(fx * CELL);
                int py = Math.round(fy * CELL);
                float t = body.size() <= 1 ? 0 : (float) i / (body.size() - 1);
                Color col = blend(HEAD, TAIL, t);
                if (i == 0 && engine.isDead()) col = RED;
                g.setColor(col);
                g.fillRect(px + 1, py + 1, CELL - 2, CELL - 2);
                g.setColor(new Color(0x0A, 0x1F, 0x0A));
                g.drawRect(px + 1, py + 1, CELL - 3, CELL - 3);
                if (i == 0) {
                    if (engine.isDead()) {
                        // X eyes when dead.
                        g.setColor(Color.WHITE);
                        g.drawLine(px + 6, py + 6, px + 11, py + 11);
                        g.drawLine(px + 11, py + 6, px + 6, py + 11);
                        g.drawLine(px + 13, py + 6, px + 18, py + 11);
                        g.drawLine(px + 18, py + 6, px + 13, py + 11);
                    } else {
                        // Two white pixel eyes looking in the travel direction.
                        int ex = dx != 0 ? (dx > 0 ? 6 : -6) : 0;
                        int ey = dy != 0 ? (dy > 0 ? 6 : -6) : 0;
                        int ox = dy != 0 ? 5 : 0;
                        int oy = dx != 0 ? 5 : 0;
                        g.setColor(Color.WHITE);
                        g.fillRect(px + 12 + ex - ox - 3, py + 12 + ey - oy - 3, 6, 6);
                        g.fillRect(px + 12 + ex + ox - 3, py + 12 + ey + oy - 3, 6, 6);
                        g.setColor(Color.BLACK);
                        g.fillRect(px + 12 + ex - ox - 1 + (dx > 0 ? 1 : dx < 0 ? -1 : 0),
                                py + 12 + ey - oy - 1 + (dy > 0 ? 1 : dy < 0 ? -1 : 0), 2, 2);
                        g.fillRect(px + 12 + ex + ox - 1 + (dx > 0 ? 1 : dx < 0 ? -1 : 0),
                                py + 12 + ey + oy - 1 + (dy > 0 ? 1 : dy < 0 ? -1 : 0), 2, 2);
                    }
                }
            }
        }

        private Color blend(Color a, Color b, float t) {
            return new Color(
                    (int) (a.getRed() + (b.getRed() - a.getRed()) * t),
                    (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                    (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t));
        }
    }
