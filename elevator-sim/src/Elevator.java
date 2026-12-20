import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Лифт — отдельный поток симуляции.
 * <p>
 * Реализует алгоритм SCAN: едет в одном направлении, собирает попутные вызовы,
 * затем меняет направление. Перед закрытием дверей контролирует суммарный вес
 * пассажиров в кабине; при перевесе аварийно высаживает последнего вошедшего.
 */
public class Elevator implements Runnable {

    private final int id;
    private final Config cfg;
    private Dispatcher dispatcher;
    private final SimulationStats stats;

    private int currentFloor = 1;
    private volatile Direction direction = Direction.IDLE;

    private final NavigableSet<Integer> destinations = new ConcurrentSkipListSet<>();
    private final Map<Integer, List<Passenger>> waitingOutside = new ConcurrentHashMap<>();
    private final List<Passenger> inside = new CopyOnWriteArrayList<>();

    private int currentWeightKg = 0;

    private final AtomicBoolean running = new AtomicBoolean(true);
    private final BlockingQueue<Runnable> wakeups = new LinkedBlockingQueue<>();

    /**
     * @param id    идентификатор лифта
     * @param cfg   конфигурация симуляции
     * @param stats сборщик статистики
     */
    public Elevator(int id, Config cfg, SimulationStats stats) {
        this.id = id;
        this.cfg = cfg;
        this.stats = stats;
    }

    /**
     * Устанавливает диспетчера для переназначения пассажиров.
     *
     * @param dispatcher диспетчер
     */
    public void setDispatcher(Dispatcher dispatcher) {
        this.dispatcher = dispatcher;
    }

    /**
     * @return идентификатор лифта
     */
    public int getId() { return id; }

    /**
     * Назначает пассажира лифту: помещает его в очередь ожидания на его этаже.
     *
     * @param p пассажир
     */
    public synchronized void assignPassenger(Passenger p) {
        waitingOutside.computeIfAbsent(p.getFromFloor(), k -> new CopyOnWriteArrayList<>()).add(p);
        p.setAssignedElevatorId(id);
        wakeups.offer(() -> {});
    }

    /**
     * @return текущий этаж лифта
     */
    public synchronized int getCurrentFloor() { return currentFloor; }

    /**
     * @return текущее направление движения
     */
    public synchronized Direction getDirection() { return direction; }

    /**
     * @return текущая загрузка кабины в кг
     */
    public synchronized int loadKg() { return currentWeightKg; }

    /**
     * @return количество пассажиров в кабине
     */
    public synchronized int insideCount() { return inside.size(); }

    /**
     * Сигнализирует лифту о необходимости остановки.
     */
    public void shutdown() {
        running.set(false);
        wakeups.offer(() -> {});
    }

