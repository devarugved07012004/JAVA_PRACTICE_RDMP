import java.util.ArrayList;

public class Main {

    public static void main(String[] args) {

        ArrayList<String> names =
                new ArrayList<>();

        names.ensureCapacity(20);

        names.add("Ravi");
        names.add("Amit");
        names.add("John");

        System.out.println(names);

        names.trimToSize();

        System.out.println(
                "Trim completed");
    }
}