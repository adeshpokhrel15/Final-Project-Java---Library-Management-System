package src.main;   // ← Use this if you changed to src.main, otherwise keep "package main;"

import main.Book;
import main.Library;
import main.LibraryGUI;

import java.util.List;
import java.util.Scanner;

public class TextBasedInterface {

    public static void run() {
        Library library = new Library();
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== Library Management System ===");
            System.out.println("1. Add Book");
            System.out.println("2. Delete Book");
            System.out.println("3. View All Books");
            System.out.println("4. Search Book");
            System.out.println("5. Sort Books");
            System.out.println("6. Switch to GUI");
            System.out.println("0. Exit");
            System.out.print("Enter choice: ");

            try {
                int choice = scanner.nextInt();
                scanner.nextLine();  // consume newline

                switch (choice) {
                    case 1: addBookCLI(library, scanner); break;
                    case 2: deleteBookCLI(library, scanner); break;
                    case 3: viewAllBooks(library); break;
                    case 4: searchBooksCLI(library, scanner); break;
                    case 5: sortBooksCLI(library, scanner); break;
                    case 6:
                        System.out.println("Launching GUI...");
                        new LibraryGUI().setVisible(true);
                        return;  // Exit TBI
                    case 0:
                        System.out.println("Thank you! Goodbye.");
                        System.exit(0);
                    default:
                        System.out.println("Invalid choice! Please try again.");
                }
            } catch (Exception e) {
                System.out.println("Invalid input! Please enter a number.");
                scanner.nextLine(); // clear invalid input
            }
        }
    }

    // ================== HELPER METHODS ==================

    private static void addBookCLI(Library library, Scanner scanner) {
        System.out.print("Enter Book ID: ");
        String id = scanner.nextLine();
        System.out.print("Enter Title: ");
        String title = scanner.nextLine();
        System.out.print("Enter Author: ");
        String author = scanner.nextLine();
        System.out.print("Enter Year: ");
        int year = scanner.nextInt();
        scanner.nextLine();
        System.out.print("Enter Genre: ");
        String genre = scanner.nextLine();

        Book book = new Book(id, title, author, year, genre);
        if (library.addBook(book)) {
            System.out.println("✅ Book added successfully!");
        } else {
            System.out.println("❌ Book ID already exists!");
        }
    }

    private static void deleteBookCLI(Library library, Scanner scanner) {
        System.out.print("Enter Book ID to delete: ");
        String id = scanner.nextLine();
        if (library.deleteBook(id)) {
            System.out.println("✅ Book deleted successfully!");
        } else {
            System.out.println("❌ Book not found!");
        }
    }

    private static void viewAllBooks(Library library) {
        List<Book> books = library.getAllBooks();
        if (books.isEmpty()) {
            System.out.println("No books in the library.");
            return;
        }
        System.out.println("\n--- All Books ---");
        System.out.printf("%-10s %-30s %-25s %-6s %-15s%n",
                "ID", "Title", "Author", "Year", "Genre");
        System.out.println("-".repeat(90));
        for (Book b : books) {
            System.out.println(b);
        }
    }

    private static void searchBooksCLI(Library library, Scanner scanner) {
        System.out.println("Search by: 1. ID  2. Title  3. Author");
        System.out.print("Enter choice: ");
        int option = scanner.nextInt();
        scanner.nextLine();

        String key = "";
        switch (option) {
            case 1: key = "id"; break;
            case 2: key = "title"; break;
            case 3: key = "author"; break;
            default:
                System.out.println("Invalid option!");
                return;
        }

        System.out.print("Enter search value: ");
        String value = scanner.nextLine();

        List<Book> results = library.linearSearch(key, value);

        if (results.isEmpty()) {
            System.out.println("No books found.");
        } else {
            System.out.println("\n--- Search Results ---");
            for (Book b : results) {
                System.out.println(b);
            }
        }
    }

    private static void sortBooksCLI(Library library, Scanner scanner) {
        System.out.println("Sort by: 1. Title  2. Author  3. Year");
        System.out.print("Enter choice: ");
        int option = scanner.nextInt();
        scanner.nextLine();

        String key = "";
        switch (option) {
            case 1: key = "title"; break;
            case 2: key = "author"; break;
            case 3: key = "year"; break;
            default:
                System.out.println("Invalid option!");
                return;
        }

        List<Book> sorted = library.bubbleSort(key);
        System.out.println("\n--- Sorted Books by " + key.toUpperCase() + " ---");
        for (Book b : sorted) {
            System.out.println(b);
        }
    }
}