    /**
     * Основной цикл потока лифта.
     */
    @Override
    public void run() {
        log("стартует на этаже " + currentFloor);
        while (running.get()) {
            try {
                dropOffIfNeeded();
                pickUpIfNeeded();

                Direction dir = decideDirection();
                if (dir == Direction.IDLE) {
                    Runnable w = wakeups.poll(200, TimeUnit.MILLISECONDS);
                    if (w != null) w.run();
                    continue;
                }

                direction = dir;
                int nextFloor = clamp(currentFloor + (dir == Direction.UP ? 1 : -1));
                if (nextFloor == currentFloor) {
                    direction = Direction.IDLE;
                    continue;
                }

                Thread.sleep(cfg.getFloorTravelMs());
                currentFloor = nextFloor;
                log("едет " + dir + " -> этаж " + currentFloor);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        log("остановлен");
    }

    private void dropOffIfNeeded() throws InterruptedException {
        List<Passenger> toDrop = new ArrayList<>();
        for (Passenger p : inside) {
            if (p.getToFloor() == currentFloor) toDrop.add(p);
        }
        if (toDrop.isEmpty()) return;

        openDoors();
        for (Passenger p : toDrop) {
            inside.remove(p);
            currentWeightKg -= p.getWeight();
            p.markDropoff(System.currentTimeMillis());
            stats.recordCompleted(p);
            log("вышел пассажир #" + p.getId() + " (вес " + p.getWeight() + "), загрузка " + currentWeightKg + " кг");
        }
        closeDoors();
    }

    private void pickUpIfNeeded() throws InterruptedException {
        List<Passenger> waiting = waitingOutside.get(currentFloor);
        if (waiting == null || waiting.isEmpty()) return;

        List<Passenger> candidates = new ArrayList<>();
        for (Passenger p : waiting) {
            if (direction == Direction.IDLE || p.getDirection() == direction) {
                candidates.add(p);
            }
        }
        if (candidates.isEmpty()) return;

        openDoors();

        for (Passenger p : candidates) {
            if (!canBoard(p)) {
                log("пассажир #" + p.getId() + " не помещается (вес " + (currentWeightKg + p.getWeight())
                        + "/" + cfg.getElevatorCapacityKg() + " кг)");
                continue;
            }
            waiting.remove(p);
            inside.add(p);
            currentWeightKg += p.getWeight();
            p.markBoard(System.currentTimeMillis());
            destinations.add(p.getToFloor());
            Thread.sleep(cfg.getBoardingTimePerPersonMs());
            log("вошёл пассажир #" + p.getId() + " -> этаж " + p.getToFloor()
                    + ", загрузка " + currentWeightKg + " кг, в кабине " + inside.size());
        }

        if (!waiting.isEmpty()) {
            List<Passenger> remaining = new ArrayList<>(waiting);
            waiting.clear();
            if (dispatcher != null) dispatcher.reassign(remaining);
        }

        closeDoors();
    }

    private boolean canBoard(Passenger p) {
        return inside.size() < cfg.getElevatorCapacityPersons()
                && currentWeightKg + p.getWeight() <= cfg.getElevatorCapacityKg();
    }

    private void openDoors() throws InterruptedException {
        log("открывает двери");
        Thread.sleep(cfg.getDoorOpenMs());
    }

    private void closeDoors() throws InterruptedException {
        if (currentWeightKg > cfg.getElevatorCapacityKg()) {
            log("ПРЕВЫШЕНИЕ ВЕСА! " + currentWeightKg + " > " + cfg.getElevatorCapacityKg());
            while (!inside.isEmpty() && currentWeightKg > cfg.getElevatorCapacityKg()) {
                Passenger last = inside.remove(inside.size() - 1);
                currentWeightKg -= last.getWeight();
                last.resetBoard();
                if (dispatcher != null) dispatcher.reassign(List.of(last));
                log("высажен #" + last.getId() + " по перевесу");
            }
        }
        Thread.sleep(cfg.getDoorCloseMs());
        log("закрывает двери (вес " + currentWeightKg + "/" + cfg.getElevatorCapacityKg() + " кг)");
    }

    /**
     * Определяет направление движения по алгоритму SCAN.
     *
     * @return направление движения (UP/DOWN/IDLE)
     */
    private Direction decideDirection() {
        boolean hasUp = destinations.higher(currentFloor) != null;
        boolean hasDown = destinations.lower(currentFloor) != null;

        for (Map.Entry<Integer, List<Passenger>> e : waitingOutside.entrySet()) {
            if (e.getValue().isEmpty()) continue;
            int f = e.getKey();
            if (f > currentFloor) hasUp = true;
            if (f < currentFloor) hasDown = true;
        }

        if (!hasUp && !hasDown) return Direction.IDLE;
        if (direction == Direction.UP && hasUp) return Direction.UP;
        if (direction == Direction.DOWN && hasDown) return Direction.DOWN;
        return hasUp ? Direction.UP : Direction.DOWN;
    }

    private int clamp(int f) {
        return Math.max(1, Math.min(cfg.getFloors(), f));
    }

    private void log(String msg) {
        System.out.printf("[Лифт %d | t=%d] %s%n", id, System.currentTimeMillis() % 100000, msg);
    }
}