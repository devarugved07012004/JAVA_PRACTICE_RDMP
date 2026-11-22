import java.util.PriorityQueue;
import java.util.Scanner;

class Task
        implements Comparable<Task>
{
    private String name;
    private int priority;

    public Task(String name,
                int priority)
    {
        this.name = name;
        this.priority = priority;
    }

    @Override
    public int compareTo(Task other)
    {
        return Integer.compare(
                this.priority,
                other.priority);
    }

    @Override
    public String toString()
    {
        return name +
                " (Priority="
                + priority + ")";
    }
}

public class main {

    private static PriorityQueue<Task>
            tasks =
            new PriorityQueue<>();

    private static void addTask(
            Scanner scanner)
    {
        System.out.print(
                "Task Name: ");

        String name =
                scanner.nextLine();

        System.out.print(
                "Priority: ");

        int priority =
                Integer.parseInt(
                        scanner.nextLine());

        tasks.offer(
                new Task(
                        name,
                        priority
                ));

        System.out.println(
                "Task added.");
    }

    private static void showNextTask()
    {
        if(tasks.isEmpty())
        {
            System.out.println(
                    "No tasks available.");
            return;
        }

        System.out.println(
                tasks.peek());
    }

    private static void executeTask()
    {
        if(tasks.isEmpty())
        {
            System.out.println(
                    "No tasks available.");
            return;
        }

        System.out.println(
                "Executing: "
                        + tasks.poll());
    }

    private static void listTasks()
    {
        System.out.println(
                tasks);
    }

    public static void main(
            String[] args)
    {
        Scanner scanner =
                new Scanner(System.in);

        while(true)
        {
            System.out.println(
                    "\n===== TASK BOARD =====");

            System.out.println(
                    "1. Add Task");

            System.out.println(
                    "2. Show Next Urgent Task");

            System.out.println(
                    "3. Execute Next Task");

            System.out.println(
                    "4. List Tasks");

            System.out.println(
                    "5. Exit");

            System.out.print(
                    "Choice: ");

            int choice =
                    Integer.parseInt(
                            scanner.nextLine());

            switch(choice)
            {
                case 1:
                    addTask(scanner);
                    break;

                case 2:
                    showNextTask();
                    break;

                case 3:
                    executeTask();
                    break;

                case 4:
                    listTasks();
                    break;

                case 5:
                    return;

                default:
                    System.out.println(
                            "Invalid choice");
            }
        }
    }
}