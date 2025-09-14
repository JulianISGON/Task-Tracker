package tasktracker;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Task {
    private int id;
    private String description;
    private String status;
    private String createdAt;
    private String updatedAt;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public Task(int id, String description) {
        this.id = id;
        this.description = description;
        this.status = "todo";
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = FMT.format(now);
        this.updatedAt = this.createdAt;
    }

    public Task(int id, String description, String status, String createdAt, String updatedAt) {
        this.id = id;
        this.description = description;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public int getId() { return id; }
    public String getDescription() { return description; }
    public String getStatus() { return status; }
    public String getCreatedAt() { return createdAt; }
    public String getUpdatedAt() { return updatedAt; }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void updateTimestamp() {
        this.updatedAt = FMT.format(LocalDateTime.now());
    }

    public String toJSON() {
        return String.format(
                "{\"id\":%d,\"description\":\"%s\",\"status\":\"%s\",\"createdAt\":\"%s\",\"updatedAt\":\"%s\"}",
                id, escape(description), status, createdAt, updatedAt
        );
    }

    public static Task fromJSON(String json) {
        // Mejorado: mejor parsing de JSON con expresiones regulares corregidas
        String content = json.replaceAll("(^\\{)|(\\}$)", ""); // Remove outer braces - grouped
        String[] pairs = content.split(",(?=\\\"[^\\\"]*\\\":)"); // Split on commas that precede key:

        int id = 0;
        String desc = "";
        String status = "";
        String created = "";
        String updated = "";

        for (String pair : pairs) {
            String[] kv = pair.split(":", 2);
            if (kv.length != 2) continue;

            String key = kv[0].trim().replace("\"", ""); // Use replace instead of replaceAll
            String value = kv[1].trim().replaceAll("(^\")|(\"$)", ""); // Remove surrounding quotes - grouped

            switch (key) {
                case "id":
                    id = Integer.parseInt(value);
                    break;
                case "description":
                    desc = unescape(value);
                    break;
                case "status":
                    status = value;
                    break;
                case "createdAt":
                    created = value;
                    break;
                case "updatedAt":
                    updated = value;
                    break;
                default:
                    break;
            }
        }
        return new Task(id, desc, status, created, updated);
    }

    private static String escape(String s) {
        return s.replace("\"", "\\\"");
    }

    private static String unescape(String s) {
        return s.replace("\\\"", "\"");
    }
}