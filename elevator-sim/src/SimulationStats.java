import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Сборщик статистики симуляции.
 * <p>
 * Потокобезопасно накапливает обслуженных и отклонённых пассажиров,
 * а также счётчики назначений по каждому лифту.
 */
public class SimulationStats {

    private final Queue<Passenger> completed = new ConcurrentLinkedQueue<>();
    private final Queue<Passenger> rejected = new ConcurrentLinkedQueue<>();
    private final Map<Integer, AtomicInteger> assignedPerElevator = new HashMap<>();

    /**
     * Регистрирует факт назначения пассажира лифту.
     *
     * @param p          пассажир
     * @param elevatorId идентификатор лифта
     */
    public void recordAssigned(Passenger p, int elevatorId) {
        assignedPerElevator.computeIfAbsent(elevatorId, k -> new AtomicInteger()).incrementAndGet();
    }

    /**
     * Регистрирует успешное завершение обслуживания пассажира.
     *
     * @param p пассажир
     */
    public void recordCompleted(Passenger p) {
        completed.add(p);
    }

    /**
     * Регистрирует отказ в обслуживании пассажира.
     *
     * @param p пассажир
     */
    public void recordRejected(Passenger p) {
        rejected.add(p);
    }

    /**
     * @return снимок списка обслуженных пассажиров
     */
    public List<Passenger> getCompleted() { return new ArrayList<>(completed); }

    /**
     * @return снимок списка отклонённых пассажиров
     */
    public List<Passenger> getRejected() { return new ArrayList<>(rejected); }

    /**
     * @return карта «идентификатор лифта → количество назначенных пассажиров»
     */
    public Map<Integer, AtomicInteger> getAssignedPerElevator() { return assignedPerElevator; }
}