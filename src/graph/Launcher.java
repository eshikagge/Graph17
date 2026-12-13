package graph;

/** Точка входа для запуска из JAR. */
public final class Launcher {
    /** Запрещает создание экземпляров. */
    private Launcher() { }

    /**
     * Передает управление JavaFX.
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        javafx.application.Application.launch(GraphApplication.class, args);
    }
}
