package gui;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Scanner;

//User
class User {
    private String name;
    private String pass;
    private String email;

    User(String name, String pass, String email) {
        this.name = name;
        this.pass = pass;
        this.email = email;
    }
    String getName() {
        return name;
    }
    String getEmail() {
        return email;
    }

    void save() throws IOException {
        try (FileWriter fw = new FileWriter(DataFiles.file("users.txt"), true)) {
            fw.write(name + "," + pass + "," + email + "\n");
        }
    }

    static boolean usernameExists(String name) throws IOException {
        File file = DataFiles.file("users.txt");
        if (!file.exists())
            return false;

        try (Scanner f = new Scanner(file)) {
            while (f.hasNextLine()) {
                String[] data = f.nextLine().split(",", -1);
                if (data.length >= 1 && data[0].equalsIgnoreCase(name)) {
                    return true;
                }
            }
        }
        return false;
    }

    static User find(String name, String pass)
            throws IOException, GameException {
        File file = DataFiles.file("users.txt");

        if (file.exists()) {
            try (Scanner f = new Scanner(file)) {
                while (f.hasNextLine()) {
                    String[] data = f.nextLine().split(",", -1);
                    if (data.length == 3 &&
                        data[0].equals(name) &&
                        data[1].equals(pass)) {
                        return new User(data[0], data[1], data[2]);
                    }
                }
            }
        }
        throw new GameException("Invalid username or password!");
    }

    static User findByEmail(String email) throws IOException, GameException {
        File file = DataFiles.file("users.txt");
        if (file.exists()) {
            try (Scanner f = new Scanner(file)) {
                while (f.hasNextLine()) {
                    String[] data = f.nextLine().split(",", -1);
                    if (data.length == 3 && data[2].equalsIgnoreCase(email)) {
                        return new User(data[0], data[1], data[2]);
                    }
                }
            }
        }
        throw new GameException("No account found with that email.");
    }

    /** @return null if the password is acceptable, otherwise the reason it is not */
    static String checkPassword(String p) {
        if (p == null || p.isEmpty()) return "Password cannot be empty.";
        if (p.length() < 8) return "Password must be at least 8 characters.";
        if (p.contains(",") || p.contains(" ")) return "Password cannot contain commas or spaces.";
        boolean upper = false, lower = false, digit = false, special = false;
        for (char c : p.toCharArray()) {
            if (Character.isUpperCase(c)) upper = true;
            else if (Character.isLowerCase(c)) lower = true;
            else if (Character.isDigit(c)) digit = true;
            else special = true;
        }
        if (!upper)   return "Password needs at least one uppercase letter.";
        if (!lower)   return "Password needs at least one lowercase letter.";
        if (!digit)   return "Password needs at least one number.";
        if (!special) return "Password needs at least one special character (e.g. @ # $ !).";
        return null;
    }

    static boolean emailExists(String email) throws IOException {
        File file = DataFiles.file("users.txt");
        if (!file.exists()) return false;

        try (Scanner f = new Scanner(file)) {
            while (f.hasNextLine()) {
                String[] data = f.nextLine().split(",", -1);
                if (data.length == 3 && data[2].equalsIgnoreCase(email)) {
                    return true;
                }
            }
        }
        return false;
    }

    void updatePassword(String newPass) throws IOException {
        File original = DataFiles.file("users.txt");
        if (!original.exists()) throw new IOException("No users file found.");
        File temp = DataFiles.file("users_temp.txt");

        try (Scanner f = new Scanner(original);
             FileWriter fw = new FileWriter(temp)) {
            while (f.hasNextLine()) {
                String[] data = f.nextLine().split(",", -1);
                if (data.length == 3 && data[0].equals(name)) {
                    data[1] = newPass;
                }
                fw.write(String.join(",", data) + "\n");
            }
        }

        Files.move(temp.toPath(), original.toPath(), StandardCopyOption.REPLACE_EXISTING);
        pass = newPass;
    }
}

