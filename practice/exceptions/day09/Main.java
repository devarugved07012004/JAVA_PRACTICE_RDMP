import java.io.IOException;

public class Main {

    static class LibraryException
            extends Exception {

        public LibraryException(
                String message) {

            super(message);
        }

        public LibraryException(
                String message,
                Throwable cause) {

            super(message, cause);
        }
    }

    static void loadCatalog()
            throws LibraryException {

        try {

            // Simulating an IO failure
            throw new IOException(
                    "Catalog file missing");

        } catch (IOException e) {

            throw new LibraryException(
                    "Failed to load catalog",
                    e);
        }
    }

    public static void main(String[] args) {

        try {

            loadCatalog();

        } catch (LibraryException e) {

            System.out.println(
                    "Library Exception:");

            System.out.println(
                    e.getMessage());

            System.out.println();

            System.out.println(
                    "Original Cause:");

            System.out.println(
                    e.getCause());

            System.out.println();

            System.out.println(
                    "Cause Message:");

            System.out.println(
                    e.getCause().getMessage());
        }
    }
}