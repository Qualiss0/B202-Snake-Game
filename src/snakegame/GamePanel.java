package snakegame;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;
import java.util.Random;

public class GamePanel extends JPanel implements ActionListener, KeyListener {
    public static final int CELL_SIZE = 25;
    public static final int COLUMNS = 24;
    public static final int ROWS = 24;
    private static final int BAR_HEIGHT = 40; // top bar

    private static final int NORMAL_DELAY = 120;
    private static final int FAST_DELAY = 60;      // twice as fast
    private static final long SPEED_TIME = 2000;   // 2 seconds
    private static final long EFFECT_TIME = 5000;  // 5 seconds

    private Snake snake;
    private Food food;
    private Timer timer;
    private Random random = new Random();
    private HighScoreManager highScoreManager = new HighScoreManager("highscore.txt");

    private int score;
    private int highScore;
    private boolean started = false;
    private boolean gameOver = false;

    private boolean speedBoostActive = false;
    private long speedBoostEndTime;
    private boolean doubleScoreActive = false;
    private long doubleScoreEndTime;

    public GamePanel() {
        setPreferredSize(new Dimension(COLUMNS * CELL_SIZE, ROWS * CELL_SIZE + BAR_HEIGHT));
        setBackground(new Color(18, 24, 38));
        setFocusable(true);
        addKeyListener(this);

        highScore = highScoreManager.loadHighScore();
        timer = new Timer(NORMAL_DELAY, this);
    }

    private void resetGame() {
        snake = new Snake(COLUMNS / 2, ROWS / 2);
        score = 0;
        gameOver = false;
        speedBoostActive = false;
        doubleScoreActive = false;
        timer.setDelay(NORMAL_DELAY);
        spawnFood();
    }

    public void startGame() {
        resetGame();
        started = true;
        timer.start();
    }

    private void endGame() {
        gameOver = true;
        if (score > highScore) {
            highScore = score;
            highScoreManager.saveHighScore(highScore);
        }
    }

    private void spawnFood() {
        int x;
        int y;
        do {
            x = random.nextInt(COLUMNS);
            y = random.nextInt(ROWS);
        } while (snake.isOn(x, y));

        int chance = random.nextInt(10); // 0 to 9
        if (chance < 6) {
            food = new NormalFood(x, y);      // 60%
        } else if (chance < 8) {
            food = new SpeedFood(x, y);       // 20%
        } else {
            food = new DoubleScoreFood(x, y); // 20%
        }
    }

    public void addScore(int points) {
        if (doubleScoreActive) {
            points = points * 2;
        }
        score = score + points;
    }

    public void activateSpeedBoost() {
        speedBoostActive = true;
        speedBoostEndTime = System.currentTimeMillis() + SPEED_TIME;
        timer.setDelay(FAST_DELAY);
    }

    public void activateDoubleScore() {
        doubleScoreActive = true;
        doubleScoreEndTime = System.currentTimeMillis() + EFFECT_TIME;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        updateGame();
        repaint();
    }

    public void updateGame() {
        if (!started || gameOver) {
            return;
        }
        checkEffects();
        snake.move();

        Point head = snake.getHead();
        if (snake.isOutside(COLUMNS, ROWS) || snake.hitsItself()) {
            endGame();
            return;
        }

        if (food.isAt(head)) {
            snake.grow();
            food.applyEffect(this);
            spawnFood();
        } else if (food instanceof SpecialFood) {
            SpecialFood special = (SpecialFood) food;
            if (special.isExpired(System.currentTimeMillis())) {
                spawnFood();
            }
        }
    }

    private void checkEffects() {
        long now = System.currentTimeMillis();
        if (speedBoostActive && now >= speedBoostEndTime) {
            speedBoostActive = false;
            timer.setDelay(NORMAL_DELAY);
        }
        if (doubleScoreActive && now >= doubleScoreEndTime) {
            doubleScoreActive = false;
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();

        if (key == KeyEvent.VK_SPACE) {
            if (!started || gameOver) {
                startGame();
            }
        } else if (started && !gameOver) {
            if (key == KeyEvent.VK_UP) {
                snake.changeDirection(0, -1);
            } else if (key == KeyEvent.VK_DOWN) {
                snake.changeDirection(0, 1);
            } else if (key == KeyEvent.VK_LEFT) {
                snake.changeDirection(-1, 0);
            } else if (key == KeyEvent.VK_RIGHT) {
                snake.changeDirection(1, 0);
            }
        }
        repaint();
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        drawScoreBar(g);

        g.translate(0, BAR_HEIGHT); // below the bar
        g.clipRect(0, 0, COLUMNS * CELL_SIZE, ROWS * CELL_SIZE);
        drawGrid(g);

        if (!started) {
            drawMessage(g, "BORA'S SNAKE GAME", 85, "Press SPACE to start     Best: " + highScore, 180);
            drawLegend(g);
        } else {
            ArrayList<IDrawable> things = new ArrayList<>();
            things.add(food);
            things.add(snake);
            for (IDrawable thing : things) {
                thing.draw(g);
            }

            if (gameOver) {
                drawMessage(g, "GAME OVER", 180, "Score: " + score + "   Best: " + highScore
                        + "   -   Press SPACE to play again", 110);
            }
        }

        g.translate(0, -BAR_HEIGHT);
    }

    private void drawGrid(Graphics g) {
        g.setColor(new Color(26, 33, 50));
        for (int i = 0; i <= COLUMNS; i++) {
            g.drawLine(i * CELL_SIZE, 0, i * CELL_SIZE, ROWS * CELL_SIZE);
            g.drawLine(0, i * CELL_SIZE, COLUMNS * CELL_SIZE, i * CELL_SIZE);
        }
    }

    private void drawScoreBar(Graphics g) {
        int width = COLUMNS * CELL_SIZE;
        g.setColor(new Color(30, 38, 58));
        g.fillRect(0, 0, width, BAR_HEIGHT);

        g.setFont(new Font("Arial", Font.BOLD, 15));
        g.setColor(Color.WHITE);
        g.drawString("Score: " + score, 12, 26);

        if (!started || gameOver) {
            return;
        }

        long now = System.currentTimeMillis();
        if (speedBoostActive) {
            g.setColor(Color.CYAN);
            g.drawString("FAST " + ((speedBoostEndTime - now) / 1000 + 1) + "s", 225, 26);
        }
        if (doubleScoreActive) {
            g.setColor(Color.YELLOW);
            g.drawString("x2 " + ((doubleScoreEndTime - now) / 1000 + 1) + "s", 300, 26);
        }
    }

    private void drawMessage(Graphics g, String title, int titleX, String text, int textX) {
        g.setColor(new Color(0, 0, 0, 150)); // transparent black
        g.fillRect(0, 230, 600, 110);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 40));
        g.drawString(title, titleX, 280);

        g.setFont(new Font("Arial", Font.PLAIN, 16));
        g.drawString(text, textX, 315);
    }

    private void drawLegend(Graphics g) {
        g.setFont(new Font("Arial", Font.PLAIN, 14));
        g.setColor(Color.RED);
        g.drawString("Red: +1 point", 100, 400);
        g.setColor(Color.CYAN);
        g.drawString("Cyan: +1 point, 2x speed for 2 seconds", 100, 425);
        g.setColor(Color.YELLOW);
        g.drawString("Yellow: +1 point, 2x points for 5 seconds", 100, 450);
        g.setColor(Color.WHITE);
        g.drawString("Arrow keys: move", 100, 485);
    }
}
