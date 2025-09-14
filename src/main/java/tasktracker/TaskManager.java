package tasktracker;

import java.nio.file.*;
import java.util.*;
import java.util.logging.Logger;
import java.nio.charset.StandardCharsets;

public class TaskManager {
    private static final String TASKS_FILE = "tasks.json";
    private static final String EMPTY_JSON_ARRAY = "[]";
    private static final String TASK_NOT_FOUND = "Task not found";
    private static final String TASK_PREFIX = "Task ";
    private static final Logger LOGGER = Logger.getLogger(TaskManager.class.getName());

    public List<Task> loadTasks() {
        try {
            Path path = Paths.get(TASKS_FILE);
            if (!Files.exists(path)) {
                return new ArrayList<>(); // ✅ Diamond operator
            }
            String content = new String(Files.readAllBytes(path), StandardCharsets.UTF_8).trim();
            if (content.isEmpty() || EMPTY_JSON_ARRAY.equals(content)) {
                return new ArrayList<>(); // ✅ Diamond operator
            }
            return parseTasksFromJson(content);
        } catch (Exception e) {
            return new ArrayList<>(); // ✅ Diamond operator
        }
    }

    private List<Task> parseTasksFromJson(String content) {
        List<Task> tasks = new ArrayList<>(); // ✅ Diamond operator

        // Remover corchetes externos
        content = content.trim();
        if (content.startsWith("[")) {
            content = content.substring(1);
        }
        if (content.endsWith("]")) {
            content = content.substring(0, content.length() - 1);
        }
        content = content.trim();

        if (content.isEmpty()) {
            return tasks;
        }

        // Split más simple usando regex que busca },\n o },\r\n
        String[] taskJsons = content.split(",\\s*(?=\\{)");

        for (String taskJson : taskJsons) {
            taskJson = taskJson.trim();
            if (!taskJson.isEmpty()) {
                // Asegurar que tenga llaves
                if (!taskJson.startsWith("{")) {
                    taskJson = "{" + taskJson;
                }
                if (!taskJson.endsWith("}")) {
                    taskJson = taskJson + "}";
                }
                // Limpiar coma al final si existe
                taskJson = taskJson.replaceAll(",$", "");

                try {
                    tasks.add(Task.fromJSON(taskJson));
                } catch (Exception e) {
                    // Ignorar tasks mal formateadas
                }
            }
        }

        return tasks;
    }

    // ... resto del código igual ...
    public void saveTasks(List<Task> tasks) {
        try {
            StringBuilder sb = new StringBuilder("[\n");
            for (int i = 0; i < tasks.size(); i++) {
                sb.append(tasks.get(i).toJSON());
                if (i != tasks.size() - 1) {
                    sb.append(",\n");
                }
            }
            sb.append("\n]");
            Files.write(Paths.get(TASKS_FILE), sb.toString().getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            LOGGER.warning("Error saving tasks: " + e.getMessage());
        }
    }

    public int nextId(List<Task> tasks) {
        return tasks.stream().mapToInt(Task::getId).max().orElse(0) + 1;
    }

    public Task findTask(List<Task> tasks, int id) {
        return tasks.stream()
                .filter(t -> t.getId() == id)
                .findFirst()
                .orElse(null);
    }

    public void addTask(String description) {
        List<Task> tasks = loadTasks();
        int id = nextId(tasks);
        Task t = new Task(id, description);
        tasks.add(t);
        saveTasks(tasks);
        System.out.println("Task added successfully (ID: " + id + ")");
    }

    public void updateTask(int id, String description) {
        List<Task> tasks = loadTasks();
        Task t = findTask(tasks, id);
        if (t == null) {
            System.out.println(TASK_NOT_FOUND);
            return;
        }
        t.setDescription(description);
        t.updateTimestamp();
        saveTasks(tasks);
        System.out.println(TASK_PREFIX + id + " updated successfully");
    }

    public void deleteTask(int id) {
        List<Task> tasks = loadTasks();
        int original = tasks.size();
        tasks.removeIf(t -> t.getId() == id);

        boolean wasDeleted = tasks.size() < original;
        if (wasDeleted) {
            saveTasks(tasks);
            System.out.println(TASK_PREFIX + id + " deleted successfully");
        } else {
            System.out.println(TASK_NOT_FOUND);
        }
    }

    public void markStatus(int id, String status) {
        List<Task> tasks = loadTasks();
        Task t = findTask(tasks, id);
        if (t == null) {
            System.out.println(TASK_NOT_FOUND);
            return;
        }
        t.setStatus(status);
        t.updateTimestamp();
        saveTasks(tasks);
        System.out.println(TASK_PREFIX + id + " marked as " + status);
    }

    public void listTasks(String status) {
        List<Task> tasks = loadTasks();
        if (tasks.isEmpty()) {
            System.out.println("No tasks");
            return;
        }

        for (Task t : tasks) {
            boolean shouldShow = status == null || Objects.equals(status, t.getStatus());
            if (shouldShow) {
                System.out.println(String.format(
                        "ID: %d | %s | %s%nCreated: %s Updated: %s",
                        t.getId(), t.getStatus(), t.getDescription(),
                        t.getCreatedAt(), t.getUpdatedAt()
                ));
            }
        }
    }
}