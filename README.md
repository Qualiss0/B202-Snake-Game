# Bora's Snake Game

Bora's Snake Game is a simple snake game built with Java and Swing for Advanced Programming (B202). The player moves the snake, eats food to grow and tries not to hit the walls, itself or the stones.

## Features

* Normal food (+1 point)
* Special foods: speed, double points and stone eater
* Special food turns into a stone if it is not eaten in 5 seconds
* Mouse that walks around and gives 3 points
* Head color changes during effects
* Best score saved to a file

## Technologies

* Java
* Swing
* File I/O

## Getting Started

Open the project in IntelliJ IDEA and run `Main.java`.

Or from the command line:

```
javac -d out src/snakegame/*.java
java -cp out snakegame.Main
```

## Controls

* Arrow keys: move
* Space: start / play again

## High Score

The game creates `highscore.txt` automatically and saves the best score in it.
