import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class Day6PropagateVsHandle {

    // Version A: Propagate exception to caller
    static List<String> readLines(String path)
            throws IOException {

        return Files.readAllLines(
                Paths.get(path));
    }

    // Version B: Handle exception inside method
    static List<String> readLinesHandled(
            String path) {

        try {

            return Files.readAllLines(
                    Paths.get(path));

        } catch (IOException e) {

            System.out.println(
                    "Could not read file inside method");

            return new ArrayList<>();
        }
    }

    public static void main(String[] args) {

        System.out.println("======== VERSION A : PROPAGATE ========\n");

        // Existing file
        try {

            List<String> lines =
                    readLines("notes.txt");

            System.out.println(
                    "Successfully read file:");

            for (String line : lines) {
                System.out.println(line);
            }

        } catch (IOException e) {

            System.out.println(
                    "Main handled exception: "
                            + e.getMessage());
        }

        System.out.println("\n---------------------------------\n");

        // Missing file
        try {

            List<String> lines =
                    readLines("missing.txt");

            System.out.println(lines);

        } catch (IOException e) {

            System.out.println(
                    "Main handled exception: "
                            + e.getMessage());
        }

        System.out.println(
                "\n======== VERSION B : HANDLE INSIDE METHOD ========\n");

        // Existing file
        List<String> lines1 =
                readLinesHandled("notes.txt");

        System.out.println(
                "Result from existing file:");

        System.out.println(lines1);

        System.out.println("\n---------------------------------\n");

        // Missing file
        List<String> lines2 =
                readLinesHandled("missing.txt");

        System.out.println(
                "Result from missing file:");

        System.out.println(lines2);
    }
}