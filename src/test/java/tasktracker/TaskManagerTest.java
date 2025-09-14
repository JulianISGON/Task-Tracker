package tasktracker;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.*;
import java.util.List;

@DisplayName("TaskManager Class Tests")
class TaskManagerTest {

    private TaskManager taskManager;
    private final String testTasksFile = "test-tasks.json";
    private final ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;

    @BeforeEach
    void setUp() throws Exception {
        // Clean up any existing test file FIRST
        Files.deleteIfExists(Paths.get(testTasksFile));
        Files.deleteIfExists(Paths.get("tasks.json"));

        // Clear output stream
        outputStream.reset();

        // Create fresh TaskManager
        taskManager = new TaskManager();

        // Redirect System.out to capture output
        System.setOut(new PrintStream(outputStream));

        // Ensure clean state by creating empty tasks file
        Files.write(Paths.get("tasks.json"), "[]".getBytes());
    }

    @AfterEach
    void tearDown() throws Exception {
        // Restore System.out
        System.setOut(originalOut);

        // Clean up test files
        Files.deleteIfExists(Paths.get(testTasksFile));
        Files.deleteIfExists(Paths.get("tasks.json"));
    }

    @Test
    @DisplayName("Should load empty list when file doesn't exist")
    void shouldLoadEmptyListWhenFileDoesntExist() {
        // When
        List<Task> tasks = taskManager.loadTasks();

        // Then
        assertTrue(tasks.isEmpty());
    }

    @Test
    @DisplayName("Should save and load tasks correctly")
    void shouldSaveAndLoadTasks() {
        // Given
        taskManager.addTask("Test task 1");
        taskManager.addTask("Test task 2");

        // When
        List<Task> loadedTasks = taskManager.loadTasks();

        // Then
        assertEquals(2, loadedTasks.size());
        assertEquals("Test task 1", loadedTasks.get(0).getDescription());
        assertEquals("Test task 2", loadedTasks.get(1).getDescription());
    }

    @Test
    @DisplayName("Should generate correct next ID")
    void shouldGenerateCorrectNextId() {
        // Given
        taskManager.addTask("Task 1");
        taskManager.addTask("Task 2");
        List<Task> tasks = taskManager.loadTasks();

        // When
        int nextId = taskManager.nextId(tasks);

        // Then
        assertEquals(3, nextId);
    }

    @Test
    @DisplayName("Should generate ID 1 for empty list")
    void shouldGenerateIdOneForEmptyList() {
        // Given
        List<Task> emptyTasks = taskManager.loadTasks();

        // When
        int nextId = taskManager.nextId(emptyTasks);

        // Then
        assertEquals(1, nextId);
    }

    @Test
    @DisplayName("Should find task by ID")
    void shouldFindTaskById() {
        // Given
        taskManager.addTask("Findable task");
        List<Task> tasks = taskManager.loadTasks();

        // When
        Task foundTask = taskManager.findTask(tasks, 1);

        // Then
        assertNotNull(foundTask);
        assertEquals(1, foundTask.getId());
        assertEquals("Findable task", foundTask.getDescription());
    }

    @Test
    @DisplayName("Should return null when task not found")
    void shouldReturnNullWhenTaskNotFound() {
        // Given
        List<Task> tasks = taskManager.loadTasks();

        // When
        Task foundTask = taskManager.findTask(tasks, 999);

        // Then
        assertNull(foundTask);
    }

    @Test
    @DisplayName("Should add task successfully")
    void shouldAddTaskSuccessfully() {
        // When
        taskManager.addTask("New task");

        // Then
        List<Task> tasks = taskManager.loadTasks();
        assertEquals(1, tasks.size());
        assertEquals("New task", tasks.get(0).getDescription());
        assertEquals("todo", tasks.get(0).getStatus());

        String output = outputStream.toString();
        assertTrue(output.contains("Task added successfully (ID: 1)"));
    }

