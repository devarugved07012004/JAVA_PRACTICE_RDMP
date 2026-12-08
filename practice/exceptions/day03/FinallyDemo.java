public class FinallyDemo {

    static int demoFinally() {
        try {
            System.out.println("try");
            return 1;
        } catch (RuntimeException e) {
            // unused: nothing is thrown in try
            return -1;
        } finally {
            System.out.println("finally");
        }
    }

    static void demoFinallyOnThrow() {
        try {
            System.out.println("try");
            throw new IllegalStateException("boom");
        } catch (IllegalStateException e) {
            System.out.println("catch: " + e.getMessage());
        } finally {
            System.out.println("finally");
        }
    }

    public static void main(String[] args) {
        int value = demoFinally();
        System.out.println("return value: " + value);

        System.out.println("---");

        demoFinallyOnThrow();
    }
}

/*
 * finally runs after try (and after catch, if one runs) before the method
 * actually returns. In demoFinally the return 1 is pending while finally
 * prints, then the caller receives 1. The catch block is never entered.
 *
 * In demoFinallyOnThrow, try throws, catch handles it, and finally still prints.
 *
 * finally is skipped only in rare cases: the JVM is killed (crash, kill -9,
 * or power loss) while try or catch is still running. A normal return or a
 * caught exception does not skip it.
 */
