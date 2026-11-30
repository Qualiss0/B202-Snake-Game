package snakegame;

import java.io.*;

public class HighScoreManager {
    private String fileName;

    public HighScoreManager(String fileName) {
        this.fileName = fileName;
    }

    public int loadHighScore() {
        try {
            BufferedReader br = new BufferedReader(new FileReader(fileName));
            int score = Integer.parseInt(br.readLine());
            br.close();
            return score;
        } catch (IOException e) {
            return 0; // no file yet
        } catch (NumberFormatException e) {
            return 0; // broken file
        }
    }

    public void saveHighScore(int score) {
        try {
            BufferedWriter bw = new BufferedWriter(new FileWriter(fileName));
            bw.write(String.valueOf(score));
            bw.close();
        } catch (IOException e) {
            System.out.println("Error saving the high score: " + e.getMessage());
        }
    }
}
