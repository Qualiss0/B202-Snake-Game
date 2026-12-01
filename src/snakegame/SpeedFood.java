package snakegame;

import java.awt.Color;

public class SpeedFood extends SpecialFood {
    public SpeedFood(int x, int y) {
        super(x, y, Color.CYAN);
    }

    @Override
    public void applyEffect(GamePanel game) {
        game.addScore(1);
        game.activateSpeedBoost();
    }
}
