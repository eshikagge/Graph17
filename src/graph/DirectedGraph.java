package graph;

import java.util.ArrayList;
import java.util.List;

/** Неизменяемый направленный граф без параллельных дуг и самопетель. */
public final class DirectedGraph {
    private final boolean[][] edges;
    private final int[][] neighbors;

    /**
     * Создает граф по квадратной матрице смежности.
     * @param matrix матрица смежности
     * @throws IllegalArgumentException при недопустимой матрице
     */
    public DirectedGraph(boolean[][] matrix) {
        if (matrix == null || matrix.length < 1 || matrix.length > 40) {
            throw new IllegalArgumentException("Число узлов: от 1 до 40");
        }
        int n = matrix.length;
        edges = new boolean[n][n];
        neighbors = new int[n][];
        for (int i = 0; i < n; i++) {
            if (matrix[i] == null || matrix[i].length != n || matrix[i][i]) {
                throw new IllegalArgumentException("Некорректная матрица смежности");
            }
            List<Integer> row = new ArrayList<>();
            for (int j = 0; j < n; j++) {
                edges[i][j] = matrix[i][j];
                if (edges[i][j]) row.add(j);
            }
            neighbors[i] = new int[row.size()];
            for (int j = 0; j < row.size(); j++) neighbors[i][j] = row.get(j);
        }
    }

    /** @return количество вершин */
    public int size() { return edges.length; }

    /**
     * Проверяет наличие дуги.
     * @param from начало
     * @param to конец
     * @return наличие дуги
     */
    public boolean hasEdge(int from, int to) { return edges[from][to]; }

    /**
     * Возвращает число исходящих дуг вершины.
     * @param vertex вершина
     * @return число соседей
     */
    public int degree(int vertex) { return neighbors[vertex].length; }

    /**
     * Возвращает соседа по индексу в списке смежности.
     * @param vertex вершина
     * @param index индекс соседа
     * @return номер соседа
     */
    public int neighbor(int vertex, int index) { return neighbors[vertex][index]; }

    /** @return число дуг графа */
    public int edgeCount() {
        int count = 0;
        for (int[] row : neighbors) count += row.length;
        return count;
    }
}
