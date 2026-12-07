package gui;

// Apple.java — the things that appear on the board to eat or pick up:
// Apple (the food, worth +10) and PowerUp / ShieldPowerUp (the shield,
// survives one crash, vanishes after 30 moves).

// ----------------------------------------------------------------- Apple
class Apple extends GameObject {
    Apple(int x, int y) {
        super(x, y);
    }

    @Override
    char getSymbol() {
        return '*';
    }
}

// --------------------------------------------------------------- PowerUp
abstract class PowerUp extends GameObject {
    private static final int LIFETIME = 30;
    private int lifeLeft = LIFETIME;

    PowerUp(int x, int y) {
        super(x, y);
    }

    abstract String getName();
    abstract String getDescription();
    abstract void apply(Snake snake, Score score);

    int getLifeLeft() { return lifeLeft; }

    /** @return false when the power-up has expired */
    boolean tick() {
        lifeLeft--;
        return lifeLeft > 0;
    }

    static PowerUp random(int x, int y) {
        return new ShieldPowerUp(x, y);
    }
}

// --------------------------------------------------------- ShieldPowerUp
class ShieldPowerUp extends PowerUp {
    ShieldPowerUp(int x, int y) { super(x, y); }

    @Override char getSymbol() { return 'S'; }
    @Override String getName() { return "Shield"; }
    @Override String getDescription() { return "survives your next crash"; }

    @Override
    void apply(Snake snake, Score score) {
        score.giveShield();
    }
}

