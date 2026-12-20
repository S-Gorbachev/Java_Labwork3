/**
 * Запрос на вызов лифта, сформированный пассажиром.
 * <p>
 * Содержит ссылку на пассажира и зафиксированные на момент создания направление,
 * целевой этаж и время создания.
 */
public class Request {

    private final Passenger passenger;
    private final int toFloor;
    private final Direction direction;
    private final long createdAtTime;

    /**
     * @param passenger     пассажир, инициировавший вызов
     * @param createdAtTime момент создания запроса в миллисекундах
     */
    public Request(Passenger passenger, long createdAtTime) {
        this.passenger = passenger;
        this.toFloor = passenger.getToFloor();
        this.direction = passenger.getDirection();
        this.createdAtTime = createdAtTime;
    }

    /**
     * @return пассажир, инициировавший вызов
     */
    public Passenger getPassenger() { return passenger; }

    /**
     * @return целевой этаж
     */
    public int getToFloor() { return toFloor; }

    /**
     * @return направление движения пассажира
     */
    public Direction getDirection() { return direction; }

    /**
     * @return момент создания запроса в миллисекундах
     */
    public long getCreatedAtTime() { return createdAtTime; }

    /**
     * @return этаж вызова
     */
    public int getFromFloor() { return passenger.getFromFloor(); }
}