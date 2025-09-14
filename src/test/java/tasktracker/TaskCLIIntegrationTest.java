package tasktracker;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Paths;

@DisplayName("TaskCLI Integration Tests")
class TaskCLIIntegrationTest {

    private final ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;

    @BeforeEach
    void setUp() throws Exception {
        System.setOut(new PrintStream(outputStream));
        Files.deleteIfExists(Paths.get("tasks.json"));
    }

    @AfterEach
    void tearDown() throws Exception {
        System.setOut(originalOut);
        Files.deleteIfExists(Paths.get("tasks.json"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"todo", "in-progress", "done"})
    @DisplayName("Should list tasks correctly by different statuses")
    void shouldListTasksCorrectlyByDifferentStatuses(String status) {
        // Given
        TaskCLI.main(new String[]{"add", "Task for " + status});
        if (!"todo".equals(status)) {
            TaskCLI.main(new String[]{"mark-" + status.replace("-", "-"), "1"});
        }
        outputStream.reset();

        // When
        TaskCLI.main(new String[]{"list", status});

        // Then
        String output = outputStream.toString();
        assertTrue(output.contains("Task for " + status));
    }

    @ParameterizedTest
    @CsvSource({
            "1, First task",
            "5, Fifth task",
            "10, Tenth task"
    })
    @DisplayName("Should handle different task IDs correctly")
    void shouldHandleDifferentTaskIdsCorrectly(int taskCount, String lastTaskName) {
        // Given - create multiple tasks
        for (int i = 1; i <= taskCount; i++) {
            TaskCLI.main(new String[]{"add", i == taskCount ? lastTaskName : "Task " + i});
        }
        outputStream.reset();

        // When
        TaskCLI.main(new String[]{"list"});

        // Then
        String output = outputStream.toString();
        assertTrue(output.contains(lastTaskName));
        assertTrue(output.contains("ID: " + taskCount));
    }

    @Test
    @DisplayName("Should maintain task persistence across CLI calls")
    void shouldMaintainTaskPersistenceAcrossCLICalls() {
        // Given - first CLI call
        TaskCLI.main(new String[]{"add", "Persistent task"});
        outputStream.reset();

        // When - second CLI call (simulates new execution)
        TaskCLI.main(new String[]{"list"});

        // Then
        String output = outputStream.toString();
        assertTrue(output.contains("Persistent task"));
        assertTrue(output.contains("ID: 1"));
    }
}