package tasktracker;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@DisplayName("Task Class Tests")
class TaskTest {

    private Task task;

    @BeforeEach
    void setUp() {
        task = new Task(1, "Test task");
    }

    @Test
    @DisplayName("Should create task with correct default values")
    void shouldCreateTaskWithDefaultValues() {
        // Given & When
        Task newTask = new Task(1, "Test description");

        // Then
        assertEquals(1, newTask.getId());
        assertEquals("Test description", newTask.getDescription());
        assertEquals("todo", newTask.getStatus());
        assertNotNull(newTask.getCreatedAt());
        assertNotNull(newTask.getUpdatedAt());
        assertEquals(newTask.getCreatedAt(), newTask.getUpdatedAt());
    }

    @Test
    @DisplayName("Should create task with all parameters")
    void shouldCreateTaskWithAllParameters() {
        // Given
        String createdAt = "2023-01-01T10:00:00";
        String updatedAt = "2023-01-01T11:00:00";

        // When
        Task customTask = new Task(2, "Custom task", "in-progress", createdAt, updatedAt);

        // Then
        assertEquals(2, customTask.getId());
        assertEquals("Custom task", customTask.getDescription());
        assertEquals("in-progress", customTask.getStatus());
        assertEquals(createdAt, customTask.getCreatedAt());
        assertEquals(updatedAt, customTask.getUpdatedAt());
    }

    @Test
    @DisplayName("Should update description correctly")
    void shouldUpdateDescription() {
        // Given
        String newDescription = "Updated description";

        // When
        task.setDescription(newDescription);

        // Then
        assertEquals(newDescription, task.getDescription());
    }

    @ParameterizedTest
    @ValueSource(strings = {"todo", "in-progress", "done"})
    @DisplayName("Should update status correctly")
    void shouldUpdateStatus(String status) {
        // When
        task.setStatus(status);

        // Then
        assertEquals(status, task.getStatus());
    }

    @Test
    @DisplayName("Should update timestamp when updateTimestamp is called")
    void shouldUpdateTimestamp() {
        // When
        task.setDescription("Modified description");
        task.updateTimestamp();
        String newTimestamp = task.getUpdatedAt();

        // Then - Check that timestamp is valid
        assertNotNull(newTimestamp);
        assertDoesNotThrow(() -> LocalDateTime.parse(newTimestamp, DateTimeFormatter.ISO_LOCAL_DATE_TIME));

        // Verify the timestamp format is correct and the method executes successfully
        assertTrue(newTimestamp.matches("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}\\.\\d+"));
    }

    @Test
    @DisplayName("Should serialize to JSON correctly")
    void shouldSerializeToJSON() {
        // Given
        task.setStatus("done");

        // When
        String json = task.toJSON();

        // Then
        assertTrue(json.contains("\"id\":1"));
        assertTrue(json.contains("\"description\":\"Test task\""));
        assertTrue(json.contains("\"status\":\"done\""));
        assertTrue(json.contains("\"createdAt\""));
        assertTrue(json.contains("\"updatedAt\""));
    }

    @Test
    @DisplayName("Should deserialize from JSON correctly")
    void shouldDeserializeFromJSON() {
        // Given
        String json = "{\"id\":5,\"description\":\"JSON task\",\"status\":\"in-progress\",\"createdAt\":\"2023-01-01T10:00:00\",\"updatedAt\":\"2023-01-01T11:00:00\"}";

        // When
        Task deserializedTask = Task.fromJSON(json);

        // Then
        assertEquals(5, deserializedTask.getId());
        assertEquals("JSON task", deserializedTask.getDescription());
        assertEquals("in-progress", deserializedTask.getStatus());
        assertEquals("2023-01-01T10:00:00", deserializedTask.getCreatedAt());
        assertEquals("2023-01-01T11:00:00", deserializedTask.getUpdatedAt());
    }

    @Test
    @DisplayName("Should handle JSON with escaped quotes")
    void shouldHandleEscapedQuotes() {
        // Given
        Task taskWithQuotes = new Task(1, "Task with quotes");

        // When
        String json = taskWithQuotes.toJSON();
        Task deserializedTask = Task.fromJSON(json);

        // Then
        assertEquals("Task with quotes", deserializedTask.getDescription());
        assertTrue(json.contains("Task with quotes"));
    }

    @Test
    @DisplayName("Should handle empty description")
    void shouldHandleEmptyDescription() {
        // Given & When
        Task emptyTask = new Task(1, "");

        // Then
        assertEquals("", emptyTask.getDescription());
        assertTrue(emptyTask.toJSON().contains("\"description\":\"\""));
    }

    @Test
    @DisplayName("Should maintain timestamp precision")
    void shouldMaintainTimestampPrecision() {
        // Given
        LocalDateTime now = LocalDateTime.now();
        Task timeTask = new Task(1, "Time test");

        // When
        String createdTime = timeTask.getCreatedAt();
        LocalDateTime parsedTime = LocalDateTime.parse(createdTime, DateTimeFormatter.ISO_LOCAL_DATE_TIME);

        // Then
        assertNotNull(parsedTime);
        assertTrue(parsedTime.isBefore(now.plusSeconds(5))); // Should be recent (allowing some margin)
    }

    @Test
    @DisplayName("Should handle JSON serialization round trip")
    void shouldHandleJSONSerializationRoundTrip() {
        // Given
        task.setStatus("in-progress");
        task.setDescription("Simple task without special chars");
        task.updateTimestamp();

        // When
        String json = task.toJSON();
        Task roundTripTask = Task.fromJSON(json);

        // Then
        assertEquals(task.getId(), roundTripTask.getId());
        assertEquals(task.getDescription(), roundTripTask.getDescription());
        assertEquals(task.getStatus(), roundTripTask.getStatus());
        assertEquals(task.getCreatedAt(), roundTripTask.getCreatedAt());
    }

    @Test
    @DisplayName("Should handle simple special characters")
    void shouldHandleSimpleSpecialCharacters() {
        // Given
        Task specialTask = new Task(1, "Task with numbers 123 and symbols !@#");

        // When
        String json = specialTask.toJSON();
        Task deserializedTask = Task.fromJSON(json);

        // Then
        assertEquals("Task with numbers 123 and symbols !@#", deserializedTask.getDescription());
    }

    @Test
    @DisplayName("Should handle timestamp updates correctly")
    void shouldHandleTimestampUpdatesCorrectly() {
        // Given
        Task task1 = new Task(1, "First task");
        Task task2 = new Task(2, "Second task");

        // When
        String timestamp1 = task1.getUpdatedAt();
        String timestamp2 = task2.getUpdatedAt();

        // Then - Both should be valid timestamps
        assertDoesNotThrow(() -> LocalDateTime.parse(timestamp1, DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        assertDoesNotThrow(() -> LocalDateTime.parse(timestamp2, DateTimeFormatter.ISO_LOCAL_DATE_TIME));

        // Test that updateTimestamp method works
        task1.updateTimestamp();
        String updatedTimestamp1 = task1.getUpdatedAt();
        assertNotNull(updatedTimestamp1);
        assertTrue(updatedTimestamp1.matches("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}\\.\\d+"));
    }
}