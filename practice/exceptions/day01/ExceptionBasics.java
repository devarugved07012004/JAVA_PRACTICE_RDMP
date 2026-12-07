public class ExceptionBasics {

    public static void main(String[] args) {

        try {
            int x = 10 / 0;
            System.out.println(x);
        } catch (ArithmeticException e) {
            System.out.println("ArithmeticException: " + e.getMessage());
        }

        try {
            Integer.parseInt("abc");
        } catch (NumberFormatException e) {
            System.out.println("NumberFormatException: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

/*
 * Stack trace (bottom of the trace is your code):
 *   at Integer.parseInt(Integer.java:786)
 *   at ExceptionBasics.main(ExceptionBasics.java:13)
 *
 * Integer.parseInt is the method that rejected "abc" and threw NumberFormatException.
 * ExceptionBasics.main is the caller of that method; line 13 is the parseInt("abc") line in this file.
 */
