/**
 * Направление движения лифта.
 */
public enum Direction {

    /**
     * Движение вверх.
     */
    UP,

    /**
     * Движение вниз.
     */
    DOWN,

    /**
     * Лифт стоит на месте (нет целей).
     */
    IDLE;

    /**
     * @return человекочитаемое представление направления на русском языке
     */
    @Override
    public String toString() {
        switch (this) {
            case DOWN:
                return "вниз";
            case UP:
                return "вверх";
            case IDLE:
                return "на месте";
            default:
                return null;
        }
    }
}