import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

class Contact {

    private String id;
    private String name;
    private String phone;

    public Contact(String id,
            String name,
            String phone) {
        this.id = id;
        this.name = name;
        this.phone = phone;
    }

    public String getId() {
        return id;
    }

    @Override
    public String toString() {
        return "Id    : " + id +
                "\nName  : " + name +
                "\nPhone : " + phone;
    }
}

public class Main {

    private static final List<Contact> contacts = new ArrayList<>();

    private static final Map<String, Contact> contactIndex = new HashMap<>();

    public static void addContact(Scanner scanner) {

        System.out.print("Enter Id: ");
        String id = scanner.nextLine();

        if (contactIndex.containsKey(id)) {
            System.out.println(
                    "Contact with this id already exists.");
            return;
        }

        System.out.print("Enter Name: ");
        String name = scanner.nextLine();

        System.out.print("Enter Phone: ");
        String phone = scanner.nextLine();

        Contact contact = new Contact(id, name, phone);

        contacts.add(contact);

        contactIndex.put(id, contact);

        System.out.println(
                "Contact added successfully.");
    }

    public static void listContacts() {

        if (contacts.isEmpty()) {
            System.out.println(
                    "No contacts available.");
            return;
        }

        System.out.println(
                "\n===== CONTACT LIST =====");

        for (Contact contact : contacts) {

            System.out.println(contact);

            System.out.println(
                    "----------------------");
        }
    }

    public static void findContactById(
            Scanner scanner) {

        System.out.print(
                "Enter Contact Id: ");

        String id = scanner.nextLine();

        Contact contact = contactIndex.get(id);

        if (contact == null) {

            System.out.println(
                    "Contact not found.");

            return;
        }

        System.out.println(
                "\nContact Found");

        System.out.println(contact);
    }

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        while (true) {

            System.out.println(
                    "\n===== CONTACT BOOK =====");

            System.out.println(
                    "1. Add Contact");

            System.out.println(
                    "2. List Contacts");

            System.out.println(
                    "3. Find Contact By Id");

            System.out.println(
                    "4. Exit");

            System.out.print(
                    "Enter Choice: ");

            int choice = Integer.parseInt(
                    scanner.nextLine());

            switch (choice) {

                case 1:
                    addContact(scanner);
                    break;

                case 2:
                    listContacts();
                    break;

                case 3:
                    findContactById(scanner);
                    break;

                case 4:
                    System.out.println(
                            "Exiting...");
                    scanner.close();
                    return;

                default:
                    System.out.println(
                            "Invalid Choice");
            }
        }
    }
}