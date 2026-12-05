package snakegame;

import java.awt.Color;
import java.awt.Graphics;

public class StoneEaterFood extends SpecialFood {
    public StoneEaterFood(int x, int y) {
        super(x, y, new Color(170, 80, 255)); // purple
    }

    @Override
    public void applyEffect(GamePanel game) {
        game.addScore(1);
        game.activateStoneEater();
    }

    @Override
    public void draw(Graphics g) {
        super.draw(g);
        int middle = GamePanel.CELL_SIZE / 2;
        g.setColor(Color.GRAY);
        g.fillRect(getPixelX() + middle - 4, getPixelY() + middle - 4, 8, 8);
    }
}