//GuestUser
class GuestUser extends User {
    GuestUser() {
        super("Guest", "", "");
    }
}

class GameException extends Exception {
    private static final long serialVersionUID = 1L;
    GameException(String message) {
        super(message);
    }
}
abstract class GameObject {
    protected Position position;

    GameObject(int x, int y) {
        position = new Position(x, y);
    }

    Position getPosition() {
        return position;
    }

    abstract char getSymbol();
}

//Level
class Level {
    static final int COUNT = 5;

    private final int number;
    private final int applesNeeded;
    private final int staticObstacles;
    private final int moveLimit;
    private final int pace;

    private Level(int number, int applesNeeded, int staticObstacles, int moveLimit, int pace) {
        this.number = number;
        this.applesNeeded = applesNeeded;
        this.staticObstacles = staticObstacles;
        this.moveLimit = moveLimit;
        this.pace = pace;
    }

    static Level of(int n) {
        switch (n) {
            case 1: return new Level(1, 5, 0, -1, 18);
            case 2: return new Level(2, 10, 10, -1, 20);
            case 3: return new Level(3, 15, 20, 400, 22);
            case 4: return new Level(4, 20, 25, 480, 24);
            case 5: return new Level(5, 25, 30, 520, 26);
            default: throw new IllegalArgumentException("No such level: " + n);
        }
    }

    int getNumber() {
        return number;
    }
    int getApplesNeeded() {
        return applesNeeded;
    }
    int getStaticObstacles() {
        return staticObstacles;
    }
    int getMoveLimit() {
        return moveLimit;
    }
    int getPace() {
        return pace; }

    String describe() {
        String s = applesNeeded + " apples";
        if (staticObstacles > 0) s += ", " + staticObstacles + " rocks";
        if (moveLimit > 0) s += ", " + moveLimit + " moves";
        return s;
    }
}

//Score
class Score {
    private int points = 0;
    private int apples = 0;
    private int moves = 0;
    private int movesLeft;
    private boolean shield = false;
    private boolean gameOver = false;
    private boolean won = false;
    private int awardedStars = 0;
    private boolean partialClear = false;
    private String reason = "";
    private int exitCode = 0;

    Score(int moveLimit) {
        this.movesLeft = moveLimit;
    }
    int getPoints() {
        return points;
    }
    int getApples() {
        return apples; }
    int getMoves() {
        return moves;
    }
    int getMovesLeft() {
        return movesLeft;
    }
    boolean hasMoveLimit() {
        return movesLeft >= 0;
    }
    boolean isOutOfMoves() {
        return movesLeft == 0;
    }
    boolean hasShield() {
        return shield;
    }
    boolean isGameOver() {
        return gameOver;
    }
    boolean isWon() {
        return won;
    }
    int getAwardedStars() {
        return awardedStars;
    }
    boolean isPartialClear() {
        return partialClear;
    }
    String getReason() {
        return reason;
    }
    int getExitCode() {
        return exitCode;
    }
    void add(int amount) {
        points += amount;
    }
    void addFlat(int amount) {
        points += amount; }
    void eatApple(int amount) {
        apples++;
        add(amount);
    }
    void countMove() {
        moves++;
        if (movesLeft > 0)
            movesLeft--;
    }

    void giveShield() {
        shield = true; }
    void useShield() {
        shield = false; }
    void end(String reason, boolean won) {
        this.gameOver = true;
        this.won = won;
        this.reason = reason;
    }
    void endWithStars(String reason, int stars) {
        end(reason, true);
        awardedStars = stars;
        partialClear = true;
    }
    void requestExit(int code) {
        exitCode = code; }
}

//StarRating
class StarRating {
    static int rate(Level level, int moves, int apples) {
        double pace = (double) moves / Math.max(1, apples);
        if (pace <= level.getPace())
            return 3;
        if (pace <= level.getPace() + 8)
            return 2;
        return 1;
    }
    static String show(int stars) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < 3; i++) sb.append(i < stars ? '*' : '-');
        return sb.append(']').toString();
    }
    /** Pixel-style stars for the GUI: ★★★ / ★★☆ / ★☆☆ / ☆☆☆ */
    static String showGui(int stars) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 3; i++) sb.append(i < stars ? '\u2605' : '\u2606');
        return sb.toString();
    }
}

