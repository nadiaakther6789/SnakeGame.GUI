package gui;

import java.util.List;

// Obstacle
class Obstacle extends GameObject {
    Obstacle(int x, int y) {
        super(x, y);
    }
    @Override
    char getSymbol() {
        return '|';
    }
}

//collision
class Collision {

    static boolean hitsWall(int x, int y, int width, int height) {
        return x <= 0 || x >= width - 1 || y <= 0 || y >= height - 1;
    }

    static boolean hitsObstacle(Position p, List<Obstacle> obstacles) {
        for (Obstacle o : obstacles) {
            if (p.same(o.getPosition())) return true;
        }
        return false;
    }

    static boolean hitsSnake(Position p, Snake snake, boolean ignoreTail) {
        List<Position> body = snake.getBody();
        int last = ignoreTail ? body.size() - 1 : body.size();
        for (int i = 0; i < last; i++) {
            if (p.same(body.get(i))) return true;
        }
        return false;
    }
}

