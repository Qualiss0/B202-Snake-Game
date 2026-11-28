package snakegame;

import java.awt.Color;
import java.awt.Graphics;

public abstract class Food extends GameObject {
    private Color color;

    public Food(int x, int y, Color color) {
        super(x, y);
        this.color = color;
    }

    public abstract void applyEffect(GamePanel game);

    @Override
    public void draw(Graphics g) {
        int size = GamePanel.CELL_SIZE;
        g.setColor(color);
        g.fillOval(getPixelX() + 3, getPixelY() + 3, size - 6, size - 6);
    }

    public Color getColor() {
        return color;
    }
}
