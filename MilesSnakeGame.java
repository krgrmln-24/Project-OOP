import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.sound.sampled.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.io.*;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import java.util.Set;
public class MilesSnakeGame extends JFrame {
    private static final String WINDOW_TITLE        = "MILES SNAKE";
    private static final int TILE_SIZE              = 26;
    private static final int GRID_COLS              = 24;
    private static final int GRID_ROWS              = 20;
    private static final boolean WRAP_AROUND_WALLS  = false;
    private static final int INITIAL_DELAY_MS       = 135;
    private static final int SPEED_STEP_PER_LEVEL   = 14;
    private static final int MIN_DELAY_MS           = 55;
    private static final int POINTS_NORMAL_ORB      = 10;
    private static final int POINTS_VENOM_ORB       = 30;
    private static final int POINTS_PER_LEVEL       = 60;
    private static final int BONUS_ORB_LIFETIME     = 45;
    private static final double BONUS_SPAWN_CHANCE  = 0.25;
    private static final Color BG_WINDOW            = new Color(0x09090E);
    private static final Color BG_BOARD             = new Color(0x0E0E16);
    private static final Color GRID_LINE_COLOR      = new Color(0x181824);
    private static final Color HUD_BG               = new Color(0x14141F);
    private static final Color SUIT_BLACK           = new Color(0x1A1A26);
    private static final Color MILES_CRIMSON        = new Color(0xE62429);
    private static final Color MILES_CRIMSON_BRIGHT = new Color(0xFF3B42);
    private static final Color VENOM_CYAN           = new Color(0x00E5FF);
    private static final Color GRAFFITI_PINK        = new Color(0xFF0055);
    private static final Color TEXT_WHITE           = new Color(0xF5F5FA);
    private static final Color TEXT_MUTED           = new Color(0x9A9AB0);
    private static final boolean SOUND_ENABLED_DEFAULT = true;
    private static final String HIGH_SCORE_FILE        = "miles_snake_highscore.dat";
    private final JLabel scoreLabel;
    private final JLabel highScoreLabel;
    private final JLabel levelLabel;
    private final JButton muteButton;
    private final GameBoard gameBoard;
    public MilesSnakeGame() {
        setTitle(WINDOW_TITLE);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(BG_WINDOW);
        root.setBorder(new EmptyBorder(12, 12, 12, 12));
        JPanel hudPanel = new JPanel(new BorderLayout(12, 0));
        hudPanel.setBackground(HUD_BG);
        hudPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MILES_CRIMSON, 2),
                new EmptyBorder(10, 14, 10, 14)
        ));
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 22, 0));
        statsPanel.setOpaque(false);
        scoreLabel = createHudLabel("SCORE: 0", TEXT_WHITE);
        levelLabel = createHudLabel("LEVEL: 1", VENOM_CYAN);
        highScoreLabel = createHudLabel("BEST: " + HighScoreManager.load(), MILES_CRIMSON_BRIGHT);
        statsPanel.add(scoreLabel);
        statsPanel.add(levelLabel);
        statsPanel.add(highScoreLabel);
        muteButton = new JButton(SOUND_ENABLED_DEFAULT ? "SFX: ON" : "SFX: OFF");
        muteButton.setFont(new Font("SansSerif", Font.BOLD, 12));
        muteButton.setForeground(TEXT_WHITE);
        muteButton.setBackground(SUIT_BLACK);
        muteButton.setFocusPainted(false);
        muteButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MILES_CRIMSON, 1),
                new EmptyBorder(4, 10, 4, 10)
        ));
        muteButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        hudPanel.add(statsPanel, BorderLayout.CENTER);
        hudPanel.add(muteButton, BorderLayout.EAST);
        gameBoard = new GameBoard(this);
        muteButton.addActionListener(e -> {
            gameBoard.toggleSound();
            updateMuteButtonText(gameBoard.isSoundEnabled());
            gameBoard.requestFocusInWindow();
        });
        JLabel controlsLabel = new JLabel(
                "MOVE: Arrows / ZQSD   |   PAUSE: Space / P   |   RESTART: R   |   MUTE: M",
                SwingConstants.CENTER
        );
        controlsLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        controlsLabel.setForeground(TEXT_MUTED);
        root.add(hudPanel, BorderLayout.NORTH);
        root.add(gameBoard, BorderLayout.CENTER);
        root.add(controlsLabel, BorderLayout.SOUTH);
        setContentPane(root);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
        SwingUtilities.invokeLater(gameBoard::requestFocusInWindow);
    }
    private JLabel createHudLabel(String text, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 16));
        label.setForeground(color);
        return label;
    }
    public void updateHud(int score, int level, int highScore) {
        scoreLabel.setText("SCORE: " + score);
        levelLabel.setText("LEVEL: " + level);
        highScoreLabel.setText("BEST: " + highScore);
    }
    public void updateMuteButtonText(boolean enabled) {
        muteButton.setText(enabled ? "SFX: ON" : "SFX: OFF");
    }
    private static class GameBoard extends JPanel implements ActionListener, KeyListener {
        private enum Direction {
            UP(0, -1), DOWN(0, 1), LEFT(-1, 0), RIGHT(1, 0);
            final int dx, dy;
            Direction(int dx, int dy) { this.dx = dx; this.dy = dy; }
            boolean isOpposite(Direction other) { return this.dx + other.dx == 0 && this.dy + other.dy == 0; }
        }
        private final MilesSnakeGame parent;
        private final Timer gameTimer;
        private final Timer fxTimer;
        private final Random random = new Random();
        private final LinkedList<Point> snake = new LinkedList<>();
        private final Deque<Direction> dirQueue = new ArrayDeque<>();
        private final Set<Point> obstacles = new HashSet<>();
        private final List<Particle> particles = new ArrayList<>();
        private Direction currentDir = Direction.RIGHT;
        private Point normalFood;
        private Point bonusFood;
        private int bonusTicksRemaining = 0;
        private int score = 0;
        private int highScore;
        private int level = 1;
        private boolean running = false;
        private boolean paused = false;
        private boolean gameOver = false;
        private boolean soundEnabled = SOUND_ENABLED_DEFAULT;
        private float pulsePhase = 0f;
        private int levelBannerTicks = 0;
        public GameBoard(MilesSnakeGame parent) {
            this.parent = parent;
            this.highScore = HighScoreManager.load();
            setPreferredSize(new Dimension(GRID_COLS * TILE_SIZE, GRID_ROWS * TILE_SIZE));
            setBackground(BG_BOARD);
            setFocusable(true);
            addKeyListener(this);
            gameTimer = new Timer(INITIAL_DELAY_MS, this);
            fxTimer = new Timer(16, e -> {
                pulsePhase += 0.12f;
                if (levelBannerTicks > 0) {
                    levelBannerTicks--;
                }
                updateParticles();
                repaint();
            });
            fxTimer.start();
            initNewGame(false);
        }
        public boolean isSoundEnabled() {
            return soundEnabled;
        }
        public void toggleSound() {
            soundEnabled = !soundEnabled;
        }
        private void initNewGame(boolean autoStart) {
            snake.clear();
            dirQueue.clear();
            obstacles.clear();
            particles.clear();
            int startX = GRID_COLS / 2;
            int startY = GRID_ROWS / 2;
            snake.add(new Point(startX, startY));
            snake.add(new Point(startX - 1, startY));
            snake.add(new Point(startX - 2, startY));
            currentDir = Direction.RIGHT;
            score = 0;
            level = 1;
            bonusFood = null;
            bonusTicksRemaining = 0;
            paused = false;
            gameOver = false;
            levelBannerTicks = 0;
            buildObstaclesForLevel(level);
            spawnNormalFood();
            gameTimer.setDelay(INITIAL_DELAY_MS);
            parent.updateHud(score, level, highScore);
            if (autoStart) {
                running = true;
                gameTimer.start();
            } else {
                running = false;
                gameTimer.stop();
            }
            repaint();
        }
        @Override
        public void actionPerformed(ActionEvent e) {
            if (!running || paused || gameOver) {
                return;
            }
            if (!dirQueue.isEmpty()) {
                currentDir = dirQueue.poll();
            }
            Point head = snake.getFirst();
            int nextX = head.x + currentDir.dx;
            int nextY = head.y + currentDir.dy;
            if (WRAP_AROUND_WALLS) {
                nextX = (nextX + GRID_COLS) % GRID_COLS;
                nextY = (nextY + GRID_ROWS) % GRID_ROWS;
            } else if (nextX < 0 || nextX >= GRID_COLS || nextY < 0 || nextY >= GRID_ROWS) {
                triggerGameOver();
                return;
            }
            Point nextHead = new Point(nextX, nextY);
            if (obstacles.contains(nextHead)) {
                triggerGameOver();
                return;
            }
            boolean eatingNormal = nextHead.equals(normalFood);
            boolean eatingBonus = bonusFood != null && nextHead.equals(bonusFood);
            Point tail = snake.getLast();
            for (Point seg : snake) {
                if (seg.equals(nextHead) && (!seg.equals(tail) || eatingNormal || eatingBonus)) {
                    triggerGameOver();
                    return;
                }
            }
            snake.addFirst(nextHead);
            if (eatingNormal) {
                score += POINTS_NORMAL_ORB;
                spawnBurstParticles(nextHead, MILES_CRIMSON_BRIGHT, 14);
                if (soundEnabled) SoundFX.playCollect();
                spawnNormalFood();
                if (bonusFood == null && random.nextDouble() < BONUS_SPAWN_CHANCE) {
                    spawnBonusFood();
                }
                checkProgression();
            } else if (eatingBonus) {
                score += POINTS_VENOM_ORB;
                spawnBurstParticles(nextHead, VENOM_CYAN, 22);
                if (soundEnabled) SoundFX.playVenomBonus();
                bonusFood = null;
                bonusTicksRemaining = 0;
                checkProgression();
            } else {
                snake.removeLast();
            }
            if (bonusFood != null) {
                bonusTicksRemaining--;
                if (bonusTicksRemaining <= 0) {
                    bonusFood = null;
                }
            }
            if (score > highScore) {
                highScore = score;
                HighScoreManager.save(highScore);
            }
            parent.updateHud(score, level, highScore);
            repaint();
        }
        private void checkProgression() {
            int targetLevel = 1 + (score / POINTS_PER_LEVEL);
            if (targetLevel > level) {
                level = targetLevel;
                int newDelay = Math.max(MIN_DELAY_MS, INITIAL_DELAY_MS - (level - 1) * SPEED_STEP_PER_LEVEL);
                gameTimer.setDelay(newDelay);
                buildObstaclesForLevel(level);
                if (normalFood == null || obstacles.contains(normalFood)) {
                    spawnNormalFood();
                }
                if (bonusFood != null && obstacles.contains(bonusFood)) {
                    bonusFood = null;
                }
                levelBannerTicks = 75;
                spawnBurstParticles(snake.getFirst(), VENOM_CYAN, 28);
                if (soundEnabled) SoundFX.playLevelUp();
            }
        }
        private void triggerGameOver() {
            gameOver = true;
            running = false;
            gameTimer.stop();
            spawnBurstParticles(snake.getFirst(), GRAFFITI_PINK, 32);
            if (score > highScore) {
                highScore = score;
                HighScoreManager.save(highScore);
            }
            parent.updateHud(score, level, highScore);
            if (soundEnabled) SoundFX.playGameOver();
            repaint();
        }
        private void buildObstaclesForLevel(int lvl) {
            obstacles.clear();
            if (lvl <= 1) {
                return;
            }
            Set<Point> candidates = new HashSet<>();
            int midX = GRID_COLS / 2;
            int midY = GRID_ROWS / 2;
            for (int y = 5; y <= GRID_ROWS - 6; y++) {
                candidates.add(new Point(6, y));
                candidates.add(new Point(GRID_COLS - 7, y));
            }
            if (lvl >= 3) {
                int[][] corners = {
                    {3, 3}, {4, 3}, {3, 4},
                    {GRID_COLS - 4, 3}, {GRID_COLS - 5, 3}, {GRID_COLS - 4, 4},
                    {3, GRID_ROWS - 4}, {4, GRID_ROWS - 4}, {3, GRID_ROWS - 5},
                    {GRID_COLS - 4, GRID_ROWS - 4}, {GRID_COLS - 5, GRID_ROWS - 4}, {GRID_COLS - 4, GRID_ROWS - 5}
                };
                for (int[] c : corners) {
                    candidates.add(new Point(c[0], c[1]));
                }
            }
            if (lvl >= 4) {
                for (int x = midX - 3; x <= midX + 3; x++) {
                    if (x != midX) {
                        candidates.add(new Point(x, midY));
                    }
                }
            }
            Set<Point> safeZone = computeSafeZone();
            for (Point p : candidates) {
                if (!safeZone.contains(p)) {
                    obstacles.add(p);
                }
            }
            int extraBlocks = Math.max(0, (lvl - 4) * 3);
            int attempts = 0;
            while (extraBlocks > 0 && attempts < 200) {
                attempts++;
                Point p = new Point(1 + random.nextInt(GRID_COLS - 2), 1 + random.nextInt(GRID_ROWS - 2));
                if (!safeZone.contains(p) && !obstacles.contains(p)) {
                    obstacles.add(p);
                    extraBlocks--;
                }
            }
        }
        private Set<Point> computeSafeZone() {
            Set<Point> safe = new HashSet<>(snake);
            Point head = snake.getFirst();
            for (int step = 1; step <= 5; step++) {
                int sx = head.x + currentDir.dx * step;
                int sy = head.y + currentDir.dy * step;
                safe.add(new Point(sx, sy));
            }
            return safe;
        }
        private void spawnNormalFood() {
            normalFood = findFreeCell();
        }
        private void spawnBonusFood() {
            bonusFood = findFreeCell();
            bonusTicksRemaining = BONUS_ORB_LIFETIME;
        }
        private Point findFreeCell() {
            for (int tries = 0; tries < 500; tries++) {
                Point p = new Point(random.nextInt(GRID_COLS), random.nextInt(GRID_ROWS));
                if (!snake.contains(p) && !obstacles.contains(p)
                        && !p.equals(normalFood) && !p.equals(bonusFood)) {
                    return p;
                }
            }
            return new Point(0, 0);
        }
        private void spawnBurstParticles(Point gridPos, Color color, int count) {
            float cx = gridPos.x * TILE_SIZE + TILE_SIZE / 2f;
            float cy = gridPos.y * TILE_SIZE + TILE_SIZE / 2f;
            for (int i = 0; i < count; i++) {
                double angle = random.nextDouble() * Math.PI * 2;
                float speed = 1.4f + random.nextFloat() * 3.8f;
                particles.add(new Particle(
                        cx, cy,
                        (float) (Math.cos(angle) * speed),
                        (float) (Math.sin(angle) * speed),
                        color,
                        18 + random.nextInt(16)
                ));
            }
        }
        private void updateParticles() {
            Iterator<Particle> it = particles.iterator();
            while (it.hasNext()) {
                Particle p = it.next();
                p.x += p.vx;
                p.y += p.vy;
                p.vx *= 0.94f;
                p.vy *= 0.94f;
                p.life--;
                if (p.life <= 0) {
                    it.remove();
                }
            }
        }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            drawSpiderGrid(g2);
            drawObstacles(g2);
            drawCollectibles(g2);
            drawMilesSnake(g2);
            drawParticles(g2);
            if (levelBannerTicks > 0 && running && !paused) {
                drawLevelUpBanner(g2);
            }
            if (!running && !gameOver) {
                drawOverlay(g2, "MILES // VENOM-SNAKE", "Press SPACE or any Arrow/ZQSD key to swing in!", VENOM_CYAN);
            } else if (paused) {
                drawOverlay(g2, "PAUSED", "Press SPACE or P to resume", MILES_CRIMSON_BRIGHT);
            } else if (gameOver) {
                drawOverlay(g2, "GAME OVER",
                        "Score: " + score + "  |  Best: " + highScore + "  —  Press R or ENTER to retry",
                        GRAFFITI_PINK);
            }
            g2.dispose();
        }
        private void drawSpiderGrid(Graphics2D g2) {
            int w = getWidth();
            int h = getHeight();
            g2.setColor(GRID_LINE_COLOR);
            g2.setStroke(new BasicStroke(1f));
            for (int x = 0; x <= w; x += TILE_SIZE) {
                g2.drawLine(x, 0, x, h);
            }
            for (int y = 0; y <= h; y += TILE_SIZE) {
                g2.drawLine(0, y, w, y);
            }
            g2.setColor(new Color(230, 36, 41, 22));
            g2.setStroke(new BasicStroke(1.2f));
            int webOriginX = w;
            int webOriginY = 0;
            for (int i = 0; i <= 5; i++) {
                double angle = Math.PI / 2.0 + (Math.PI / 2.0) * (i / 5.0);
                g2.drawLine(webOriginX, webOriginY,
                        webOriginX + (int) (Math.cos(angle) * 190),
                        webOriginY + (int) (Math.sin(angle) * 190));
            }
            for (int r = 45; r <= 180; r += 45) {
                g2.drawOval(webOriginX - r, webOriginY - r, r * 2, r * 2);
            }
            g2.setColor(MILES_CRIMSON);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRect(1, 1, w - 2, h - 2);
        }
        private void drawObstacles(Graphics2D g2) {
            for (Point ob : obstacles) {
                int px = ob.x * TILE_SIZE;
                int py = ob.y * TILE_SIZE;
                g2.setColor(new Color(0x281118));
                g2.fill(new RoundRectangle2D.Float(px + 2, py + 2, TILE_SIZE - 4, TILE_SIZE - 4, 6, 6));
                g2.setColor(new Color(230, 36, 41, 130));
                g2.setStroke(new BasicStroke(2f));
                g2.drawLine(px + 5, py + TILE_SIZE - 5, px + TILE_SIZE - 5, py + 5);
                g2.setColor(MILES_CRIMSON);
                g2.setStroke(new BasicStroke(1.5f));
                g2.draw(new RoundRectangle2D.Float(px + 2, py + 2, TILE_SIZE - 4, TILE_SIZE - 4, 6, 6));
            }
        }
        private void drawCollectibles(Graphics2D g2) {
            float pulse = (float) (Math.sin(pulsePhase) * 2.5);
            if (normalFood != null) {
                float cx = normalFood.x * TILE_SIZE + TILE_SIZE / 2f;
                float cy = normalFood.y * TILE_SIZE + TILE_SIZE / 2f;
                float r = (TILE_SIZE * 0.36f) + pulse * 0.5f;
                g2.setColor(new Color(230, 36, 41, 75));
                g2.fill(new Ellipse2D.Float(cx - r - 4, cy - r - 4, (r + 4) * 2, (r + 4) * 2));
                g2.setColor(MILES_CRIMSON_BRIGHT);
                g2.fill(new Ellipse2D.Float(cx - r, cy - r, r * 2, r * 2));
                g2.setColor(BG_WINDOW);
                g2.setStroke(new BasicStroke(1.6f));
                g2.fill(new Ellipse2D.Float(cx - 2.5f, cy - 2.5f, 5f, 5f));
                g2.drawLine((int) (cx - 5), (int) (cy - 3), (int) (cx + 5), (int) (cy + 3));
                g2.drawLine((int) (cx - 5), (int) (cy + 3), (int) (cx + 5), (int) (cy - 3));
            }
            if (bonusFood != null) {
                float cx = bonusFood.x * TILE_SIZE + TILE_SIZE / 2f;
                float cy = bonusFood.y * TILE_SIZE + TILE_SIZE / 2f;
                float r = (TILE_SIZE * 0.40f) + pulse * 0.8f;
                g2.setColor(new Color(0, 229, 255, 80));
                g2.fill(new Ellipse2D.Float(cx - r - 5, cy - r - 5, (r + 5) * 2, (r + 5) * 2));
                g2.setColor(VENOM_CYAN);
                g2.fill(new Ellipse2D.Float(cx - r, cy - r, r * 2, r * 2));
                Path2D bolt = new Path2D.Float();
                bolt.moveTo(cx + 2, cy - 6);
                bolt.lineTo(cx - 3, cy + 1);
                bolt.lineTo(cx + 1, cy + 1);
                bolt.lineTo(cx - 2, cy + 6);
                g2.setColor(BG_WINDOW);
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(bolt);
            }
        }
        private void drawMilesSnake(Graphics2D g2) {
            int total = snake.size();
            for (int i = total - 1; i >= 1; i--) {
                Point seg = snake.get(i);
                int px = seg.x * TILE_SIZE;
                int py = seg.y * TILE_SIZE;
                float ratio = 1f - ((float) i / Math.max(total, 1)) * 0.35f;
                int inset = Math.round((1f - ratio) * 4) + 2;
                g2.setColor(SUIT_BLACK);
                g2.fill(new RoundRectangle2D.Float(
                        px + inset, py + inset,
                        TILE_SIZE - inset * 2, TILE_SIZE - inset * 2, 10, 10));
                boolean venomSegment = (i % 3 == 0);
                g2.setColor(venomSegment ? VENOM_CYAN : MILES_CRIMSON);
                g2.setStroke(new BasicStroke(1.5f));
                g2.draw(new RoundRectangle2D.Float(
                        px + inset, py + inset,
                        TILE_SIZE - inset * 2, TILE_SIZE - inset * 2, 10, 10));
                if (venomSegment) {
                    g2.setColor(new Color(0, 229, 255, 160));
                    g2.fillOval(px + TILE_SIZE / 2 - 2, py + TILE_SIZE / 2 - 2, 4, 4);
                }
            }
            if (!snake.isEmpty()) {
                Point head = snake.getFirst();
                int px = head.x * TILE_SIZE;
                int py = head.y * TILE_SIZE;
                float cx = px + TILE_SIZE / 2f;
                float cy = py + TILE_SIZE / 2f;
                AffineTransform oldTransform = g2.getTransform();
                double angle = 0;
                switch (currentDir) {
                    case RIGHT: angle = 0; break;
                    case DOWN:  angle = Math.PI / 2; break;
                    case LEFT:  angle = Math.PI; break;
                    case UP:    angle = -Math.PI / 2; break;
                }
                g2.rotate(angle, cx, cy);
                g2.setColor(new Color(0x101018));
                g2.fill(new RoundRectangle2D.Float(px + 1, py + 1, TILE_SIZE - 2, TILE_SIZE - 2, 12, 12));
                g2.setColor(MILES_CRIMSON);
                g2.setStroke(new BasicStroke(2f));
                g2.draw(new RoundRectangle2D.Float(px + 1, py + 1, TILE_SIZE - 2, TILE_SIZE - 2, 12, 12));
                drawMaskEye(g2, cx + 2, cy - 5, -1);
                drawMaskEye(g2, cx + 2, cy + 5, 1);
                g2.setTransform(oldTransform);
            }
        }
        private void drawMaskEye(Graphics2D g2, float x, float y, int side) {
            Path2D eye = new Path2D.Float();
            eye.moveTo(x - 3, y - side * 1.5f);
            eye.lineTo(x + 7, y + side * 0.5f);
            eye.lineTo(x + 1, y + side * 4.2f);
            eye.closePath();
            g2.setColor(TEXT_WHITE);
            g2.fill(eye);
            g2.setColor(MILES_CRIMSON);
            g2.setStroke(new BasicStroke(1.2f));
            g2.draw(eye);
        }
        private void drawParticles(Graphics2D g2) {
            for (Particle p : particles) {
                float alpha = Math.max(0f, Math.min(1f, p.life / (float) p.maxLife));
                g2.setColor(new Color(p.color.getRed(), p.color.getGreen(), p.color.getBlue(), (int) (alpha * 255)));
                int size = Math.max(2, (int) (5 * alpha));
                g2.fillOval((int) p.x - size / 2, (int) p.y - size / 2, size, size);
            }
        }
        private void drawLevelUpBanner(Graphics2D g2) {
            String msg = "LEVEL " + level + " — SPEED UP!";
            g2.setFont(new Font("SansSerif", Font.BOLD, 22));
            FontMetrics fm = g2.getFontMetrics();
            int tw = fm.stringWidth(msg);
            int bx = (getWidth() - tw) / 2 - 18;
            int by = 18;
            g2.setColor(new Color(11, 11, 16, 210));
            g2.fill(new RoundRectangle2D.Float(bx, by, tw + 36, 38, 12, 12));
            g2.setColor(VENOM_CYAN);
            g2.setStroke(new BasicStroke(2f));
            g2.draw(new RoundRectangle2D.Float(bx, by, tw + 36, 38, 12, 12));
            g2.drawString(msg, (getWidth() - tw) / 2, by + 26);
        }
        private void drawOverlay(Graphics2D g2, String title, String subtitle, Color accent) {
            g2.setColor(new Color(9, 9, 14, 185));
            g2.fillRect(0, 0, getWidth(), getHeight());
            int boxW = Math.min(getWidth() - 48, 460);
            int boxH = 128;
            int bx = (getWidth() - boxW) / 2;
            int by = (getHeight() - boxH) / 2;
            g2.setColor(HUD_BG);
            g2.fill(new RoundRectangle2D.Float(bx, by, boxW, boxH, 16, 16));
            g2.setColor(accent);
            g2.setStroke(new BasicStroke(2.5f));
            g2.draw(new RoundRectangle2D.Float(bx, by, boxW, boxH, 16, 16));
            g2.setFont(new Font("SansSerif", Font.BOLD, 30));
            FontMetrics fmTitle = g2.getFontMetrics();
            g2.setColor(accent);
            g2.drawString(title, (getWidth() - fmTitle.stringWidth(title)) / 2, by + 54);
            g2.setFont(new Font("SansSerif", Font.BOLD, 14));
            FontMetrics fmSub = g2.getFontMetrics();
            g2.setColor(TEXT_WHITE);
            g2.drawString(subtitle, (getWidth() - fmSub.stringWidth(subtitle)) / 2, by + 92);
        }
        @Override
        public void keyPressed(KeyEvent e) {
            int code = e.getKeyCode();
            if (code == KeyEvent.VK_M) {
                toggleSound();
                parent.updateMuteButtonText(soundEnabled);
                return;
            }
            if (code == KeyEvent.VK_R || (gameOver && (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE))) {
                initNewGame(true);
                return;
            }
            if (code == KeyEvent.VK_SPACE || code == KeyEvent.VK_P) {
                if (!running && !gameOver) {
                    running = true;
                    gameTimer.start();
                } else if (!gameOver) {
                    paused = !paused;
                }
                repaint();
                return;
            }
            Direction requested = null;
            if (code == KeyEvent.VK_UP || code == KeyEvent.VK_Z) {
                requested = Direction.UP;
            } else if (code == KeyEvent.VK_DOWN || code == KeyEvent.VK_S) {
                requested = Direction.DOWN;
            } else if (code == KeyEvent.VK_LEFT || code == KeyEvent.VK_Q) {
                requested = Direction.LEFT;
            } else if (code == KeyEvent.VK_RIGHT || code == KeyEvent.VK_D) {
                requested = Direction.RIGHT;
            }
            if (requested != null && !gameOver) {
                if (!running) {
                    running = true;
                    gameTimer.start();
                }
                if (!paused && dirQueue.size() < 2) {
                    Direction lastDir = dirQueue.isEmpty() ? currentDir : dirQueue.peekLast();
                    if (requested != lastDir && !requested.isOpposite(lastDir)) {
                        dirQueue.addLast(requested);
                    }
                }
            }
        }
        @Override public void keyReleased(KeyEvent e) { }
        @Override public void keyTyped(KeyEvent e) { }
    }
    private static class Particle {
        float x, y, vx, vy;
        final Color color;
        int life;
        final int maxLife;
        Particle(float x, float y, float vx, float vy, Color color, int life) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.color = color;
            this.life = life;
            this.maxLife = life;
        }
    }
    private static class HighScoreManager {
        public static int load() {
            File f = new File(HIGH_SCORE_FILE);
            if (!f.exists()) return 0;
            try (BufferedReader br = new BufferedReader(new FileReader(f))) {
                return Math.max(0, Integer.parseInt(br.readLine().trim()));
            } catch (Exception e) {
                return 0;
            }
        }
        public static void save(int score) {
            try (PrintWriter pw = new PrintWriter(new FileWriter(HIGH_SCORE_FILE))) {
                pw.println(score);
            } catch (Exception ignored) {
            }
        }
    }
    private static class SoundFX {
        public static void playCollect() {
            playTones(new double[]{523.25, 783.99}, new int[]{55, 75});
        }
        public static void playVenomBonus() {
            playTones(new double[]{659.25, 880.0, 1174.66}, new int[]{50, 50, 95});
        }
        public static void playLevelUp() {
            playTones(new double[]{440.0, 554.37, 659.25, 880.0}, new int[]{65, 65, 65, 130});
        }
        public static void playGameOver() {
            playTones(new double[]{311.13, 233.08, 155.56}, new int[]{110, 120, 220});
        }
        private static void playTones(double[] freqs, int[] durationsMs) {
            Thread t = new Thread(() -> {
                float sampleRate = 22050f;
                AudioFormat format = new AudioFormat(sampleRate, 8, 1, true, false);
                try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
                    line.open(format);
                    line.start();
                    for (int n = 0; n < freqs.length; n++) {
                        int samples = (int) ((durationsMs[n] / 1000.0) * sampleRate);
                        byte[] buf = new byte[samples];
                        for (int i = 0; i < samples; i++) {
                            double angle = 2.0 * Math.PI * freqs[n] * i / sampleRate;
                            double env = 1.0 - (i / (double) samples);
                            buf[i] = (byte) (Math.sin(angle) * 48 * env);
                        }
                        line.write(buf, 0, buf.length);
                    }
                    line.drain();
                } catch (Exception ignored) {
                }
            });
            t.setDaemon(true);
            t.start();
        }
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(MilesSnakeGame::new);
    }
}