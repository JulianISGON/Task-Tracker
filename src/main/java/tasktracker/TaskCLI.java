package tasktracker;

public class TaskCLI {

    private static void printHelp() {
        System.out.println("Task Tracker CLI Usage:");
        System.out.println("  add \"description\"");
        System.out.println("  update id \"description\"");
        System.out.println("  delete id");
        System.out.println("  mark-in-progress id");
        System.out.println("  mark-done id");
        System.out.println("  list");
        System.out.println("  list done | todo | in-progress");
    }

    public static void main(String[] args) {
        TaskManager manager = new TaskManager();
        if (args.length < 1) {
            printHelp();
            return;
        }
        String command = args[0];
        switch (command) {
            case "add":
                if (args.length < 2) {
                    System.out.println("Usage: add \"description\"");
                    return;
                }
                manager.addTask(args[1]);
                break;
            case "update":
                if (args.length < 3) {
                    System.out.println("Usage: update id \"description\"");
                    return;
                }
                manager.updateTask(parseId(args[1]), args[2]);
                break;
            case "delete":
                if (args.length < 2) {
                    System.out.println("Usage: delete id");
                    return;
                }
                manager.deleteTask(parseId(args[1]));
                break;
            case "mark-in-progress":
                if (args.length < 2) {
                    System.out.println("Usage: mark-in-progress id");
                    return;
                }
                manager.markStatus(parseId(args[1]), "in-progress");
                break;
            case "mark-done":
                if (args.length < 2) {
                    System.out.println("Usage: mark-done id");
                    return;
                }
                manager.markStatus(parseId(args[1]), "done");
                break;
            case "list":
                if (args.length == 1) {
                    manager.listTasks(null);
                } else {
                    manager.listTasks(args[1]);
                }
                break;
            default:
                printHelp();
                break;
        }
    }

    private static int parseId(String arg) {
        try {
            return Integer.parseInt(arg);
        } catch (NumberFormatException e) {
            System.out.println("Invalid id.");
            return -1;
        }
    }
}