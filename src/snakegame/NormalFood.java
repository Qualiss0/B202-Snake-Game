package snakegame;

import java.awt.Color;

public class NormalFood extends Food {
    public NormalFood(int x, int y) {
        super(x, y, Color.RED);
    }

    @Override
    public void applyEffect(GamePanel game) {
        game.addScore(1);
    }
}
