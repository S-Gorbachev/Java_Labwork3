import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Точка входа в симуляцию лифтовой системы.
 * <p>
 * Создаёт лифты и диспетчера, запускает потоки лифтов и генератор вызовов,
 * дожидается завершения и печатает итоговый отчёт.
 */
public class Main {

    /**
     * Запускает симуляцию.
     *
     * @param args аргументы командной строки (не используются)
     * @throws Exception при ошибках запуска потоков
     */
    public static void main(String[] args) throws Exception {
        Config cfg = Config.builder()
                .floors(10)
                .elevators(3)
                .elevatorCapacityKg(400)
                .elevatorCapacityPersons(5)
                .avgPassengerWeightKg(75)
                .passengerWeightJitterKg(25)
                .floorTravelMs(400)
                .doorOpenMs(250)
                .boardingTimePerPersonMs(150)
                .doorCloseMs(200)
                .requestIntervalMinMs(300)
                .requestIntervalMaxMs(1200)
                .totalRequests(40)
                .simulationDurationMs(30_000)
                .randomSeed(42L)
                .build();

        Random rnd = new Random(cfg.getRandomSeed());
        SimulationStats stats = new SimulationStats();

        List<Elevator> elevators = new ArrayList<>();
        for (int i = 1; i <= cfg.getElevators(); i++) {
            elevators.add(new Elevator(i, cfg, stats));
        }

        Dispatcher dispatcher = new Dispatcher(cfg, elevators, stats);
        for (Elevator e : elevators) e.setDispatcher(dispatcher);

        List<Thread> threads = new ArrayList<>();
        for (Elevator e : elevators) {
            Thread t = new Thread(e, "Elevator-" + e.getId());
            threads.add(t);
            t.start();
        }

        AtomicInteger passengerId = new AtomicInteger();
        long endAt = System.currentTimeMillis() + cfg.getSimulationDurationMs();

        for (int i = 0; i < cfg.getTotalRequests() && System.currentTimeMillis() < endAt; i++) {
            long sleep = cfg.getRequestIntervalMinMs()
                    + (long) (rnd.nextDouble() * (cfg.getRequestIntervalMaxMs() - cfg.getRequestIntervalMinMs()));
            Thread.sleep(sleep);

            int from = 1 + rnd.nextInt(cfg.getFloors());
            int to;
            do { to = 1 + rnd.nextInt(cfg.getFloors()); } while (to == from);

            int weight = cfg.getAvgPassengerWeightKg()
                    + rnd.nextInt(cfg.getPassengerWeightJitterKg() * 2 + 1)
                    - cfg.getPassengerWeightJitterKg();
            weight = Math.max(30, weight);

            int pid = passengerId.incrementAndGet();
            Passenger p = new Passenger(pid, from, to, weight, System.currentTimeMillis());
            Request req = new Request(p, System.currentTimeMillis());

            System.out.printf("[Генератор] Вызов #%d: этаж %d -> %d, вес %d кг%n", pid, from, to, weight);
            dispatcher.submit(req);
        }

        Thread.sleep(2000);
        for (Elevator e : elevators) e.shutdown();
        for (Thread t : threads) t.join(3000);

        ReportPrinter.print(cfg, stats);
    }
}
