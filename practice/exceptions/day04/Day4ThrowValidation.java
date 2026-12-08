public class Day4ThrowValidation {

    static class UserService {

        public void register(String email, int age) {

            // Email validation
            if (email == null || email.isBlank()) {
                throw new IllegalArgumentException(
                        "Email is required");
            }

            // Age validation
            if (age < 0 || age > 150) {
                throw new IllegalArgumentException(
                        "Age must be between 0 and 150");
            }

            System.out.println(
                    "User registered successfully");
            System.out.println(
                    "Email: " + email);
            System.out.println(
                    "Age: " + age);
        }
    }

    public static void main(String[] args) {

        UserService service = new UserService();

        System.out.println("==== Valid Input ====");

        try {
            service.register(
                    "rugved@gmail.com",
                    24);
        }
        catch (IllegalArgumentException e) {
            System.out.println(
                    "Error: " + e.getMessage());
        }

        System.out.println();

        System.out.println("==== Invalid Email ====");

        try {
            service.register(
                    "",
                    24);
        }
        catch (IllegalArgumentException e) {
            System.out.println(
                    "Error: " + e.getMessage());
        }

        System.out.println();

        System.out.println("==== Invalid Age ====");

        try {
            service.register(
                    "rugved@gmail.com",
                    -10);
        }
        catch (IllegalArgumentException e) {
            System.out.println(
                    "Error: " + e.getMessage());
        }
    }
}