//Progress
class Progress {
    private static final String FILE = "progress.txt";
    private final int[] stars = new int[Level.COUNT];

    static Progress load(User user) throws IOException {
        Progress p = new Progress();
        File file = DataFiles.file(FILE);
        if (user instanceof GuestUser || !file.exists()) return p;

        for (String line : Files.readAllLines(file.toPath())) {
            String[] d = line.split(",", -1);
            if (d.length == Level.COUNT + 1 && d[0].equals(user.getName())) {
                try {
                    for (int i = 0; i < Level.COUNT; i++) p.stars[i] = Integer.parseInt(d[i + 1]);
                } catch (NumberFormatException e) {
                    p = new Progress();
                }
            }
        }
        return p;
    }

    int getStars(int level) {
        if (level < 1 || level > Level.COUNT) return 0;
        return stars[level - 1];
    }

    boolean isUnlocked(int level) {
        if (level < 1 || level > Level.COUNT) return false;
        return level == 1 || stars[level - 2] > 0;
    }

    int totalStars() {
        int t = 0;
        for (int s : stars) t += s;
        return t;
    }

    void record(int level, int s) {
        if (level < 1 || level > Level.COUNT) return;
        if (s > stars[level - 1]) stars[level - 1] = s;
    }

    void save(User user) throws IOException {
        if (user instanceof GuestUser) return;

        File file = DataFiles.file(FILE);
        List<String> lines = new ArrayList<>();
        if (file.exists()) {
            for (String line : Files.readAllLines(file.toPath())) {
                if (!line.startsWith(user.getName() + ",")) lines.add(line);
            }
        }
        StringBuilder sb = new StringBuilder(user.getName());
        for (int s : stars) sb.append(',').append(s);
        lines.add(sb.toString());
        Files.write(file.toPath(), lines);
    }
}

class ScoreFile {
    private static final String FILE = "scores.txt";

    void saveScore(User user, int score) throws IOException {
        if (user instanceof GuestUser) return;

        try (FileWriter fw = new FileWriter(DataFiles.file(FILE), true)) {
            fw.write(user.getName() + "," + score + "\n");
        }
    }
    List<Map.Entry<String, Integer>> top(int n) throws IOException {
        HashMap<String, Integer> best = new HashMap<>();
        File file = DataFiles.file(FILE);
        if (file.exists()) {
            try (Scanner s = new Scanner(file)) {
                while (s.hasNextLine()) {
                    String[] d = s.nextLine().split(",", -1);
                    if (d.length != 2) continue;
                    try {
                        best.merge(d[0], Integer.parseInt(d[1].trim()), Math::max);
                    } catch (NumberFormatException e) {
                    }
                }
            }
        }
        List<Map.Entry<String, Integer>> list = new ArrayList<>(best.entrySet());
        list.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));
        return list.subList(0, Math.min(n, list.size()));
    }

    int bestFor(User user) throws IOException {
        for (Map.Entry<String, Integer> e : top(Integer.MAX_VALUE)) {
            if (e.getKey().equals(user.getName())) return e.getValue();
        }
        return 0;
    }
}
class HistoryFile {
    private static final String FILE = "history.txt";

    void add(User user, Level level, Score score, int stars) throws IOException {
        if (user instanceof GuestUser) return;

        try (FileWriter fw = new FileWriter(DataFiles.file(FILE), true)) {
            fw.write(user.getName() + "," + LocalDate.now() + "," + level.getNumber() + ","
                    + (score.isWon() ? "WIN" : "LOSS") + "," + score.getPoints() + ","
                    + score.getMoves() + "," + stars + "\n");
        }
    }

