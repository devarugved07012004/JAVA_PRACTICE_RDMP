import java.util.Scanner;

public class RobustCalculator {

    // ==================================
    // Custom Exceptions
    // ==================================

    static class InvalidInputException extends Exception {

        public InvalidInputException(String message) {
            super(message);
        }
    }

    static class CalculationException extends Exception {

        public CalculationException(String message) {
            super(message);
        }
    }

    // ==================================
    // Calculator Engine
    // ==================================

    static class Calculator {

        public double add(double a, double b) {
            return a + b;
        }

        public double subtract(double a, double b) {
            return a - b;
        }

        public double multiply(double a, double b) {
            return a * b;
        }

        public double divide(double a, double b)
                throws CalculationException {

            if (b == 0) {
                throw new CalculationException(
                        "Cannot divide by zero");
            }

            return a / b;
        }

        public double modulo(double a, double b)
                throws CalculationException {

            if (b == 0) {
                throw new CalculationException(
                        "Cannot perform modulo by zero");
            }

            return a % b;
        }

        public double power(double base, double exponent) {

            return Math.pow(base, exponent);
        }

        public double squareRoot(double number)
                throws CalculationException {

            if (number < 0) {
                throw new CalculationException(
                        "Cannot calculate square root of a negative number");
            }

            return Math.sqrt(number);
        }
    }

    // ==================================
    // Parsing Helpers
    // ==================================

    static double parseDouble(String input)
            throws InvalidInputException {

        if (input == null || input.isBlank()) {

            throw new InvalidInputException(
                    "Input cannot be blank");
        }

        try {

            return Double.parseDouble(input);

        } catch (NumberFormatException e) {

            throw new InvalidInputException(
                    "Please enter a valid number");
        }
    }

    // ==================================
    // Main Application
    // ==================================

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        Calculator calculator = new Calculator();

        while (true) {

            System.out.println("\n=================================");
            System.out.println("       ROBUST CALCULATOR");
            System.out.println("=================================");
            System.out.println("1. Add");
            System.out.println("2. Subtract");
            System.out.println("3. Multiply");
            System.out.println("4. Divide");
            System.out.println("5. Modulo");
            System.out.println("6. Power");
            System.out.println("7. Square Root");
            System.out.println("8. Quit");

            System.out.print("\nChoose option: ");

            String choice = scanner.nextLine();

            if ("8".equals(choice)) {

                System.out.println("\nGoodbye!");

                break;
            }

            try {

                System.out.print(
                        "\nEnter first number: ");

                double first =
                        parseDouble(
                                scanner.nextLine());

                double second = 0;

                // Square root requires only one number
                if (!"7".equals(choice)) {

                    System.out.print(
                            "Enter second number: ");

                    second =
                            parseDouble(
                                    scanner.nextLine());
                }

                double result;

                switch (choice) {

                    case "1":

                        result =
                                calculator.add(
                                        first,
                                        second);

                        break;

                    case "2":

                        result =
                                calculator.subtract(
                                        first,
                                        second);

                        break;

                    case "3":

                        result =
                                calculator.multiply(
                                        first,
                                        second);

                        break;

                    case "4":

                        result =
                                calculator.divide(
                                        first,
                                        second);

                        break;

                    case "5":

                        result =
                                calculator.modulo(
                                        first,
                                        second);

                        break;

                    case "6":

                        result =
                                calculator.power(
                                        first,
                                        second);

                        break;

                    case "7":

                        result =
                                calculator.squareRoot(
                                        first);

                        break;

                    default:

                        throw new InvalidInputException(
                                "Invalid menu option");
                }

                System.out.println(
                        "\nResult = " + result);

            }

            catch (InvalidInputException
                    | CalculationException e) {

                System.out.println(
                        "\nError: "
                                + e.getMessage());
            }

            catch (Exception e) {

                System.out.println(
                        "\nUnexpected error occurred.");

                e.printStackTrace();
            }
        }

        scanner.close();
    }
}