import java.util.*;

/**
 * Формирует и печатает итоговый отчёт по результатам симуляции.
 */
public class ReportPrinter {

    /**
     * Печатает отчёт в стандартный поток вывода.
     *
     * @param cfg   конфигурация симуляции
     * @param stats накопленная статистика
     */
    public static void print(Config cfg, SimulationStats stats) {
        List<Passenger> completed = stats.getCompleted();
        List<Passenger> rejected = stats.getRejected();

        System.out.println();
        System.out.println("================= ИТОГОВЫЙ ОТЧЁТ =================");
        System.out.printf("Этажей: %d | Лифтов: %d | Грузоподъёмность: %d кг / %d чел.%n",
                cfg.getFloors(), cfg.getElevators(),
                cfg.getElevatorCapacityKg(), cfg.getElevatorCapacityPersons());
        System.out.printf("Сгенерировано вызовов: %d%n", cfg.getTotalRequests());
        System.out.printf("Обслужено: %d | Отклонено: %d%n", completed.size(), rejected.size());
        System.out.println("------------------------------------------------");

        List<Passenger> valid = new ArrayList<>();
        for (Passenger p : completed) {
            if (p.waitTimeMs() >= 0 && p.rideTimeMs() >= 0 && p.totalTimeMs() >= 0) {
                valid.add(p);
            }
        }

        if (!valid.isEmpty()) {
            DoubleSummaryStatistics wait = valid.stream()
                    .mapToDouble(Passenger::waitTimeMs).summaryStatistics();
            DoubleSummaryStatistics ride = valid.stream()
                    .mapToDouble(Passenger::rideTimeMs).summaryStatistics();
            DoubleSummaryStatistics total = valid.stream()
                    .mapToDouble(Passenger::totalTimeMs).summaryStatistics();

            System.out.printf("Ожидание вызова (мс):  avg=%.1f, min=%.0f, max=%.0f%n",
                    wait.getAverage(), wait.getMin(), wait.getMax());
            System.out.printf("Время в пути (мс):     avg=%.1f, min=%.0f, max=%.0f%n",
                    ride.getAverage(), ride.getMin(), ride.getMax());
            System.out.printf("Полное время (мс):     avg=%.1f, min=%.0f, max=%.0f%n",
                    total.getAverage(), total.getMin(), total.getMax());
        }

        System.out.println("------------------------------------------------");
        System.out.println("Распределение пассажиров по лифтам:");
        Map<Integer, Integer> assigned = new TreeMap<>();
        stats.getAssignedPerElevator().forEach((k, v) -> assigned.put(k, v.get()));
        assigned.forEach((id, cnt) -> System.out.printf("  Лифт %d: %d пассажиров%n", id, cnt));

        System.out.println("=================================================");
    }
}