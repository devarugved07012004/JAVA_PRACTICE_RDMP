import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

class Contact {

    private String id;
    private String name;
    private String phone;

    private Set<String> tags =
            new HashSet<>();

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

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public Set<String> getTags() {
        return tags;
    }

    public void addTag(String tag) {
        tags.add(tag);
    }

    @Override
    public String toString() {

        return "Id    : " + id
                + "\nName  : " + name
                + "\nPhone : " + phone
                + "\nTags  : " + tags;
    }
}

public class Main {

    private static final List<Contact> contacts =
            new ArrayList<>();

    private static final Map<String, Contact> contactIndex =
            new HashMap<>();

    private static void addContact(
            Scanner scanner) {

        System.out.print("Enter Id: ");
        String id = scanner.nextLine();

        if (contactIndex.containsKey(id)) {

            System.out.println(
                    "Contact already exists.");
            return;
        }

        System.out.print("Enter Name: ");
        String name = scanner.nextLine();

        System.out.print("Enter Phone: ");
        String phone = scanner.nextLine();

        Contact contact =
                new Contact(
                        id,
                        name,
                        phone);

        contacts.add(contact);

        contactIndex.put(
                id,
                contact);

        System.out.println(
                "Contact added successfully.");
    }

    private static void listContacts() {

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

    private static void findContactById(
            Scanner scanner) {

        System.out.print(
                "Enter Contact Id: ");

        String id =
                scanner.nextLine();

        Contact contact =
                contactIndex.get(id);

        if (contact == null) {

            System.out.println(
                    "Contact not found.");
            return;
        }

        System.out.println(contact);
    }

    private static void addTagToContact(
            Scanner scanner) {

        System.out.print(
                "Enter Contact Id: ");

        String id =
                scanner.nextLine();

        Contact contact =
                contactIndex.get(id);

        if (contact == null) {

            System.out.println(
                    "Contact not found.");
            return;
        }

        System.out.print(
                "Enter Tag: ");

        String tag =
                scanner.nextLine();

        contact.addTag(tag);

        System.out.println(
                "Tag added successfully.");
    }

    private static void searchByTag(
            Scanner scanner) {

        System.out.print(
                "Enter Tag: ");

        String tag =
                scanner.nextLine();

        boolean found = false;

        for (Contact contact : contacts) {

            if (contact.getTags()
                    .contains(tag)) {

                System.out.println(contact);

                System.out.println(
                        "----------------------");

                found = true;
            }
        }

        if (!found) {

            System.out.println(
                    "No contacts found.");
        }
    }

    private static void sortByName() {

        List<Contact> sorted =
                new ArrayList<>(contacts);

        sorted.sort(
                Comparator.comparing(
                        Contact::getName));

        System.out.println(
                "\n===== SORTED BY NAME =====");

        for (Contact contact : sorted) {

            System.out.println(contact);

            System.out.println(
                    "----------------------");
        }
    }

    private static void sortById() {

        List<Contact> sorted =
                new ArrayList<>(contacts);

        sorted.sort(
                Comparator.comparing(
                        Contact::getId));

        System.out.println(
                "\n===== SORTED BY ID =====");

        for (Contact contact : sorted) {

            System.out.println(contact);

            System.out.println(
                    "----------------------");
        }
    }

    private static void sortByPhone() {

        List<Contact> sorted =
                new ArrayList<>(contacts);

        sorted.sort(
                Comparator.comparing(
                        Contact::getPhone));

        System.out.println(
                "\n===== SORTED BY PHONE =====");

        for (Contact contact : sorted) {

            System.out.println(contact);

            System.out.println(
                    "----------------------");
        }
    }

    public static void main(String[] args) {

        Scanner scanner =
                new Scanner(System.in);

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
                    "4. Add Tag");

            System.out.println(
                    "5. Search By Tag");

            System.out.println(
                    "6. Sort By Name");

            System.out.println(
                    "7. Sort By Id");

            System.out.println(
                    "8. Sort By Phone");

            System.out.println(
                    "9. Exit");

            System.out.print(
                    "Enter Choice: ");

            int choice;

            try {

                choice = Integer.parseInt(
                        scanner.nextLine());

            } catch (Exception e) {

                System.out.println(
                        "Invalid Input");
                continue;
            }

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
                    addTagToContact(scanner);
                    break;

                case 5:
                    searchByTag(scanner);
                    break;

                case 6:
                    sortByName();
                    break;

                case 7:
                    sortById();
                    break;

                case 8:
                    sortByPhone();
                    break;

                case 9:

                    System.out.println(
                            "Exiting Application...");

                    scanner.close();
                    return;

                default:

                    System.out.println(
                            "Invalid Choice");
            }
        }
    }
}