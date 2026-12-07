package gui;

import java.util.ArrayList;
class Position {
    int x;
    int y;
    Position(int x, int y) {
        this.x = x;
        this.y = y;
    }
    boolean same(Position other) {
        return other != null && x == other.x && y == other.y;
    }
}
//Snake
class Snake {
    private ArrayList<Position> body = new ArrayList<>();

    Snake(int x, int y) {
        body.add(new Position(x, y));
        body.add(new Position(x - 1, y));
        body.add(new Position(x - 2, y));
    }

    ArrayList<Position> getBody() {
        return body;
    }

    Position getHead() {
        return body.get(0);
    }

    void move(int dx, int dy, boolean grow) {
        Position head = getHead();
        body.add(0, new Position(head.x + dx, head.y + dy));
        if (!grow) {
            body.remove(body.size() - 1);
        }
    }
}

//SnakeMovement
class SnakeMovement {
    private int dx = 1;
    private int dy = 0;

    int getDx() {
        return dx; }
    int getDy() {
        return dy; }

    void changeDirection(String key) {
        if (key == null) return;
        switch (key.toLowerCase()) {
            case "w":
                if (dy != 1) { dx = 0; dy = -1; }
                break;
            case "s":
                if (dy != -1) { dx = 0; dy = 1; }
                break;
            case "a":
                if (dx != 1) { dx = -1; dy = 0; }
                break;
            case "d":
                if (dx != -1) { dx = 1; dy = 0; }
                break;
        }
    }
    void move(Snake snake, boolean grow) {
        snake.move(dx, dy, grow);
    }
}

