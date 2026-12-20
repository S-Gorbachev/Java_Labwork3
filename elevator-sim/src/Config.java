/**
 * Конфигурация симуляции лифтовой системы.
 * <p>
 * Класс неизменяемый; создаётся через {@link #builder()}.
 * Все параметры валидируются в {@link Builder#build()}.
 */
public final class Config {

    private final int floors;
    private final int elevators;
    private final int elevatorCapacityKg;
    private final int elevatorCapacityPersons;
    private final int avgPassengerWeightKg;
    private final int passengerWeightJitterKg;

    private final int floorTravelMs;
    private final int doorOpenMs;
    private final int boardingTimePerPersonMs;
    private final int doorCloseMs;

    private final long requestIntervalMinMs;
    private final long requestIntervalMaxMs;
    private final int totalRequests;
    private final long simulationDurationMs;

    private final long randomSeed;

    private Config(Builder b) {
        this.floors = b.floors;
        this.elevators = b.elevators;
        this.elevatorCapacityKg = b.elevatorCapacityKg;
        this.elevatorCapacityPersons = b.elevatorCapacityPersons;
        this.avgPassengerWeightKg = b.avgPassengerWeightKg;
        this.passengerWeightJitterKg = b.passengerWeightJitterKg;
        this.floorTravelMs = b.floorTravelMs;
        this.doorOpenMs = b.doorOpenMs;
        this.boardingTimePerPersonMs = b.boardingTimePerPersonMs;
        this.doorCloseMs = b.doorCloseMs;
        this.requestIntervalMinMs = b.requestIntervalMinMs;
        this.requestIntervalMaxMs = b.requestIntervalMaxMs;
        this.totalRequests = b.totalRequests;
        this.simulationDurationMs = b.simulationDurationMs;
        this.randomSeed = b.randomSeed;
    }

    /**
     * @return количество этажей в доме (N)
     */
    public int getFloors() { return floors; }

    /**
     * @return количество лифтов (M)
     */
    public int getElevators() { return elevators; }

    /**
     * @return грузоподъёмность одного лифта в килограммах
     */
    public int getElevatorCapacityKg() { return elevatorCapacityKg; }

    /**
     * @return максимальное количество человек в одном лифте
     */
    public int getElevatorCapacityPersons() { return elevatorCapacityPersons; }

    /**
     * @return средний вес пассажира в килограммах
     */
    public int getAvgPassengerWeightKg() { return avgPassengerWeightKg; }

    /**
     * @return разброс веса пассажира относительно среднего (в кг, в обе стороны)
     */
    public int getPassengerWeightJitterKg() { return passengerWeightJitterKg; }

    /**
     * @return время проезда одного этажа в миллисекундах
     */
    public int getFloorTravelMs() { return floorTravelMs; }

    /**
     * @return время открытия дверей в миллисекундах
     */
    public int getDoorOpenMs() { return doorOpenMs; }

    /**
     * @return время посадки одного пассажира в миллисекундах
     */
    public int getBoardingTimePerPersonMs() { return boardingTimePerPersonMs; }

    /**
     * @return время закрытия дверей в миллисекундах
     */
    public int getDoorCloseMs() { return doorCloseMs; }

    /**
     * @return минимальный интервал между вызовами в миллисекундах
     */
    public long getRequestIntervalMinMs() { return requestIntervalMinMs; }

    /**
     * @return максимальный интервал между вызовами в миллисекундах
     */
    public long getRequestIntervalMaxMs() { return requestIntervalMaxMs; }

    /**
     * @return общее количество вызовов, которое нужно сгенерировать
     */
    public int getTotalRequests() { return totalRequests; }

    /**
     * @return максимальная длительность работы генератора вызовов в миллисекундах
     */
    public long getSimulationDurationMs() { return simulationDurationMs; }

    /**
     * @return зерно генератора случайных чисел для воспроизводимости
     */
    public long getRandomSeed() { return randomSeed; }

    /**
     * @return новый билдер конфигурации со значениями по умолчанию
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Билдер для пошагового создания {@link Config}.
     */
    public static final class Builder {
        private int floors = 10;
        private int elevators = 3;
        private int elevatorCapacityKg = 400;
        private int elevatorCapacityPersons = 5;
        private int avgPassengerWeightKg = 75;
        private int passengerWeightJitterKg = 25;

        private int floorTravelMs = 400;
        private int doorOpenMs = 250;
        private int boardingTimePerPersonMs = 150;
        private int doorCloseMs = 200;

