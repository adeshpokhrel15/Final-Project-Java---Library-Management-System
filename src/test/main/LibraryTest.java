package main;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class LibraryTest {
    private Library library;

    @BeforeEach
    void setUp() {
        library = new Library();
        library.getAllBooks().clear();   // Now this will work
    }

    @Test
    void testAddBookSuccessfully() {
        Book book = new Book("101", "Human Life", "Adesh Pokhrel", 2001, "Science");
        assertTrue(library.addBook(book));
        assertEquals(1, library.getAllBooks().size());
    }

    @Test
    void testAddDuplicateBookFails() {
        Book book1 = new Book("102", "People we know", "Bijay Sharma", 2021, "Life");
        Book book2 = new Book("102", "Duplicate", "Unknown", 2020, "Fiction");

        assertTrue(library.addBook(book1));
        assertFalse(library.addBook(book2));
    }

    @Test
    void testBubbleSortByTitle() {
        library.addBook(new Book("101", "Human Life", "Adesh Pokhrel", 2001, "Science"));
        library.addBook(new Book("104", "How to talk", "Anvesha Giri", 2014, "Story"));
        library.addBook(new Book("102", "People we know", "Bijay Sharma", 2021, "Life"));
        library.addBook(new Book("103", "Animal Kingdom", "Arpan Adhikari", 1998, "Animal"));

        List<Book> sorted = library.bubbleSort("title");

        assertEquals("Animal Kingdom", sorted.get(0).getTitle());
        assertEquals("How to talk", sorted.get(1).getTitle());
        assertEquals("Human Life", sorted.get(2).getTitle());
        assertEquals("People we know", sorted.get(3).getTitle());
    }

    @Test
    void testLinearSearchByGenre() {
        library.addBook(new Book("101", "Human Life", "Adesh Pokhrel", 2001, "Science"));
        library.addBook(new Book("106", "Java", "Kshitiz Subedi", 1978, "Programming"));

        List<Book> results = library.linearSearch("genre", "Science");
        assertEquals(1, results.size());
        assertEquals("Human Life", results.get(0).getTitle());
    }

    @Test
    void testEmptyLibrary() {
        assertTrue(library.getAllBooks().isEmpty());
    }
}