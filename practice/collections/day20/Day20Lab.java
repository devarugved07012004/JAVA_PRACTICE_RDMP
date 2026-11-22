import java.util.List;
import java.util.Map;
import java.util.Set;

public class Day20Lab {

    public static void main(String[] args) {

        List<String> subjects =
                List.of(
                        "Java",
                        "Spring",
                        "SQL"
                );

        Set<String> tech =
                Set.of(
                        "Docker",
                        "Git",
                        "Maven"
                );

        Map<Integer, String> employees =
                Map.of(
                        101, "Ravi",
                        102, "Amit",
                        103, "John"
                );

        System.out.println(subjects);

        System.out.println(tech);

        System.out.println(employees);
    }
}