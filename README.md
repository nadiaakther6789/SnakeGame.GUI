Snake Game — GUI Version

Snake Quest is a Java Swing version of the classic Snake game. It includes five levels, user accounts and guest play, a leaderboard, game history, saved progress, and a shield power-up.

## Requirements

- Java Development Kit (JDK) installed
- Windows PowerShell, Command Prompt, or another terminal
- No extra libraries are required; the game uses Java Swing

## Project Files

The GUI source code is in the `GUI Only` folder and uses the Java package `gui`.

- `GuiMain.java` — starts the application and manages the screens
- `Board.java` — game window, controls, timer, and board display
- `GameLogic.java` — levels, scoring, accounts, saving, and game rules
- `Snake.java` — snake, position, and movement
- `Apple.java` — apple and power-up classes
- `Obstacle.java` — rocks and collision checks


The first command gathers the Java source files. The next two compile them into the `out` folder and start the GUI game.

## How to Play

1. On the welcome screen, choose **Login**, **Sign Up**, or **Play as Guest**.
2. Choose **Play** from the main menu, then select an unlocked level.
3. Move the snake with **W**, **A**, **S**, **D** or the **arrow keys**. On-screen direction buttons are also available.
4. Eat apples to score points and complete the level. Avoid the walls, rocks, and the snake’s own body. Use the shield power-up to help avoid a collision.
5. Press **P** to pause or resume, **B** to return to the main menu, and **Q** to quit. The game window also has Pause, Menu, and Quit buttons.

The game has five levels with increasing apple goals and difficulty. Later levels have move limits. Each level has a time limit, and the snake moves faster on higher levels.

## Saved Data

The game stores account, score, progress, and history data in text files named `users.txt`, `scores.txt`, `progress.txt`, and `history.txt`. Run the game from the same folder each time to continue using the same saved data. Guest play does not save scores, progress, or history.

This is a student project. Passwords are stored as plain text, and OTP codes are shown in the application rather than sent by email. Use test information only.
