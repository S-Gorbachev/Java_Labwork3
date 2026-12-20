import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Диспетчер лифтовой системы.
 * <p>
 * Принимает вызовы, выбирает оптимальный лифт по оценке времени ожидания
 * и передаёт пассажира выбранному лифту. Также выполняет переназначение
 * пассажиров, которые не поместились в лифт.
 */
public class Dispatcher {

    private final Config cfg;
    private final List<Elevator> elevators;
    private final SimulationStats stats;
    private final AtomicInteger requestCounter = new AtomicInteger();

    /**
     * @param cfg       конфигурация симуляции
     * @param elevators список лифтов
     * @param stats     сборщик статистики
     */
    public Dispatcher(Config cfg, List<Elevator> elevators, SimulationStats stats) {
        this.cfg = cfg;
        this.elevators = elevators;
        this.stats = stats;
    }

    /**
     * Принимает запрос на вызов и назначает подходящий лифт.
     * Если свободного лифта нет, пассажир помечается как отклонённый.
     *
     * @param req запрос на вызов
     */
    public void submit(Request req) {
        Elevator best = chooseElevator(req);
        if (best == null) {
            stats.recordRejected(req.getPassenger());
            return;
        }
        stats.recordAssigned(req.getPassenger(), best.getId());
        best.assignPassenger(req.getPassenger());
    }

    /**
     * Переназначает пассажиров, которые не смогли уехать на ранее выбранном лифте.
     *
     * @param passengers список пассажиров для переназначения
     */
    public void reassign(List<Passenger> passengers) {
        for (Passenger p : passengers) {
            Request req = new Request(p, System.currentTimeMillis());
            Elevator best = chooseElevator(req);
            if (best == null) {
                stats.recordRejected(p);
                continue;
            }
            if (best.getId() != p.getAssignedElevatorId()) {
                p.setAssignedElevatorId(-1);
                System.out.printf("[Диспетчер] переназначил пассажира #%d -> лифт %d%n", p.getId(), best.getId());
            }
            best.assignPassenger(p);
        }
    }

    private Elevator chooseElevator(Request req) {
        Elevator best = null;
        double bestScore = Double.MAX_VALUE;

        for (Elevator e : elevators) {
            if (e.loadKg() >= cfg.getElevatorCapacityKg()) continue;
            if (e.insideCount() >= cfg.getElevatorCapacityPersons()) continue;

            double score = estimateWait(e, req);
            if (score < bestScore) {
                bestScore = score;
                best = e;
            }
        }
        return best;
    }

    /**
     * Оценивает ожидаемое время ожидания пассажира для заданного лифта.
     * <p>
     * Учитывает расстояние до этажа вызова, попутность направления
     * и текущую загрузку лифта. Чем меньше оценка — тем лучше.
     *
     * @param e   лифт-кандидат
     * @param req запрос
     * @return численная оценка (меньше — лучше)
     */
    private double estimateWait(Elevator e, Request req) {
        int dist = Math.abs(e.getCurrentFloor() - req.getFromFloor());
        Direction d = e.getDirection();

        double score = dist;

        if (d == req.getDirection()) {
            boolean onWay = (d == Direction.UP && e.getCurrentFloor() <= req.getFromFloor())
                    || (d == Direction.DOWN && e.getCurrentFloor() >= req.getFromFloor());
            if (onWay) score *= 0.5;
        } else if (d != Direction.IDLE) {
            score *= 1.8;
        }

        score += e.loadKg() / (double) cfg.getElevatorCapacityKg() * 5.0;
        return score;
    }

    /**
     * @return следующий порядковый номер запроса
     */
    public int nextRequestId() {
        return requestCounter.incrementAndGet();
    }
}