package com.game.panel;

import com.game.constant.GameState;
import com.game.entity.EnemyFish;
import com.game.entity.PlayerFish;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class GamePanel extends JPanel implements ActionListener, MouseMotionListener, KeyListener {
    private static final int WIDTH = 900;
    private static final int HEIGHT = 600;
    private static final int FPS = 60;
    private static final int SPAWN_INTERVAL = 60;

    private Timer timer;
    private GameState gameState;
    private PlayerFish player;
    private List<EnemyFish> enemyFishes;
    private int spawnTimer;
    private int frameCount;
    private Random random;
    private int finalScore;

    private Color[] seaweedColors = {
            new Color(34, 139, 34, 200),
            new Color(60, 179, 113, 200),
            new Color(46, 139, 87, 200)
    };

    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(new Color(10, 30, 80));
        setFocusable(true);
        addMouseMotionListener(this);
        addKeyListener(this);

        random = new Random();
        gameState = GameState.START;
        enemyFishes = new ArrayList<>();
        spawnTimer = 0;
        frameCount = 0;

        timer = new Timer(1000 / FPS, this);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawBackground(g2d);

        switch (gameState) {
            case START:
                drawStartScreen(g2d);
                break;
            case PLAYING:
            case PAUSED:
                drawGame(g2d);
                drawHUD(g2d);
                if (gameState == GameState.PAUSED) {
                    drawPauseOverlay(g2d);
                }
                break;
            case GAME_OVER:
                drawGameOver(g2d);
                break;
        }
    }

    private void drawBackground(Graphics2D g2d) {
        GradientPaint gradient = new GradientPaint(
                0, 0, new Color(0, 50, 100),
                0, HEIGHT, new Color(0, 20, 60)
        );
        g2d.setPaint(gradient);
        g2d.fillRect(0, 0, WIDTH, HEIGHT);

        g2d.setColor(new Color(255, 255, 255, 30));
        for (int i = 0; i < 20; i++) {
            double x = (i * 50 + frameCount * 0.5) % (WIDTH + 100) - 50;
            double y = 50 + Math.sin(frameCount * 0.02 + i) * 20;
            g2d.fillOval((int) x, (int) y, 5, 5);
        }

        g2d.setColor(new Color(100, 100, 80));
        g2d.fillRect(0, HEIGHT - 30, WIDTH, 30);

        g2d.setColor(new Color(80, 80, 60));
        for (int i = 0; i < WIDTH; i += 20) {
            int height = random.nextInt(10) + 5;
            g2d.fillRect(i, HEIGHT - 30 - height, 15, height);
        }

        drawSeaweed(g2d);
    }

    private void drawSeaweed(Graphics2D g2d) {
        int[] xPositions = {50, 150, 400, 650, 800};

        for (int i = 0; i < xPositions.length; i++) {
            int baseX = xPositions[i];
            int baseY = HEIGHT - 30;
            int height = 80 + random.nextInt(40);
            Color color = seaweedColors[i % seaweedColors.length];

            g2d.setColor(color);
            g2d.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            for (int j = 0; j < 3; j++) {
                int offsetX = (j - 1) * 8;
                int segmentHeight = height + random.nextInt(20);
                double waveOffset = frameCount * 0.03 + j * 0.5;

                g2d.setColor(new Color(
                        color.getRed() + j * 10,
                        color.getGreen() + j * 10,
                        color.getBlue() + j * 10,
                        color.getAlpha()
                ));

                int[] xPoints = new int[5];
                int[] yPoints = new int[5];

                for (int k = 0; k < 5; k++) {
                    double progress = k / 4.0;
                    int y = baseY - (int) (progress * segmentHeight);
                    int x = baseX + offsetX + (int) (Math.sin(waveOffset + progress * 2) * 15);
                    xPoints[k] = x;
                    yPoints[k] = y;
                }

                g2d.drawPolyline(xPoints, yPoints, 5);
            }
        }
    }

    private void drawStartScreen(Graphics2D g2d) {
        g2d.setColor(new Color(0, 0, 0, 150));
        g2d.fillRect(0, 0, WIDTH, HEIGHT);

        g2d.setFont(new Font("微软雅黑", Font.BOLD, 60));
        g2d.setColor(new Color(255, 215, 0));
        String title = "大鱼吃小鱼";
        FontMetrics fm = g2d.getFontMetrics();
        int titleX = (WIDTH - fm.stringWidth(title)) / 2;
        g2d.drawString(title, titleX, 200);

        g2d.setFont(new Font("微软雅黑", Font.BOLD, 30));
        g2d.setColor(new Color(173, 216, 230));
        String subtitle = "海底大冒险";
        fm = g2d.getFontMetrics();
        int subtitleX = (WIDTH - fm.stringWidth(subtitle)) / 2;
        g2d.drawString(subtitle, subtitleX, 260);

        g2d.setFont(new Font("微软雅黑", Font.PLAIN, 20));
        g2d.setColor(Color.WHITE);
        String[] instructions = {
                "游戏说明：",
                "1. 移动鼠标控制小鱼",
                "2. 吃掉比自己小的鱼成长",
                "3. 躲避比自己大的鱼",
                "4. 按空格键暂停游戏"
        };

        int startY = 330;
        for (int i = 0; i < instructions.length; i++) {
            fm = g2d.getFontMetrics();
            int textX = (WIDTH - fm.stringWidth(instructions[i])) / 2;
            g2d.drawString(instructions[i], textX, startY + i * 35);
        }

        g2d.setFont(new Font("微软雅黑", Font.BOLD, 28));
        g2d.setColor(new Color(0, 255, 127));
        String startText = "点击任意位置开始游戏";
        fm = g2d.getFontMetrics();
        int startX = (WIDTH - fm.stringWidth(startText)) / 2;

        float alpha = (float) (0.5 + 0.5 * Math.sin(frameCount * 0.05));
        int alphaInt = Math.max(0, Math.min(255, (int) (alpha * 255)));
        g2d.setColor(new Color(0, 255, 127, alphaInt));
        g2d.drawString(startText, startX, 530);
    }

    private void drawGame(Graphics2D g2d) {
        for (EnemyFish enemy : enemyFishes) {
            enemy.draw(g2d);
        }

        if (player != null) {
            if (player.isInvincible() && frameCount % 10 < 5) {
                Composite originalComposite = g2d.getComposite();
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
                player.draw(g2d);
                g2d.setComposite(originalComposite);
            } else {
                player.draw(g2d);
            }
        }
    }

    private void drawHUD(Graphics2D g2d) {
        g2d.setColor(new Color(0, 0, 0, 180));
        g2d.fillRect(0, 0, WIDTH, 45);

        g2d.setFont(new Font("微软雅黑", Font.BOLD, 18));
        g2d.setColor(Color.WHITE);

        String scoreText = "分数: " + (player != null ? player.getScore() : 0);
        g2d.drawString(scoreText, 20, 30);

        String levelText = "等级: " + (player != null ? player.getSizeLevel() : 1);
        FontMetrics fm = g2d.getFontMetrics();
        g2d.drawString(levelText, WIDTH / 2 - fm.stringWidth(levelText) / 2, 30);

        String livesText = "生命: ";
        g2d.drawString(livesText, WIDTH - 180, 30);

        int lives = player != null ? player.getLives() : 3;
        for (int i = 0; i < lives; i++) {
            drawHeart(g2d, WIDTH - 100 + i * 25, 18, 15);
        }
    }

    private void drawHeart(Graphics2D g2d, int x, int y, int size) {
        g2d.setColor(Color.RED);
        int[] xPoints = {x, x + size / 2, x + size, x + size / 2};
        int[] yPoints = {y + size / 3, y, y + size / 3, y + size};
        g2d.fillPolygon(xPoints, yPoints, 4);
    }

    private void drawPauseOverlay(Graphics2D g2d) {
        g2d.setColor(new Color(0, 0, 0, 180));
        g2d.fillRect(0, 0, WIDTH, HEIGHT);

        g2d.setFont(new Font("微软雅黑", Font.BOLD, 50));
        g2d.setColor(new Color(255, 215, 0));
        String pauseText = "游戏暂停";
        FontMetrics fm = g2d.getFontMetrics();
        int textX = (WIDTH - fm.stringWidth(pauseText)) / 2;
        g2d.drawString(pauseText, textX, HEIGHT / 2);

        g2d.setFont(new Font("微软雅黑", Font.PLAIN, 24));
        g2d.setColor(Color.WHITE);
        String resumeText = "按空格键继续";
        fm = g2d.getFontMetrics();
        int resumeX = (WIDTH - fm.stringWidth(resumeText)) / 2;
        g2d.drawString(resumeText, resumeX, HEIGHT / 2 + 50);
    }

    private void drawGameOver(Graphics2D g2d) {
        g2d.setColor(new Color(0, 0, 0, 200));
        g2d.fillRect(0, 0, WIDTH, HEIGHT);

        g2d.setFont(new Font("微软雅黑", Font.BOLD, 55));
        g2d.setColor(new Color(255, 69, 0));
        String gameOverText = "游戏结束";
        FontMetrics fm = g2d.getFontMetrics();
        int textX = (WIDTH - fm.stringWidth(gameOverText)) / 2;
        g2d.drawString(gameOverText, textX, 200);

        g2d.setFont(new Font("微软雅黑", Font.PLAIN, 32));
        g2d.setColor(Color.WHITE);
        String finalScoreText = "最终分数: " + finalScore;
        fm = g2d.getFontMetrics();
        int scoreX = (WIDTH - fm.stringWidth(finalScoreText)) / 2;
        g2d.drawString(finalScoreText, scoreX, 300);

        g2d.setFont(new Font("微软雅黑", Font.PLAIN, 24));
        g2d.setColor(new Color(173, 216, 230));
        String restartText = "点击任意位置重新开始";
        fm = g2d.getFontMetrics();
        int restartX = (WIDTH - fm.stringWidth(restartText)) / 2;

        float alpha = (float) (0.5 + 0.5 * Math.sin(frameCount * 0.05));
        int alphaInt = Math.max(0, Math.min(255, (int) (alpha * 255)));
        g2d.setColor(new Color(173, 216, 230, alphaInt));
        g2d.drawString(restartText, restartX, 450);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        frameCount++;

        if (gameState == GameState.PLAYING) {
            updateGame();
        }

        repaint();
    }

    private void updateGame() {
        if (player == null) return;

        player.move(WIDTH, HEIGHT);

        spawnTimer++;
        if (spawnTimer >= SPAWN_INTERVAL) {
            spawnEnemy();
            spawnTimer = 0;
        }

        Iterator<EnemyFish> iterator = enemyFishes.iterator();
        while (iterator.hasNext()) {
            EnemyFish enemy = iterator.next();
            enemy.move(WIDTH, HEIGHT);

            if (enemy.isOutOfScreen(WIDTH, HEIGHT)) {
                iterator.remove();
                continue;
            }

            if (player.collidesWith(enemy)) {
                if (player.canEat(enemy)) {
                    player.eatFish(enemy);
                    iterator.remove();
                } else if (player.isDanger(enemy)) {
                    player.takeDamage();
                    pushPlayerAway(player, enemy);
                    if (player.getLives() <= 0) {
                        finalScore = player.getScore();
                        gameState = GameState.GAME_OVER;
                    }
                } else {
                    pushPlayerAway(player, enemy);
                }
            }
        }
    }

    private void pushPlayerAway(PlayerFish player, EnemyFish enemy) {
        double playerCenterX = player.getX() + player.getWidth() / 2;
        double playerCenterY = player.getY() + player.getHeight() / 2;
        double enemyCenterX = enemy.getX() + enemy.getWidth() / 2;
        double enemyCenterY = enemy.getY() + enemy.getHeight() / 2;

        double dx = playerCenterX - enemyCenterX;
        double dy = playerCenterY - enemyCenterY;
        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance < 0.1) {
            distance = 0.1;
            dx = 1;
            dy = 0;
        }

        double pushStrength = 15.0;
        double newX = player.getX() + (dx / distance) * pushStrength;
        double newY = player.getY() + (dy / distance) * pushStrength;

        if (newX < 0) newX = 0;
        if (newX > WIDTH - player.getWidth()) newX = WIDTH - player.getWidth();
        if (newY < 45) newY = 45;
        if (newY > HEIGHT - player.getHeight()) newY = HEIGHT - player.getHeight();

        player.setX(newX);
        player.setY(newY);
        player.setTargetX(newX);
        player.setTargetY(newY);
    }

    private void spawnEnemy() {
        int playerLevel = player != null ? player.getSizeLevel() : 1;
        EnemyFish enemy = EnemyFish.spawnEnemy(WIDTH, HEIGHT, playerLevel);
        enemyFishes.add(enemy);
    }

    public void startGame() {
        player = new PlayerFish(WIDTH / 2 - 15, HEIGHT / 2 - 10);
        enemyFishes.clear();
        spawnTimer = 0;
        gameState = GameState.PLAYING;

        if (!timer.isRunning()) {
            timer.start();
        }
    }

    public void restartGame() {
        startGame();
    }

    public void togglePause() {
        if (gameState == GameState.PLAYING) {
            gameState = GameState.PAUSED;
        } else if (gameState == GameState.PAUSED) {
            gameState = GameState.PLAYING;
        }
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        if (gameState == GameState.PLAYING && player != null) {
            player.moveTo(e.getX(), e.getY());
        }
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        mouseMoved(e);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            if (gameState == GameState.PLAYING || gameState == GameState.PAUSED) {
                togglePause();
            }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    public GameState getGameState() {
        return gameState;
    }

    public void setGameState(GameState gameState) {
        this.gameState = gameState;
    }

    public int getWidth() {
        return WIDTH;
    }

    public int getHeight() {
        return HEIGHT;
    }
}