    List<String[]> recent(User user, int count) throws IOException {
        List<String[]> mine = new ArrayList<>();
        File file = DataFiles.file(FILE);
        if (!file.exists()) return mine;

        try (Scanner s = new Scanner(file)) {
            while (s.hasNextLine()) {
                String[] d = s.nextLine().split(",", -1);
                if (d.length == 7 && d[0].equals(user.getName())) mine.add(d);
            }
        }
        return mine.subList(Math.max(0, mine.size() - count), mine.size());
    }
}


// DataFiles
class DataFiles {
    private static String dir;

    static File file(String name) {
        if (dir == null) {
            File sub = new File("Snake Game GUI Only");
            dir = (new File("users.txt").exists() || !sub.isDirectory())
                    ? "." : sub.getPath();
        }
        return new File(dir, name);
    }
}

//GuiEngine

class GuiEngine {
    static final int W = 30;
    static final int H = 15;
    private static final int POWERUP_CHANCE = 35;
    static final int LEVEL_TIME_LIMIT_SECONDS = 120;

    private final User user;
    private final Level level;
    private final Progress progress;
    private final Random random = new Random();
    private final ScoreFile scoreFile = new ScoreFile();
    private final HistoryFile historyFile = new HistoryFile();

    private Snake snake;
    private SnakeMovement movement;
    private Score score;
    private Apple apple;
    private PowerUp powerUp;
    private ArrayList<Obstacle> obstacles;
    private String message = "";
    private long levelStartTime;
    private boolean dead = false;

    GuiEngine(User user, Level level, Progress progress) {
        this.user = user;
        this.level = level;
        this.progress = progress;
    }

    User getUser() { return user; }
    Level getLevel() { return level; }
    Progress getProgress() { return progress; }
    Snake getSnake() { return snake; }
    SnakeMovement getMovement() { return movement; }
    Score getScore() { return score; }
    Apple getApple() { return apple; }
    PowerUp getPowerUp() { return powerUp; }
    List<Obstacle> getObstacles() { return obstacles; }
    String getMessage() { return message; }
    boolean isDead() { return dead; }

    /** Normal speed, same as the GUI before: calmer than the first version. */
    int tickDelayMillis() {
        switch (level.getNumber()) {
            case 1: return 250;
            case 2: return 220;
            case 3: return 190;
            case 4: return 165;
            default: return 145;
        }
    }

    long secondsLeft() {
        return Math.max(0, LEVEL_TIME_LIMIT_SECONDS
                - (System.currentTimeMillis() - levelStartTime) / 1000);
    }

    void reset() {
        snake = new Snake(W / 2, H / 2);
        movement = new SnakeMovement();
        score = new Score(level.getMoveLimit());
        obstacles = new ArrayList<>();
        powerUp = null;
        apple = null;
        dead = false;
        message = "Eat " + level.getApplesNeeded() + " apples to clear the level!";
        levelStartTime = System.currentTimeMillis();
        spawnObstacles();
        apple = makeApple();
    }
    void step() {
        if (score.isGameOver()) return;
        if (apple == null) apple = makeApple();
        Position head = snake.getHead();
        Position next = new Position(head.x + movement.getDx(), head.y + movement.getDy());
        boolean eating = apple != null && next.same(apple.getPosition());

        String crash = crashReason(next, eating);
        if (crash != null && score.hasShield()) {
            score.useShield();
            score.countMove();
            message = "Shield absorbed the crash! Choose another direction.";
            if (score.isOutOfMoves()) finish(false, "You ran out of moves!");
            return;
        }

        movement.move(snake, eating);
        score.countMove();

        if (crash != null) {
            dead = true;
            finish(false, crash);
            return;
        }

        if (eating) {
            score.eatApple(10);
            apple = makeApple();
            if (powerUp == null && random.nextInt(100) < POWERUP_CHANCE) {
                Position p = randomFreeCell(false);
                if (p != null) powerUp = PowerUp.random(p.x, p.y);
            }
        }

        if (powerUp != null && snake.getHead().same(powerUp.getPosition())) {
            powerUp.apply(snake, score);
            message = "Power-up: " + powerUp.getName() + " - " + powerUp.getDescription();
            powerUp = null;
        }
        if (powerUp != null && !powerUp.tick()) {
            powerUp = null;
            message = "The power-up vanished!";
        }

        if (score.getApples() >= level.getApplesNeeded()) {
            score.addFlat(50);
            finish(true, "You ate all " + level.getApplesNeeded() + " apples! (+50 bonus)");
            return;
        }
        if (score.isOutOfMoves()) {
            finish(false, "You ran out of moves!");
        }
    }

