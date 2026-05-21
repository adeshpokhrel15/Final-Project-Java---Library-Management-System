package main;

import java.io.*;
import java.util.*;

public class Library {
    private List<Book> books = new ArrayList<>();
    private static final String FILE_PATH = "data/books.txt";

    public Library() {
        createDataDirectory();
        loadBooks();
    }

    private void createDataDirectory() {
        File dir = new File("data");
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    public void loadBooks() {
        books.clear();
        File file = new File(FILE_PATH);
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 5) {
                    books.add(new Book(parts[0], parts[1], parts[2],
                            Integer.parseInt(parts[3]), parts[4]));
                }
            }
        } catch (Exception e) {
            System.out.println("Warning: Could not load data.");
        }
    }

    public void saveBooks() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_PATH))) {
            for (Book b : books) {
                pw.println(b.getBookId() + "|" + b.getTitle() + "|" +
                        b.getAuthor() + "|" + b.getYear() + "|" + b.getGenre());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public boolean addBook(Book book) {
        for (Book b : books) {
            if (b.getBookId().equalsIgnoreCase(book.getBookId())) return false;
        }
        books.add(book);
        saveBooks();
        return true;
    }

    public boolean deleteBook(String bookId) {
        boolean removed = books.removeIf(b -> b.getBookId().equalsIgnoreCase(bookId));
        if (removed) saveBooks();
        return removed;
    }

    public List<Book> getAllBooks() {
        return new ArrayList<>(books);
    }

    // ================== SORTING ==================
    public List<Book> bubbleSort(String key) {
        List<Book> sorted = new ArrayList<>(books);
        int n = sorted.size();
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                if (compareBooks(sorted.get(j), sorted.get(j + 1), key) > 0) {
                    Collections.swap(sorted, j, j + 1);
                }
            }
        }
        return sorted;
    }

    private int compareBooks(Book a, Book b, String key) {
        switch (key.toLowerCase()) {
            case "title": return a.getTitle().compareToIgnoreCase(b.getTitle());
            case "author": return a.getAuthor().compareToIgnoreCase(b.getAuthor());
            case "year": return Integer.compare(a.getYear(), b.getYear());
            default: return 0;
        }
    }

    public Book getBookById(String id) {
        for (Book book : books) {
            if (book.getBookId().equalsIgnoreCase(id)) {
                return book;
            }
        }
        return null;
    }

    public boolean updateBook(String oldId, Book newBook) {
        for (int i = 0; i < books.size(); i++) {
            if (books.get(i).getBookId().equalsIgnoreCase(oldId)) {
                books.set(i, newBook);
                return true;
            }
        }
        return false;
    }

    // ================== SEARCHING ==================
    public List<Book> linearSearch(String key, String value) {
        List<Book> result = new ArrayList<>();
        for (Book b : books) {
            boolean match = false;
            switch (key.toLowerCase()) {
                case "id": match = b.getBookId().equalsIgnoreCase(value); break;
                case "title": match = b.getTitle().equalsIgnoreCase(value); break;
                case "author": match = b.getAuthor().equalsIgnoreCase(value); break;
            }
            if (match) result.add(b);
        }
        return result;
    }


}