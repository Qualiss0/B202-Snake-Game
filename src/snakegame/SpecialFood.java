package snakegame;

import java.awt.Color;
import java.awt.Graphics;

public abstract class SpecialFood extends Food {
    public static final long LIFE_TIME = 5000; // 5 seconds

    private long startTime;

    public SpecialFood(int x, int y, Color color) {
        super(x, y, color);
        startTime = System.currentTimeMillis();
    }

    public boolean isExpired(long now) {
        return now - startTime >= LIFE_TIME;
    }

    public long getTimeLeft(long now) {
        long left = LIFE_TIME - (now - startTime);
        if (left < 0) {
            return 0;
        }
        return left;
    }

    @Override
    public void draw(Graphics g) {
        if (getTimeLeft(System.currentTimeMillis()) < 2000) {
            int size = GamePanel.CELL_SIZE;
            g.setColor(Color.DARK_GRAY); // turning into a stone
            g.fillOval(getPixelX() + 3, getPixelY() + 3, size - 6, size - 6);
        } else {
            super.draw(g);
        }
    }
}
