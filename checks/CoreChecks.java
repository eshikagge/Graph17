import graph.*;

/** Контрольные проверки без стороннего тестового фреймворка. */
public class CoreChecks {
    private static int passed;

    /**
     * Запускает проверки генератора, счетчика и измерения.
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        System.setOut(new java.io.PrintStream(System.out, true, java.nio.charset.StandardCharsets.UTF_8));
        verify("Один узел", 1, 0, 17);
        verify("Без циклов", 6, 0, 17);
        verify("Две вершины", 2, 1, 17);
        verify("Четыре цикла", 6, 4, 17);
        verify("Смешанные циклы", 6, 8, 17);
        verify("Максимум для 6", 6, 11, 17);
        verify("Другой seed", 6, 8, 991);
        verify("Верхняя граница", 40, 419, 17);
        check("Два непересекающихся цикла", MasonCounter.count(new DirectedGraph(new boolean[][]{
                {false,true,false,false},{true,false,false,false},
                {false,false,false,true},{false,false,true,false}})) == 2);
        check("Полный граф из трех узлов", MasonCounter.count(new DirectedGraph(new boolean[][]{
                {false,true,true},{true,false,true},{true,true,false}})) == 5);
        check("Один цикл длины 4", MasonCounter.count(new DirectedGraph(new boolean[][]{
                {false,true,false,false},{false,false,true,false},
                {false,false,false,true},{true,false,false,false}})) == 1);
        reject("Ноль узлов", () -> GraphGenerator.generate(0, 0, 1));
        reject("Слишком много узлов", () -> GraphGenerator.generate(41, 0, 1));
        reject("Отрицательное число петель", () -> GraphGenerator.generate(5, -1, 1));
        reject("Превышение лимита", () -> GraphGenerator.generate(6, 12, 1));
        reject("Самопетля", () -> new DirectedGraph(new boolean[][]{{true}}));
        reject("Неквадратная матрица", () -> new DirectedGraph(new boolean[][]{{false,false}}));
        int combinations = 0;
        for (int n = 1; n <= 40; n++) {
            for (int k = 0; k <= GraphGenerator.maxLoops(n); k++) {
                if (MasonCounter.count(GraphGenerator.generate(n, k, 17)) != k) {
                    throw new AssertionError("n=" + n + ", k=" + k);
                }
                combinations++;
            }
        }
        check("Перебор всех допустимых пар: " + combinations, true);
        System.out.println("PASSED: " + passed);
    }

    /**
     * Проверяет число вершин, найденных циклов и длительность.
     * @param label название
     * @param n число узлов
     * @param k число циклов
     * @param seed параметр генератора
     */
    private static void verify(String label, int n, int k, long seed) {
        DirectedGraph g = GraphGenerator.generate(n, k, seed);
        Measurement m = Measurement.calculate(g);
        check(label + " (n=" + n + ", k=" + k + ", ns=" + m.nanos() + ")",
                g.size() == n && m.loops() == k && m.nanos() >= 0);
    }

    /**
     * Проверяет ожидаемое отклонение некорректных данных.
     * @param label название
     * @param action проверяемое действие
     */
    private static void reject(String label, Runnable action) {
        try { action.run(); } catch (IllegalArgumentException ex) { check(label, true); return; }
        check(label, false);
    }

    /**
     * Фиксирует результат проверки.
     * @param label название
     * @param ok ожидаемый результат
     */
    private static void check(String label, boolean ok) {
        if (!ok) throw new AssertionError(label);
        passed++;
        System.out.println("OK: " + label);
    }
}
