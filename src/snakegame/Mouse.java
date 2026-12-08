package snakegame;

import java.awt.Color;
import java.awt.Graphics;

public class Mouse extends Food {
    public Mouse(int x, int y) {
        super(x, y, Color.WHITE);
    }

    @Override
    public void applyEffect(GamePanel game) {
        game.addScore(3);
    }

    @Override
    public void draw(Graphics g) {
        int x = getPixelX();
        int y = getPixelY();
        g.setColor(Color.WHITE);
        g.fillOval(x + 3, y + 3, 7, 7);   // ears
        g.fillOval(x + 13, y + 3, 7, 7);
        g.fillOval(x + 3, y + 7, 18, 13); // body
        g.setColor(Color.PINK);
        g.drawLine(x + 20, y + 15, x + 24, y + 22); // tail
    }
}
