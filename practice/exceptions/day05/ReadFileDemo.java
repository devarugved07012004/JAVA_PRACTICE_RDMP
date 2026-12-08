import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ReadFileDemo {

    // Version A: propagate. The method declares IOException and does not catch it.
    // The caller must catch it or declare it too.
    static List<String> readLines(String path) throws IOException {
        List<String> lines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = br.readLine()) != null) {
                lines.add(line);
            }
        }
        return lines;
    }

    // Version B: handle. The method catches inside and returns an empty list on failure.
    // The catch for FileNotFoundException must come before IOException (it is a subclass).
    static List<String> readLinesHandled(String path) {
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            List<String> lines = new ArrayList<>();
            String line;
            while ((line = br.readLine()) != null) {
                lines.add(line);
            }
            return lines;
        } catch (FileNotFoundException e) {
            System.out.println("Could not find the file: " + path);
            return new ArrayList<>();
        } catch (IOException e) {
            System.out.println("Could not read the file: " + path);
            return new ArrayList<>();
        }
    }

    public static void main(String[] args) {

        System.out.println("==== Version A: existing file ====");
        try {
            for (String line : readLines("notes.txt")) {
                System.out.println(line);
            }
        } catch (FileNotFoundException e) {
            System.out.println("Friendly message: that file does not exist.");
        } catch (IOException e) {
            System.out.println("Friendly message: could not read the file.");
        }

        System.out.println();

        System.out.println("==== Version A: missing file ====");
        try {
            for (String line : readLines("missing.txt")) {
                System.out.println(line);
            }
        } catch (FileNotFoundException e) {
            System.out.println("Friendly message: missing.txt does not exist.");
            System.out.println("Detail (for log): " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Friendly message: could not read the file.");
        }

        System.out.println();

        System.out.println("==== Version B: existing file ====");
        for (String line : readLinesHandled("notes.txt")) {
            System.out.println(line);
        }

        System.out.println();

        System.out.println("==== Version B: missing file ====");
        List<String> missing = readLinesHandled("missing.txt");
        System.out.println("Lines returned: " + missing.size());

        System.out.println();
        System.out.println("Program finished without crashing.");
    }
}

/*
 * Propagate vs handle:
 * - readLines (throws) keeps the decision in main: main can show a message,
 *   retry, or pick a different file. The method stays honest about failure.
 * - readLinesHandled (catches) hides the failure: callers get an empty list
 *   and cannot tell "file empty" from "file missing" without extra checks.
 *
 * Compiler rule: if a method calls readLines and does not catch IOException,
 * it must declare throws IOException. Remove the try in main and the code will
 * not compile until you add throws to main.
 */