    @Test
    @DisplayName("Should update existing task")
    void shouldUpdateExistingTask() {
        // Given
        taskManager.addTask("Original task");
        outputStream.reset(); // Clear previous output

        // When
        taskManager.updateTask(1, "Updated task");

        // Then
        List<Task> tasks = taskManager.loadTasks();
        assertEquals("Updated task", tasks.get(0).getDescription());

        String output = outputStream.toString();
        assertTrue(output.contains("Task 1 updated successfully"));
    }

    @Test
    @DisplayName("Should handle update of non-existent task")
    void shouldHandleUpdateOfNonExistentTask() {
        // When
        taskManager.updateTask(999, "Non-existent task");

        // Then
        String output = outputStream.toString();
        assertTrue(output.contains("Task not found"));
    }

    @Test
    @DisplayName("Should delete existing task")
    void shouldDeleteExistingTask() {
        // Given
        taskManager.addTask("Task to delete");
        outputStream.reset();

        // When
        taskManager.deleteTask(1);

        // Then
        List<Task> tasks = taskManager.loadTasks();
        assertTrue(tasks.isEmpty());

        String output = outputStream.toString();
        assertTrue(output.contains("Task 1 deleted successfully"));
    }

    @Test
    @DisplayName("Should handle delete of non-existent task")
    void shouldHandleDeleteOfNonExistentTask() {
        // When
        taskManager.deleteTask(999);

        // Then
        String output = outputStream.toString();
        assertTrue(output.contains("Task not found"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"in-progress", "done"})
    @DisplayName("Should mark task status correctly")
    void shouldMarkTaskStatus(String status) {
        // Given
        taskManager.addTask("Task to mark");
        outputStream.reset();

        // When
        taskManager.markStatus(1, status);

        // Then
        List<Task> tasks = taskManager.loadTasks();
        assertEquals(status, tasks.get(0).getStatus());

        String output = outputStream.toString();
        assertTrue(output.contains("Task 1 marked as " + status));
    }

    @Test
    @DisplayName("Should handle mark status of non-existent task")
    void shouldHandleMarkStatusOfNonExistentTask() {
        // When
        taskManager.markStatus(999, "done");

        // Then
        String output = outputStream.toString();
        assertTrue(output.contains("Task not found"));
    }

    @Test
    @DisplayName("Should list all tasks when status is null")
    void shouldListAllTasksWhenStatusIsNull() {
        // Given
        taskManager.addTask("Task 1");
        taskManager.markStatus(1, "done");
        taskManager.addTask("Task 2");
        outputStream.reset();

        // When
        taskManager.listTasks(null);

        // Then
        String output = outputStream.toString();
        assertTrue(output.contains("Task 1"));
        assertTrue(output.contains("Task 2"));
        assertTrue(output.contains("done"));
        assertTrue(output.contains("todo"));
    }

    @Test
    @DisplayName("Should list tasks by specific status")
    void shouldListTasksBySpecificStatus() {
        // Given
        taskManager.addTask("Todo task");
        taskManager.addTask("Done task");
        taskManager.markStatus(2, "done");
        outputStream.reset();

        // When
        taskManager.listTasks("done");

        // Then
        String output = outputStream.toString();
        assertFalse(output.contains("Todo task"));
        assertTrue(output.contains("Done task"));
        assertTrue(output.contains("done"));
    }

    @Test
    @DisplayName("Should display 'No tasks' message when list is empty")
    void shouldDisplayNoTasksMessageWhenListIsEmpty() {
        // When
        taskManager.listTasks(null);

        // Then
        String output = outputStream.toString();
        assertTrue(output.contains("No tasks"));
    }

    @Test
    @DisplayName("Should handle multiple tasks with different statuses")
    void shouldHandleMultipleTasksWithDifferentStatuses() {
        // Given
        taskManager.addTask("Todo task");
        taskManager.addTask("In progress task");
        taskManager.addTask("Done task");

        taskManager.markStatus(2, "in-progress");
        taskManager.markStatus(3, "done");

        // When & Then
        List<Task> tasks = taskManager.loadTasks();
        assertEquals(3, tasks.size());
        assertEquals("todo", tasks.get(0).getStatus());
        assertEquals("in-progress", tasks.get(1).getStatus());
        assertEquals("done", tasks.get(2).getStatus());
    }
}