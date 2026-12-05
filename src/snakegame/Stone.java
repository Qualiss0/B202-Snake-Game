package snakegame;

import java.awt.Color;
import java.awt.Graphics;

public class Stone extends GameObject {
    public static boolean edible = false; // brown when true

    public Stone(int x, int y) {
        super(x, y);
    }

    @Override
    public void draw(Graphics g) {
        int size = GamePanel.CELL_SIZE;
        if (edible) {
            g.setColor(new Color(150, 100, 50)); // brown
        } else {
            g.setColor(Color.GRAY);
        }
        g.fillRect(getPixelX() + 1, getPixelY() + 1, size - 2, size - 2);
        g.setColor(Color.DARK_GRAY);
        g.drawRect(getPixelX() + 5, getPixelY() + 5, size - 11, size - 11);
    }
}
