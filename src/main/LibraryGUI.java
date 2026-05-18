package main;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class LibraryGUI extends JFrame {
    private Library library;
    private JTable bookTable;
    private DefaultTableModel tableModel;

    public LibraryGUI() {
        library = new Library();
        setTitle("Library Management System - GUI");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Table
        String[] columns = {"ID", "Title", "Author", "Year", "Genre"};
        tableModel = new DefaultTableModel(columns, 0);
        bookTable = new JTable(tableModel);
        refreshTable();

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(new JScrollPane(bookTable), BorderLayout.CENTER);

        // Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton addBtn = new JButton("Add Book");
        JButton deleteBtn = new JButton("Delete Book");
        JButton searchBtn = new JButton("Search");
        JButton sortBtn = new JButton("Sort");
        JButton refreshBtn = new JButton("Refresh");

        addBtn.addActionListener(e -> addBook());
        deleteBtn.addActionListener(e -> deleteBook());
        searchBtn.addActionListener(e -> searchBooks());
        sortBtn.addActionListener(e -> sortBooks());
        refreshBtn.addActionListener(e -> refreshTable());

        buttonPanel.add(addBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(searchBtn);
        buttonPanel.add(sortBtn);
        buttonPanel.add(refreshBtn);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(mainPanel);
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Book b : library.getAllBooks()) {
            tableModel.addRow(new Object[]{
                    b.getBookId(), b.getTitle(), b.getAuthor(), b.getYear(), b.getGenre()
            });
        }
    }

    private void addBook() {
        JTextField idField = new JTextField();
        JTextField titleField = new JTextField();
        JTextField authorField = new JTextField();
        JTextField yearField = new JTextField();
        JTextField genreField = new JTextField();

        Object[] message = {
                "Book ID:", idField,
                "Title:", titleField,
                "Author:", authorField,
                "Year:", yearField,
                "Genre:", genreField
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Add New Book", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                Book book = new Book(idField.getText(), titleField.getText(),
                        authorField.getText(), Integer.parseInt(yearField.getText()),
                        genreField.getText());
                if (library.addBook(book)) {
                    JOptionPane.showMessageDialog(this, "Book added successfully!");
                    refreshTable();
                } else {
                    JOptionPane.showMessageDialog(this, "Book ID already exists!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteBook() {
        String id = JOptionPane.showInputDialog(this, "Enter Book ID to delete:");
        if (id != null && library.deleteBook(id)) {
            JOptionPane.showMessageDialog(this, "Book deleted successfully!");
            refreshTable();
        } else {
            JOptionPane.showMessageDialog(this, "Book not found!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void searchBooks() {
        String[] options = {"Title", "Author", "ID"};
        String key = (String) JOptionPane.showInputDialog(this, "Search by:", "Search",
                JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        if (key == null) return;

        String value = JOptionPane.showInputDialog(this, "Enter " + key + ":");
        if (value == null || value.trim().isEmpty()) return;

        List<Book> results = library.linearSearch(key, value);
        if (results.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No results found.");
        } else {
            StringBuilder sb = new StringBuilder("Search Results:\n");
            for (Book b : results) sb.append(b).append("\n");
            JOptionPane.showMessageDialog(this, sb.toString());
        }
    }

    private void sortBooks() {
        String[] options = {"Title", "Author", "Year"};
        String key = (String) JOptionPane.showInputDialog(this, "Sort by:", "Sort",
                JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        if (key == null) return;

        List<Book> sorted = library.bubbleSort(key);
        StringBuilder sb = new StringBuilder("Sorted Books (" + key + "):\n");
        for (Book b : sorted) sb.append(b).append("\n");
        JOptionPane.showMessageDialog(this, sb.toString());
    }
}