    /** Same 120-second rule as the terminal. @return true if time is up. */
    boolean checkTimeLimit() {
        if (score.isGameOver()) return true;
        long elapsed = (System.currentTimeMillis() - levelStartTime) / 1000;
        if (elapsed < LEVEL_TIME_LIMIT_SECONDS) return false;

        int apples = score.getApples();
        if (apples == 0) {
            finish(false, "Time is up! You did not collect any apples.");
        } else {
            int stars = apples * 2 >= level.getApplesNeeded() ? 2 : 1;
            score.endWithStars("Time is up! Partial progress accepted. Moving on to the next level.", stars);
        }
        return true;
    }

    /** Stars for this round, exactly like the terminal's Game.start(). */
    int starsForRound() {
        if (!score.isWon()) return 0;
        return score.getAwardedStars() > 0
                ? score.getAwardedStars()
                : StarRating.rate(level, score.getMoves(), score.getApples());
    }

    /** Same save as the terminal: scores.txt + progress.txt + history.txt. */
    void save(int stars) {
        try {
            if (score.isWon()) progress.record(level.getNumber(), stars);
            scoreFile.saveScore(user, score.getPoints());
            progress.save(user);
            historyFile.add(user, level, score, stars);
        } catch (Exception e) {
            message = "Could not save: " + e.getMessage();
        }
    }

    private void finish(boolean won, String reason) {
        score.end(reason, won);
    }

    private String crashReason(Position next, boolean eating) {
        if (Collision.hitsWall(next.x, next.y, W, H)) return "You hit the wall!";
        if (Collision.hitsObstacle(next, obstacles)) return "You hit a rock!";
        if (Collision.hitsSnake(next, snake, !eating)) return "You bit yourself!";
        return null;
    }

    private void spawnObstacles() {
        int total = level.getStaticObstacles();
        for (int i = 0; i < total; i++) {
            Position p = randomFreeCell(true);
            if (p == null) break; 
            obstacles.add(new Obstacle(p.x, p.y));
        }
    }

    private Apple makeApple() {
        Position p = randomFreeCell(false);
        return p == null ? null : new Apple(p.x, p.y);
    }

    private Position randomFreeCell(boolean avoidStart) {
        for (int attempt = 0; attempt < 500; attempt++) {
            int x = 1 + random.nextInt(W - 2);
            int y = 1 + random.nextInt(H - 2);
            Position p = new Position(x, y);
            boolean nearStart = Math.abs(x - W / 2) <= 6 && Math.abs(y - H / 2) <= 1;
            if (avoidStart && nearStart) continue;
            if (isFree(p)) return p;
        }
        for (int y = 1; y < H - 1; y++) {
            for (int x = 1; x < W - 1; x++) {
                boolean nearStart = Math.abs(x - W / 2) <= 6 && Math.abs(y - H / 2) <= 1;
                if (avoidStart && nearStart) continue;
                Position p = new Position(x, y);
                if (isFree(p)) return p;
            }
        }
        return null; 
    }

    private boolean isFree(Position p) {
        if (Collision.hitsWall(p.x, p.y, W, H)) return false;
        if (Collision.hitsSnake(p, snake, false)) return false;
        if (apple != null && p.same(apple.getPosition())) return false;
        if (powerUp != null && p.same(powerUp.getPosition())) return false;
        for (Obstacle o : obstacles) {
            if (p.same(o.getPosition())) return false;
        }
        return true;
    }
}
