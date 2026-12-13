package graph;

/** Результат измерения одного запуска алгоритма Мейсона. */
public final class Measurement {
    private final long loops;
    private final long nanos;

    /**
     * Сохраняет число циклов и длительность.
     * @param loops число циклов
     * @param nanos длительность в наносекундах
     */
    private Measurement(long loops, long nanos) {
        this.loops = loops;
        this.nanos = nanos;
    }

    /**
     * Измеряет только выполнение подсчета, без генерации и отрисовки.
     * @param graph готовый граф
     * @return результат измерения
     */
    public static Measurement calculate(DirectedGraph graph) {
        long start = System.nanoTime();
        long loops = MasonCounter.count(graph);
        long elapsed = System.nanoTime() - start;
        return new Measurement(loops, elapsed);
    }

    /** @return число найденных петель */
    public long loops() { return loops; }

    /** @return длительность в наносекундах */
    public long nanos() { return nanos; }

    /** @return длительность в миллисекундах */
    public double millis() { return nanos / 1_000_000.0; }
}
