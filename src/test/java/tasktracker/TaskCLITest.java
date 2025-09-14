package tasktracker;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Paths;

@DisplayName("TaskCLI Class Tests")
class TaskCLITest {

    private final ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;

    @BeforeEach
    void setUp() throws Exception {
        System.setOut(new PrintStream(outputStream));
        // Clean up any existing test files
        Files.deleteIfExists(Paths.get("tasks.json"));
    }

    @AfterEach
    void tearDown() throws Exception {
        System.setOut(originalOut);
        Files.deleteIfExists(Paths.get("tasks.json"));
    }

    @Test
    @DisplayName("Should display help when no arguments provided")
    void shouldDisplayHelpWhenNoArgumentsProvided() {
        // When
        TaskCLI.main(new String[]{});

        // Then
        String output = outputStream.toString();
        assertTrue(output.contains("Task Tracker CLI Usage:"));
        assertTrue(output.contains("add \"description\""));
        assertTrue(output.contains("list"));
        assertTrue(output.contains("delete"));
    }

    @Test
    @DisplayName("Should display help for unknown command")
    void shouldDisplayHelpForUnknownCommand() {
        // When
        TaskCLI.main(new String[]{"unknown-command"});

        // Then
        String output = outputStream.toString();
        assertTrue(output.contains("Task Tracker CLI Usage:"));
    }

    @Test
    @DisplayName("Should add task successfully")
    void shouldAddTaskSuccessfully() {
        // When
        TaskCLI.main(new String[]{"add", "Test task from CLI"});

        // Then
        String output = outputStream.toString();
        assertTrue(output.contains("Task added successfully (ID: 1)"));
    }

    @Test
    @DisplayName("Should update task successfully")
    void shouldUpdateTaskSuccessfully() {
        // Given
        TaskCLI.main(new String[]{"add", "Original task"});
        outputStream.reset();

        // When
        TaskCLI.main(new String[]{"update", "1", "Updated task"});

        // Then
        String output = outputStream.toString();
        assertTrue(output.contains("Task 1 updated successfully"));
    }

    @Test
    @DisplayName("Should delete task successfully")
    void shouldDeleteTaskSuccessfully() {
        // Given
        TaskCLI.main(new String[]{"add", "Task to delete"});
        outputStream.reset();

        // When
        TaskCLI.main(new String[]{"delete", "1"});

        // Then
        String output = outputStream.toString();
        assertTrue(output.contains("Task 1 deleted successfully"));
    }

    @ParameterizedTest
    @CsvSource({
            "mark-in-progress, Task to mark, Task 1 marked as in-progress",
            "mark-done, Task to complete, Task 1 marked as done"
    })
    @DisplayName("Should mark task status successfully")
    void shouldMarkTaskStatusSuccessfully(String command, String taskDescription, String expectedOutput) {
        // Given
        TaskCLI.main(new String[]{"add", taskDescription});
        outputStream.reset();

        // When
        TaskCLI.main(new String[]{command, "1"});

        // Then
        String output = outputStream.toString();
        assertTrue(output.contains(expectedOutput));
    }

    @Test
    @DisplayName("Should list all tasks successfully")
    void shouldListAllTasksSuccessfully() {
        // Given
        TaskCLI.main(new String[]{"add", "First task"});
        TaskCLI.main(new String[]{"add", "Second task"});
        outputStream.reset();

        // When
        TaskCLI.main(new String[]{"list"});

        // Then
        String output = outputStream.toString();
        assertTrue(output.contains("First task"));
        assertTrue(output.contains("Second task"));
    }

    @Test
    @DisplayName("Should list tasks by status successfully")
    void shouldListTasksByStatusSuccessfully() {
        // Given
        TaskCLI.main(new String[]{"add", "Todo task"});
        TaskCLI.main(new String[]{"add", "Done task"});
        TaskCLI.main(new String[]{"mark-done", "2"});
        outputStream.reset();

        // When
        TaskCLI.main(new String[]{"list", "done"});

        // Then
        String output = outputStream.toString();
        assertTrue(output.contains("Done task"));
        assertFalse(output.contains("Todo task"));
    }

    @Test
    @DisplayName("Should handle invalid ID gracefully")
    void shouldHandleInvalidIdGracefully() {
        // When
        TaskCLI.main(new String[]{"delete", "invalid-id"});

        // Then
        String output = outputStream.toString();
        assertTrue(output.contains("Invalid id"));
    }

    @ParameterizedTest
    @CsvSource({
            "add, 'Usage: add \"description\"'",
            "update, 'Usage: update id \"description\"'",
            "delete, 'Usage: delete id'",
            "mark-in-progress, 'Usage: mark-in-progress id'",
            "mark-done, 'Usage: mark-done id'"
    })
    @DisplayName("Should show usage errors for commands without required arguments")
    void shouldShowUsageErrorsForCommandsWithoutRequiredArguments(String command, String expectedUsage) {
        // When
        if ("update".equals(command)) {
            TaskCLI.main(new String[]{command, "1"}); // update needs 2 args, provide only 1
        } else {
            TaskCLI.main(new String[]{command}); // other commands need 1 arg, provide 0
        }

        // Then
        String output = outputStream.toString();
        assertTrue(output.contains(expectedUsage));
    }
}