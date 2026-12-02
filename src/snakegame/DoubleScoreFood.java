package snakegame;

import java.awt.Color;

public class DoubleScoreFood extends SpecialFood {
    public DoubleScoreFood(int x, int y) {
        super(x, y, Color.YELLOW);
    }

    @Override
    public void applyEffect(GamePanel game) {
        game.addScore(1);
        game.activateDoubleScore();
    }
}
