package graph;

/** Подсчет индивидуальных контуров из первого суммарного члена формулы Мейсона. */
public final class MasonCounter {
    /** Запрещает создание экземпляров служебного класса. */
    private MasonCounter() { }

    /**
     * Вычисляет число простых направленных циклов при единичных усилениях.
     * @param graph направленный граф
     * @return сумма усилений отдельных контуров, равная их числу
     * @throws ArithmeticException при переполнении счетчика
     */
    public static long count(DirectedGraph graph) {
        boolean[] visited = new boolean[graph.size()];
        long sum = 0;
        for (int start = 0; start < graph.size(); start++) {
            visited[start] = true;
            sum = Math.addExact(sum, visit(graph, start, start, visited));
            visited[start] = false;
        }
        return sum;
    }

    /**
     * Продолжает простой путь, замыкая его только на минимальной вершине.
     * @param graph граф
     * @param start начальная вершина
     * @param current текущая вершина
     * @param visited признаки вершин текущего пути
     * @return число найденных замыканий пути
     */
    private static long visit(DirectedGraph graph, int start, int current,
                              boolean[] visited) {
        long sum = 0;
        for (int i = 0; i < graph.degree(current); i++) {
            int next = graph.neighbor(current, i);
            if (next == start) {
                sum = Math.addExact(sum, 1);
            } else if (next > start && !visited[next]) {
                visited[next] = true;
                sum = Math.addExact(sum, visit(graph, start, next, visited));
                visited[next] = false;
            }
        }
        return sum;
    }
}
