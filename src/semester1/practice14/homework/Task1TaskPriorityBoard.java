package semester1.practice14.homework;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.Map;

enum Priority {
    LOW, MEDIUM, HIGH, CRITICAL
}

public class Task1TaskPriorityBoard {
    private final EnumMap<Priority, ArrayList<String>> board = new EnumMap<>(Priority.class);

    public void addTask(Priority priority, String task) {
        if (priority == null || task == null || task.trim().isEmpty()) return;
        ArrayList<String> tasks = board.getOrDefault(priority, new ArrayList<>());
        tasks.add(task);
        board.put(priority, tasks);
    }

    public int getTasksCount(Priority priority) {
        if (priority == null) return 0;
        return board.getOrDefault(priority, new ArrayList<>()).size();
    }

    public int getTotalTasksCount() {
        int total = 0;
        for (Priority p : Priority.values()) total += getTasksCount(p);
        return total;
    }

    public EnumMap<Priority, ArrayList<String>> getBoardCopy() {
        EnumMap<Priority, ArrayList<String>> copy = new EnumMap<>(Priority.class);
        for (Map.Entry<Priority, ArrayList<String>> entry : board.entrySet()) {
            copy.put(entry.getKey(), new ArrayList<>(entry.getValue()));
        }
        return copy;
    }

    public static int removeCompletedTasks(EnumMap<Priority, ArrayList<String>> board) {
        int removed = 0;
        for (Map.Entry<Priority, ArrayList<String>> entry : board.entrySet()) {
            Iterator<String> it = entry.getValue().iterator();
            while (it.hasNext()) {
                String task = it.next();
                if (task.contains("[DONE]")) {
                    it.remove();
                    removed++;
                    System.out.println("  [" + entry.getKey() + "] видалено: " + task);
                }
            }
        }
        return removed;
    }

    private static void printBoard(EnumMap<Priority, ArrayList<String>> board) {
        for (Map.Entry<Priority, ArrayList<String>> entry : board.entrySet()) {
            System.out.printf("  %-8s (%d шт.): %s%n", entry.getKey(), entry.getValue().size(), entry.getValue());
        }
    }

    public static void main(String[] args) {
        Task1TaskPriorityBoard manager = new Task1TaskPriorityBoard();
        manager.addTask(Priority.LOW, "Оновити README проєкту");
        manager.addTask(Priority.LOW, "Очистити старі логи [DONE]");
        manager.addTask(Priority.MEDIUM, "Додати unit-тести для сервісу");
        manager.addTask(Priority.MEDIUM, "Налаштувати GitHub Actions [DONE]");
        manager.addTask(Priority.HIGH, "Оптимізувати SQL-запит");
        manager.addTask(Priority.HIGH, "Виправити баг авторизації [DONE]");
        manager.addTask(Priority.CRITICAL, "Усунути витік пам'яті на проді");
        manager.addTask(Priority.CRITICAL, "Відновити резервну копію БД [DONE]");

        System.out.println("ДОШКА ПРІОРИТЕТІВ ЗАДАЧ (EnumMap)");
        printBoard(manager.board);
        System.out.println("Всього задач: " + manager.getTotalTasksCount());
        assert manager.getTotalTasksCount() == 8;
        assert manager.getTasksCount(Priority.LOW) == 2 && manager.getTasksCount(Priority.CRITICAL) == 2;

        boolean nullRejected = false;
        try {
            manager.board.put(null, new ArrayList<>());
        } catch (NullPointerException e) {
            nullRejected = true;
            System.out.println("Перехоплено NullPointerException: EnumMap не дозволяє null-ключі (індексація через ordinal()).");
        }
        assert nullRejected;

        System.out.println("\nОчищення виконаних задач ([DONE]):");
        int removed = removeCompletedTasks(manager.board);
        System.out.println("Видалено задач: " + removed);

        System.out.println("\nАктуальний стан дошки:");
        printBoard(manager.board);
        System.out.println("Залишилось активних задач: " + manager.getTotalTasksCount());
        assert removed == 4 && manager.getTotalTasksCount() == 4;
        for (Priority p : Priority.values()) {
            assert manager.getTasksCount(p) == 1;
        }
    }
}