        private long requestIntervalMinMs = 300;
        private long requestIntervalMaxMs = 1200;
        private int totalRequests = 40;
        private long simulationDurationMs = 30_000;

        private long randomSeed = 42L;

        /**
         * @param v количество этажей
         * @return этот билдер
         */
        public Builder floors(int v) { this.floors = v; return this; }

        /**
         * @param v количество лифтов
         * @return этот билдер
         */
        public Builder elevators(int v) { this.elevators = v; return this; }

        /**
         * @param v грузоподъёмность лифта в кг
         * @return этот билдер
         */
        public Builder elevatorCapacityKg(int v) { this.elevatorCapacityKg = v; return this; }

        /**
         * @param v максимальное количество человек в лифте
         * @return этот билдер
         */
        public Builder elevatorCapacityPersons(int v) { this.elevatorCapacityPersons = v; return this; }

        /**
         * @param v средний вес пассажира в кг
         * @return этот билдер
         */
        public Builder avgPassengerWeightKg(int v) { this.avgPassengerWeightKg = v; return this; }

        /**
         * @param v разброс веса пассажира в кг
         * @return этот билдер
         */
        public Builder passengerWeightJitterKg(int v) { this.passengerWeightJitterKg = v; return this; }

        /**
         * @param v время проезда одного этажа в мс
         * @return этот билдер
         */
        public Builder floorTravelMs(int v) { this.floorTravelMs = v; return this; }

        /**
         * @param v время открытия дверей в мс
         * @return этот билдер
         */
        public Builder doorOpenMs(int v) { this.doorOpenMs = v; return this; }

        /**
         * @param v время посадки одного пассажира в мс
         * @return этот билдер
         */
        public Builder boardingTimePerPersonMs(int v) { this.boardingTimePerPersonMs = v; return this; }

        /**
         * @param v время закрытия дверей в мс
         * @return этот билдер
         */
        public Builder doorCloseMs(int v) { this.doorCloseMs = v; return this; }

        /**
         * @param v минимальный интервал между вызовами в мс
         * @return этот билдер
         */
        public Builder requestIntervalMinMs(long v) { this.requestIntervalMinMs = v; return this; }

        /**
         * @param v максимальный интервал между вызовами в мс
         * @return этот билдер
         */
        public Builder requestIntervalMaxMs(long v) { this.requestIntervalMaxMs = v; return this; }

        /**
         * @param v общее количество вызовов
         * @return этот билдер
         */
        public Builder totalRequests(int v) { this.totalRequests = v; return this; }

        /**
         * @param v длительность работы генератора вызовов в мс
         * @return этот билдер
         */
        public Builder simulationDurationMs(long v) { this.simulationDurationMs = v; return this; }

        /**
         * @param v зерно генератора случайных чисел
         * @return этот билдер
         */
        public Builder randomSeed(long v) { this.randomSeed = v; return this; }

        /**
         * Валидирует параметры и создаёт {@link Config}.
         *
         * @return неизменяемая конфигурация
         * @throws IllegalArgumentException если какой-либо параметр некорректен
         */
        public Config build() {
            validate();
            return new Config(this);
        }

        private void validate() {
            if (floors < 2) throw new IllegalArgumentException("floors должно быть >= 2");
            if (elevators < 1) throw new IllegalArgumentException("elevators должно быть >= 1");
            if (elevatorCapacityKg < avgPassengerWeightKg)
                throw new IllegalArgumentException("elevatorCapacityKg должно быть >= avgPassengerWeightKg");
            if (elevatorCapacityPersons < 1)
                throw new IllegalArgumentException("elevatorCapacityPersons должно быть >= 1");
            if (avgPassengerWeightKg <= 0)
                throw new IllegalArgumentException("avgPassengerWeightKg должно быть > 0");
            if (passengerWeightJitterKg < 0)
                throw new IllegalArgumentException("passengerWeightJitterKg должно быть >= 0");
            if (floorTravelMs <= 0 || doorOpenMs <= 0 || doorCloseMs <= 0 || boardingTimePerPersonMs < 0)
                throw new IllegalArgumentException("временные параметры должны быть > 0");
            if (requestIntervalMinMs <= 0 || requestIntervalMinMs > requestIntervalMaxMs)
                throw new IllegalArgumentException("интервалы вызовов заданы некорректно");
            if (totalRequests < 0)
                throw new IllegalArgumentException("totalRequests должно быть >= 0");
            if (simulationDurationMs <= 0)
                throw new IllegalArgumentException("simulationDurationMs должно быть > 0");
        }
    }
}