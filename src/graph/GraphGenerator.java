package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Генератор графов с точно заданным количеством простых циклов. */
public final class GraphGenerator {
    /** Запрещает создание экземпляров служебного класса. */
    private GraphGenerator() { }

    /**
     * Определяет верхний предел количества циклов для выбранной конструкции.
     * @param nodes число вершин
     * @return максимально допустимое число циклов генератора
     */
    public static int maxLoops(int nodes) {
        if (nodes < 1 || nodes > 40) {
            throw new IllegalArgumentException("Число узлов: от 1 до 40");
        }
        int m = nodes - 1;
        int left = m / 2;
        return m + left * (m - left);
    }

    /**
     * Создает граф с заданным числом циклов с воспроизводимым перемешиванием.
     * @param nodes число узлов
     * @param loops требуемое число простых циклов
     * @param seed начальное значение генератора случайных чисел
     * @return сгенерированный граф
     * @throws IllegalArgumentException при недопустимых параметрах
     */
    public static DirectedGraph generate(int nodes, int loops, long seed) {
        int max = maxLoops(nodes);
        if (loops < 0 || loops > max) {
            throw new IllegalArgumentException("Число петель: от 0 до " + max);
        }
        Random random = new Random(seed);
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < nodes; i++) order.add(i);
        Collections.shuffle(order, random);
        boolean[][] edges = new boolean[nodes][nodes];
        int hub = order.get(0);
        int spokes = Math.min(loops, nodes - 1);
        for (int i = 1; i < nodes; i++) {
            int v = order.get(i);
            edges[hub][v] = true;
            if (i <= spokes) edges[v][hub] = true;
        }
        int remaining = loops - spokes;
        int split = (nodes - 1) / 2;
        List<int[]> candidates = new ArrayList<>();
        for (int i = 1; i <= split; i++) {
            for (int j = split + 1; j < nodes; j++) {
                candidates.add(new int[]{order.get(i), order.get(j)});
            }
        }
        Collections.shuffle(candidates, random);
        for (int i = 0; i < remaining; i++) {
            int[] edge = candidates.get(i);
            edges[edge[0]][edge[1]] = true;
        }
        return new DirectedGraph(edges);
    }
}
