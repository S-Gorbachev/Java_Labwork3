/**
 * Пассажир — участник симуляции.
 * <p>
 * Хранит этажи отправления/назначения, вес и метки времени ключевых событий
 * (создание заявки, посадка, высадка). Метки времени обновляются из потока лифта
 * и читаются из потока отчёта, поэтому помечены {@code volatile}.
 */
public class Passenger {

    private final int id;
    private final int toFloor;
    private final int fromFloor;
    private final int weight;
    private final long createdAtMs;

    private volatile int assignedElevatorId = -1;
    private volatile long pickupTimeMs = -1;
    private volatile long boardTimeMs = -1;
    private volatile long dropoffTimeMs = -1;

    /**
     * @param id          уникальный идентификатор пассажира
     * @param fromFloor   этаж вызова
     * @param toFloor     целевой этаж
     * @param weight      вес пассажира в кг
     * @param createdAtMs момент создания заявки в миллисекундах
     */
    public Passenger(int id, int fromFloor, int toFloor, int weight, long createdAtMs) {
        this.id = id;
        this.fromFloor = fromFloor;
        this.toFloor = toFloor;
        this.weight = weight;
        this.createdAtMs = createdAtMs;
    }

    /**
     * @return идентификатор пассажира
     */
    public int getId() {
        return id;
    }

    /**
     * @return вес пассажира в кг
     */
    public int getWeight() {
        return weight;
    }

    /**
     * @return момент создания заявки в миллисекундах
     */
    public long getCreatedAtMs() {
        return createdAtMs;
    }

    /**
     * Отмечает момент, когда лифт прибыл на этаж вызова.
     *
     * @param t момент времени в миллисекундах
     */
    public void markPickup(long t) {
        this.pickupTimeMs = t;
    }

    /**
     * Отмечает момент посадки пассажира в лифт.
     *
     * @param t момент времени в миллисекундах
     */
    public void markBoard(long t) {
        this.boardTimeMs = t;
    }

    /**
     * Отмечает момент высадки пассажира на целевом этаже.
     *
     * @param t момент времени в миллисекундах
     */
    public void markDropoff(long t) {
        this.dropoffTimeMs = t;
    }

    /**
     * Сбрасывает отметку посадки (используется при аварийной высадке по перевесу).
     */
    public void resetBoard() {
        this.boardTimeMs = -1;
    }

    /**
     * @return целевой этаж
     */
    public int getToFloor() {
        return this.toFloor;
    }

    /**
     * @return этаж вызова
     */
    public int getFromFloor() {
        return this.fromFloor;
    }

    /**
     * @param assignedElevatorId идентификатор лифта, которому назначен пассажир
     */
    public void setAssignedElevatorId(int assignedElevatorId) {
        this.assignedElevatorId = assignedElevatorId;
    }

    /**
     * @return идентификатор назначенного лифта, либо {@code -1}, если не назначен
     */
    public int getAssignedElevatorId() {
        return this.assignedElevatorId;
    }

    /**
     * @return желаемое направление движения пассажира
     */
    public Direction getDirection() {
        return this.toFloor > this.fromFloor ? Direction.UP : Direction.DOWN;
    }

    /**
     * @return время ожидания вызова в миллисекундах, либо {@code -1}, если ещё не обслужен
     */
    public long waitTimeMs() {
        return pickupTimeMs < 0 ? -1 : pickupTimeMs - createdAtMs;
    }

    /**
     * @return время поездки в лифте в миллисекундах, либо {@code -1}, если поездка не завершена
     */
    public long rideTimeMs() {
        return (boardTimeMs < 0 || dropoffTimeMs < 0) ? -1 : dropoffTimeMs - boardTimeMs;
    }

    /**
     * @return полное время от создания заявки до высадки, либо {@code -1}, если не завершено
     */
    public long totalTimeMs() {
        return dropoffTimeMs < 0 ? -1 : dropoffTimeMs - createdAtMs;
    }
}