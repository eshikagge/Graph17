package graph;

import java.util.Locale;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Графический интерфейс генерации и анализа направленного графа. */
public final class GraphApplication extends Application {
    private static final Logger LOG = LogManager.getLogger(GraphApplication.class);
    private final TextField nodes = new TextField("6");
    private final TextField loops = new TextField("4");
    private final TextField seed = new TextField("17");
    private final Label limit = new Label();
    private final Label status = new Label("Введите параметры графа.");
    private final Label result = new Label("Расчет еще не выполнен.");
    private final Button calculate = new Button("Рассчитать по Мейсону");
    private final Canvas canvas = new Canvas(900, 600);
    private DirectedGraph graph;
    private int expected;

    /** Создает экземпляр приложения для JavaFX. */
    public GraphApplication() { }

    /**
     * Создает главное окно, поля параметров и область результата.
     * @param stage главное окно JavaFX
     */
    @Override
    public void start(Stage stage) {
        LOG.info("Приложение запущено");
        nodes.setPrefColumnCount(4);
        loops.setPrefColumnCount(5);
        seed.setPrefColumnCount(8);
        Button generate = new Button("Сгенерировать граф");
        generate.setOnAction(event -> generateGraph());
        calculate.setDisable(true);
        calculate.setOnAction(event -> measure());
        nodes.textProperty().addListener((obs, oldValue, newValue) -> updateLimit());
        updateLimit();
        HBox params = new HBox(10, new Label("Узлы:"), nodes,
                new Label("Петли:"), loops, new Label("Seed:"), seed, generate);
        ScrollPane scroll = new ScrollPane(canvas);
        scroll.setPannable(true);
        VBox root = new VBox(10, new Label("Направленный граф — формула Мейсона"),
                params, limit, scroll, new HBox(12, calculate, status), result);
        root.setPadding(new Insets(12));
        status.setWrapText(true);
        result.setWrapText(true);
        stage.setTitle("Расчет количества петель направленного графа");
        stage.setScene(new Scene(root, 950, 770));
        stage.show();
    }

    /** Обновляет подсказку о допустимом диапазоне числа петель. */
    private void updateLimit() {
        try {
            int n = Integer.parseInt(nodes.getText().trim());
            limit.setText("Допустимое число петель: 0–" + GraphGenerator.maxLoops(n));
        } catch (IllegalArgumentException ex) {
            limit.setText("Введите целое число узлов от 1 до 40.");
        }
    }

    /** Проверяет параметры, генерирует граф и обновляет состояние окна. */
    private void generateGraph() {
        try {
            int n = Integer.parseInt(nodes.getText().trim());
            int k = Integer.parseInt(loops.getText().trim());
            long s = Long.parseLong(seed.getText().trim());
            DirectedGraph created = GraphGenerator.generate(n, k, s);
            graph = created;
            expected = k;
            drawGraph();
            calculate.setDisable(false);
            status.setText("Узлы: " + n + "; дуги: " + graph.edgeCount());
            result.setText("Граф готов. Задано петель: " + k);
            LOG.info("Граф создан: n={}, k={}, seed={}, edges={}", n, k, s, graph.edgeCount());
        } catch (NumberFormatException ex) {
            invalidate("Параметры должны быть целыми числами.");
        } catch (IllegalArgumentException ex) {
            invalidate(ex.getMessage());
        }
    }

    /**
     * Сбрасывает состояние после ошибочного ввода.
     * @param message описание ошибки
     */
    private void invalidate(String message) {
        graph = null;
        calculate.setDisable(true);
        canvas.getGraphicsContext2D().clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        status.setText(message);
        result.setText("Расчет недоступен.");
        LOG.warn("Ошибка ввода: {}", message);
    }

    /** Выполняет расчет и выводит число петель и длительность. */
    private void measure() {
        if (graph == null) return;
        try {
            Measurement m = Measurement.calculate(graph);
            result.setText(String.format(Locale.ROOT,
                    "Задано: %d | Найдено: %d | Δ: %d | Время: %d нс (%.6f мс) | %s",
                    expected, m.loops(), 1 - m.loops(), m.nanos(), m.millis(),
                    expected == m.loops() ? "Совпадает" : "Расхождение"));
            LOG.info("Расчет: expected={}, actual={}, ns={}", expected, m.loops(), m.nanos());
        } catch (ArithmeticException ex) {
            result.setText("Переполнение счетчика петель.");
            LOG.error("Ошибка расчета", ex);
        }
    }

    /** Рисует вершины по окружности и дуги со стрелками. */
    private void drawGraph() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        int n = graph.size();
        double[] x = new double[n];
        double[] y = new double[n];
        for (int i = 0; i < n; i++) {
            double angle = 2 * Math.PI * i / n - Math.PI / 2;
            x[i] = 450 + (n == 1 ? 0 : 400 * Math.cos(angle));
            y[i] = 300 + (n == 1 ? 0 : 255 * Math.sin(angle));
        }
        double radius = n > 25 ? 13 : 17;
        gc.setStroke(Color.SLATEGRAY);
        gc.setFill(Color.SLATEGRAY);
        gc.setLineWidth(1.15);
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < graph.degree(i); j++) {
                int to = graph.neighbor(i, j);
                arrow(gc, x[i], y[i], x[to], y[to], radius, graph.hasEdge(to, i));
            }
        }
        for (int i = 0; i < n; i++) {
            gc.setFill(Color.LIGHTBLUE);
            gc.fillOval(x[i] - radius, y[i] - radius, radius * 2, radius * 2);
            gc.setStroke(Color.DARKBLUE);
            gc.strokeOval(x[i] - radius, y[i] - radius, radius * 2, radius * 2);
            gc.setFill(Color.BLACK);
            gc.fillText(Integer.toString(i + 1), x[i] - 6, y[i] + 4);
        }
    }

    /**
     * Рисует дугу со стрелкой; встречные дуги смещаются в разные стороны.
     * @param gc графический контекст
     * @param x1 абсцисса начала
     * @param y1 ордината начала
     * @param x2 абсцисса конца
     * @param y2 ордината конца
     * @param radius радиус вершины
     * @param reverse наличие встречной дуги
     */
    private void arrow(GraphicsContext gc, double x1, double y1, double x2,
                       double y2, double radius, boolean reverse) {
        double angle = Math.atan2(y2 - y1, x2 - x1);
        double offset = reverse ? 6 : 0;
        double ox = -Math.sin(angle) * offset;
        double oy = Math.cos(angle) * offset;
        double pad = Math.sqrt(radius * radius - offset * offset);
        double sx = x1 + Math.cos(angle) * pad + ox;
        double sy = y1 + Math.sin(angle) * pad + oy;
        double ex = x2 - Math.cos(angle) * pad + ox;
        double ey = y2 - Math.sin(angle) * pad + oy;
        gc.strokeLine(sx, sy, ex, ey);
        gc.fillPolygon(new double[]{ex, ex - 10 * Math.cos(angle - 0.45),
                ex - 10 * Math.cos(angle + 0.45)},
                new double[]{ey, ey - 10 * Math.sin(angle - 0.45),
                ey - 10 * Math.sin(angle + 0.45)}, 3);
    }

    /** Записывает событие завершения приложения. */
    @Override
    public void stop() { LOG.info("Приложение завершено"); }
}
