package main;

public class Book {
    private String bookId;
    private String title;
    private String author;
    private int year;
    private String genre;

    public Book() {}   // Important for loading

    public Book(String bookId, String title, String author, int year, String genre) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.year = year;
        this.genre = genre;
    }

    public String getBookId() { return bookId; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public int getYear() { return year; }
    public String getGenre() { return genre; }

    @Override
    public String toString() {
        return String.format("%-10s %-30s %-25s %-6d %-15s",
                bookId, title, author, year, genre);
    }
}