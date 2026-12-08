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

    static class NotFoundException
            extends RuntimeException {

        public NotFoundException(
                String message) {

            super(message);
        }
    }

    static void loadCatalog()
            throws LibraryException {

        throw new LibraryException(
                "Catalog could not be loaded");
    }

    static void findBook(int bookId) {

        throw new NotFoundException(
                "Book with id "
                        + bookId
                        + " not found");
    }

    public static void main(String[] args) {

        System.out.println(
                "=== Checked Exception Demo ===");

        try {

            loadCatalog();

        } catch (LibraryException e) {

            System.out.println(
                    e.getMessage());
        }

        System.out.println();

        System.out.println(
                "=== Unchecked Exception Demo ===");

        try {

            findBook(101);

        } catch (NotFoundException e) {

            System.out.println(
                    e.getMessage());
        }
    }
}