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
    private static final int SAFE_DISTANCE = 2;    // 2 cells

    private Snake snake;
    private Food normalFood;
    private SpecialFood specialFood;
    private Mouse mouse;
    private ArrayList<Stone> stones = new ArrayList<>();
    private Timer timer;
    private Random random = new Random();
    private HighScoreManager highScoreManager = new HighScoreManager("highscore.txt");

    private int score;
    private int highScore;
    private int specialCount;
    private boolean started = false;
    private boolean gameOver = false;

    private boolean speedBoostActive = false;
    private long speedBoostEndTime;
    private boolean doubleScoreActive = false;
    private long doubleScoreEndTime;
    private boolean stoneEaterActive = false;
    private long stoneEaterEndTime;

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
        stones.clear();
        score = 0;
        specialCount = 0;
        gameOver = false;
        speedBoostActive = false;
        doubleScoreActive = false;
        stoneEaterActive = false;
        Stone.edible = false;
        timer.setDelay(NORMAL_DELAY);

        mouse = null;
        normalFood = null;
        specialFood = null;
        normalFood = createNormalFood();
        specialFood = createSpecialFood();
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

    private boolean isFree(int x, int y) {
        if (snake.isOn(x, y) || isStoneAt(x, y)) {
            return false;
        }
        if (normalFood != null && normalFood.isAt(x, y)) {
            return false;
        }
        if (specialFood != null && specialFood.isAt(x, y)) {
            return false;
        }
        if (mouse != null && mouse.isAt(x, y)) {
            return false;
        }
        return true;
    }

    private Point randomFreeCell() {
        int x;
        int y;
        do {
            x = random.nextInt(COLUMNS);
            y = random.nextInt(ROWS);
        } while (!isFree(x, y));
        return new Point(x, y);
    }

    private Food createNormalFood() {
        Point cell = randomFreeCell();
        return new NormalFood(cell.x, cell.y);
    }

    // Speed -> x2 -> Stone eater
    private SpecialFood createSpecialFood() {
        Point cell = randomFreeCell();
        int type = specialCount % 3;
        specialCount++;

        if (type == 0) {
            return new SpeedFood(cell.x, cell.y);
        } else if (type == 1) {
            return new DoubleScoreFood(cell.x, cell.y);
        } else {
            return new StoneEaterFood(cell.x, cell.y);
        }
    }

    private boolean isSnakeNear(Food food) {
        Point head = snake.getHead();
        int distanceX = Math.abs(head.x - food.getX());
        int distanceY = Math.abs(head.y - food.getY());
        return distanceX <= SAFE_DISTANCE && distanceY <= SAFE_DISTANCE;
    }

    private void updateMouse(Point head) {
        if (mouse == null) {
            if (random.nextInt(67) == 0) { // about every 8 seconds
                Point cell = randomFreeCell();
                mouse = new Mouse(cell.x, cell.y);
            }
        } else if (mouse.isAt(head)) {
            snake.grow();
            mouse.applyEffect(this);
            mouse = null;
        } else if (random.nextInt(3) == 0) {
            moveMouse();
        }
    }

    // One step in a random direction
    private void moveMouse() {
        int newX = mouse.getX();
        int newY = mouse.getY();
        int direction = random.nextInt(4);
        if (direction == 0) {
            newX++;
        } else if (direction == 1) {
            newX--;
        } else if (direction == 2) {
            newY++;
        } else {
            newY--;
        }
        if (newX >= 0 && newX < COLUMNS && newY >= 0 && newY < ROWS && isFree(newX, newY)) {
            mouse.setPosition(newX, newY);
        }
    }

    public void addStone(int x, int y) {
        stones.add(new Stone(x, y));
    }

    public boolean isStoneAt(int x, int y) {
        for (Stone stone : stones) {
            if (stone.isAt(x, y)) {
                return true;
            }
        }
        return false;
    }

    private void removeStoneAt(int x, int y) {
        for (int i = 0; i < stones.size(); i++) {
            if (stones.get(i).isAt(x, y)) {
                stones.remove(i);
                return;
            }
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

    public void activateStoneEater() {
        stoneEaterActive = true;
        stoneEaterEndTime = System.currentTimeMillis() + EFFECT_TIME;
        Stone.edible = true;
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

        if (isStoneAt(head.x, head.y)) {
            if (stoneEaterActive) {
                removeStoneAt(head.x, head.y); // eat the stone
                snake.grow();
                addScore(1);
            } else {
                endGame();
                return;
            }
        }

        if (normalFood.isAt(head)) {
            snake.grow();
            normalFood.applyEffect(this);
            normalFood = createNormalFood();
        }

        if (specialFood.isAt(head)) {
            snake.grow();
            specialFood.applyEffect(this);
            specialFood = createSpecialFood();
        } else if (specialFood.isExpired(System.currentTimeMillis()) && !isSnakeNear(specialFood)) {
            // Becomes a stone
            addStone(specialFood.getX(), specialFood.getY());
            specialFood = createSpecialFood();
        }

        updateMouse(head);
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
        if (stoneEaterActive && now >= stoneEaterEndTime) {
            stoneEaterActive = false;
            Stone.edible = false;
        }

        // Head color
        if (stoneEaterActive) {
            snake.setHeadColor(new Color(170, 80, 255));
        } else if (doubleScoreActive) {
            snake.setHeadColor(Color.YELLOW);
        } else if (speedBoostActive) {
            snake.setHeadColor(Color.CYAN);
        } else {
            snake.setHeadColor(Snake.HEAD_COLOR);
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
            things.addAll(stones);
            things.add(normalFood);
            things.add(specialFood);
            if (mouse != null) {
                things.add(mouse);
            }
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

        // Stone timer
        g.setColor(specialFood.getColor());
        g.fillOval(110, 13, 14, 14);
        g.setColor(Color.WHITE);
        g.drawString("stone in " + specialFood.getTimeLeft(now) / 1000 + "s", 130, 26);

        // Effects
        if (speedBoostActive) {
            g.setColor(Color.CYAN);
            g.drawString("FAST " + ((speedBoostEndTime - now) / 1000 + 1) + "s", 225, 26);
        }
        if (doubleScoreActive) {
            g.setColor(Color.YELLOW);
            g.drawString("x2 " + ((doubleScoreEndTime - now) / 1000 + 1) + "s", 300, 26);
        }
        if (stoneEaterActive) {
            g.setColor(new Color(170, 80, 255));
            g.drawString("STONE EATER " + ((stoneEaterEndTime - now) / 1000 + 1) + "s", 355, 26);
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
        g.setColor(new Color(170, 80, 255));
        g.drawString("Purple: +1 point, eat stones for 5 seconds", 100, 475);
        g.setColor(Color.WHITE);
        g.drawString("Mouse: +3 points, catch it!", 100, 500);
        g.setColor(Color.GRAY);
        g.drawString("A special food not eaten in 5 seconds becomes a stone!", 100, 525);
        g.setColor(Color.WHITE);
        g.drawString("Arrow keys: move", 100, 560);
    }
}
