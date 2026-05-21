package main;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class LibraryGUI extends JFrame {

    // ── Light mode palette ────────────────────────────────────────────────────
    private static final Color BG_PAGE    = new Color(0xF7, 0xF5, 0xF2);
    private static final Color BG_WHITE   = Color.WHITE;
    private static final Color BG_HEADER  = Color.WHITE;
    private static final Color BG_TOOLBAR = new Color(0xFC, 0xFB, 0xF9);
    private static final Color BG_ROW_ALT = new Color(0xFA, 0xF9, 0xF7);
    private static final Color BG_SEL     = new Color(0xEF, 0xE8, 0xD8);

    private static final Color ACCENT     = new Color(0x8B, 0x5E, 0x1A);
    private static final Color ACCENT_BTN = new Color(0xA0, 0x6C, 0x20);
    private static final Color ACCENT_HOV = new Color(0x7A, 0x52, 0x16);
    private static final Color DANGER     = new Color(0xB9, 0x3A, 0x2A);
    private static final Color DANGER_HOV = new Color(0x9C, 0x2F, 0x21);

    private static final Color TEXT_PRI   = new Color(0x1A, 0x17, 0x13);
    private static final Color TEXT_SEC   = new Color(0x5C, 0x54, 0x4A);
    private static final Color TEXT_MUTED = new Color(0x9C, 0x94, 0x8A);
    private static final Color BORDER_LT  = new Color(0xE2, 0xDE, 0xD8);
    private static final Color BORDER_MED = new Color(0xCC, 0xC6, 0xBE);

    private Library library;
    private DefaultTableModel tableModel;
    private JTable bookTable;
    private JTextField searchField;
    private JComboBox<String> sortCombo;
    private JLabel statTotal, statGenres, statAuthors;

    public LibraryGUI() {
        library = new Library();
        setTitle("Codex — Library Management");
        setSize(1060, 700);
        setMinimumSize(new Dimension(820, 560));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception ignored) {}

        getContentPane().setBackground(BG_PAGE);
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);

        refreshTable();
    }

    // ── HEADER ────────────────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(BG_HEADER);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(BORDER_LT);
                g.drawLine(0, getHeight()-1, getWidth(), getHeight()-1);
            }
        };
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(14, 28, 14, 28));

        // Logo
        JPanel logo = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        logo.setOpaque(false);

        // Icon box
        JPanel iconBox = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ACCENT);
                g2.fillRoundRect(0, 0, 34, 34, 8, 8);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Dialog", Font.PLAIN, 17));
                FontMetrics fm = g2.getFontMetrics();
                String icon = "\uD83D\uDCDA";
                int x = (34 - fm.stringWidth(icon)) / 2;
                int y = (34 - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(icon, x, y);
                g2.dispose();
            }
        };
        iconBox.setPreferredSize(new Dimension(34, 34));
        iconBox.setOpaque(false);

        JPanel textStack = new JPanel();
        textStack.setLayout(new BoxLayout(textStack, BoxLayout.Y_AXIS));
        textStack.setOpaque(false);

        JLabel appName = new JLabel("Codex");
        appName.setFont(new Font("Georgia", Font.BOLD, 18));
        appName.setForeground(TEXT_PRI);

        JLabel appSub = new JLabel("LIBRARY SYSTEM");
        appSub.setFont(new Font("SansSerif", Font.PLAIN, 9));
        appSub.setForeground(TEXT_MUTED);

        textStack.add(appName);
        textStack.add(Box.createVerticalStrut(1));
        textStack.add(appSub);
        logo.add(iconBox);
        logo.add(textStack);

        // Stats
        JPanel stats = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        stats.setOpaque(false);
        statTotal   = makeStatWidget("0", "Books");
        statGenres  = makeStatWidget("0", "Genres");
        statAuthors = makeStatWidget("0", "Authors");
        stats.add(statTotal.getParent());
        stats.add(makeDivider());
        stats.add(statGenres.getParent());
        stats.add(makeDivider());
        stats.add(statAuthors.getParent());

        header.add(logo, BorderLayout.WEST);
        header.add(stats, BorderLayout.EAST);
        return header;
    }

    private JPanel makeDivider() {
        JPanel d = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(BORDER_LT);
                g.drawLine(0, 6, 0, getHeight()-6);
            }
        };
        d.setPreferredSize(new Dimension(1, 40));
        d.setOpaque(false);
        return d;
    }

    private JLabel makeStatWidget(String num, String label) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(0, 24, 0, 24));

        JLabel numLabel = new JLabel(num, SwingConstants.CENTER);
        numLabel.setFont(new Font("Georgia", Font.BOLD, 21));
        numLabel.setForeground(ACCENT);
        numLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel txt = new JLabel(label.toUpperCase(), SwingConstants.CENTER);
        txt.setFont(new Font("SansSerif", Font.PLAIN, 9));
        txt.setForeground(TEXT_MUTED);
        txt.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(numLabel);
        panel.add(Box.createVerticalStrut(2));
        panel.add(txt);
        return numLabel;
    }

    // ── CENTER (TOOLBAR + TABLE) ───────────────────────────────────────────────
    private JPanel buildCenter() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(BG_PAGE);

        outer.add(buildToolbar(), BorderLayout.NORTH);
        outer.add(buildTable(),   BorderLayout.CENTER);
        outer.add(buildStatusBar(), BorderLayout.SOUTH);
        return outer;
    }

    private JPanel buildToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10)) {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(BG_TOOLBAR);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(BORDER_LT);
                g.drawLine(0, getHeight()-1, getWidth(), getHeight()-1);
            }
        };
        toolbar.setOpaque(false);
        toolbar.setBorder(new EmptyBorder(2, 20, 2, 20));

        // Search field — uses plain JTextField trick for clean look
        searchField = new JTextField(22);
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        searchField.setForeground(TEXT_MUTED);
        searchField.setText("Search by title, author, ID or genre…");
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_MED, 1),
                new EmptyBorder(7, 10, 7, 10)));
        searchField.setBackground(BG_WHITE);
        searchField.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                if (searchField.getForeground().equals(TEXT_MUTED)) {
                    searchField.setText(""); searchField.setForeground(TEXT_PRI);
                }
            }
            @Override public void focusLost(FocusEvent e) {
                if (searchField.getText().isEmpty()) {
                    searchField.setForeground(TEXT_MUTED);
                    searchField.setText("Search by title, author, ID or genre…");
                }
            }
        });
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { refreshTable(); }
            public void removeUpdate(DocumentEvent e)  { refreshTable(); }
            public void changedUpdate(DocumentEvent e) { refreshTable(); }
        });

        sortCombo = new JComboBox<>(new String[]{"Sort by…", "Title", "Author", "Year ↑", "Year ↓", "Genre"});
        sortCombo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        sortCombo.setBackground(BG_WHITE);
        sortCombo.setForeground(TEXT_PRI);
        sortCombo.setPreferredSize(new Dimension(130, 34));
        sortCombo.setBorder(BorderFactory.createLineBorder(BORDER_MED, 1));
        sortCombo.addActionListener(e -> refreshTable());

        JButton addBtn    = accentButton("+ Add Book", ACCENT_BTN, ACCENT_HOV, Color.WHITE);
        JButton editBtn   = outlineButton("Edit");
        JButton deleteBtn = dangerButton("Delete");

        addBtn.addActionListener(e    -> openAddDialog());
        editBtn.addActionListener(e   -> openEditDialog());
        deleteBtn.addActionListener(e -> deleteSelected());

        toolbar.add(searchField);
        toolbar.add(sortCombo);
        toolbar.add(Box.createHorizontalStrut(4));
        toolbar.add(addBtn);
        toolbar.add(editBtn);
        toolbar.add(deleteBtn);
        return toolbar;
    }

    private JScrollPane buildTable() {
        String[] cols = {"ID", "Title", "Author", "Year", "Genre"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        bookTable = new JTable(tableModel);
        styleTable(bookTable);

        JScrollPane scroll = new JScrollPane(bookTable);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setBackground(BG_WHITE);
        scroll.getViewport().setBackground(BG_WHITE);

        bookTable.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) openEditDialog();
            }
        });
        bookTable.getInputMap(JComponent.WHEN_FOCUSED)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "delete");
        bookTable.getActionMap().put("delete", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { deleteSelected(); }
        });
        return scroll;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 5)) {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(BG_TOOLBAR);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(BORDER_LT);
                g.drawLine(0, 0, getWidth(), 0);
            }
        };
        bar.setOpaque(false);
        JLabel hint = new JLabel("Double-click a row to edit  ·  Select a row then press Delete");
        hint.setFont(new Font("SansSerif", Font.PLAIN, 11));
        hint.setForeground(TEXT_MUTED);
        bar.add(hint);
        return bar;
    }

    // ── TABLE STYLING ─────────────────────────────────────────────────────────
    private void styleTable(JTable t) {
        t.setBackground(BG_WHITE);
        t.setForeground(TEXT_PRI);
        t.setSelectionBackground(BG_SEL);
        t.setSelectionForeground(ACCENT);
        t.setGridColor(BORDER_LT);
        t.setRowHeight(40);
        t.setFont(new Font("SansSerif", Font.PLAIN, 13));
        t.setShowHorizontalLines(true);
        t.setShowVerticalLines(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFillsViewportHeight(true);

        JTableHeader th = t.getTableHeader();
        th.setBackground(BG_TOOLBAR);
        th.setForeground(TEXT_MUTED);
        th.setFont(new Font("SansSerif", Font.BOLD, 10));
        th.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_MED));
        th.setReorderingAllowed(false);
        th.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                l.setBackground(BG_TOOLBAR);
                l.setForeground(TEXT_MUTED);
                l.setFont(new Font("SansSerif", Font.BOLD, 10));
                l.setBorder(new EmptyBorder(0, 14, 0, 14));
                l.setText(v == null ? "" : v.toString().toUpperCase());
                return l;
            }
        });

        DefaultTableCellRenderer cell = new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                l.setBorder(new EmptyBorder(0, 14, 0, 14));
                l.setBackground(sel ? BG_SEL : (r % 2 == 0 ? BG_WHITE : BG_ROW_ALT));
                if (c == 0) {
                    l.setForeground(sel ? ACCENT : TEXT_MUTED);
                    l.setFont(new Font("Monospaced", Font.PLAIN, 11));
                } else if (c == 1) {
                    l.setForeground(sel ? ACCENT : TEXT_PRI);
                    l.setFont(new Font("Georgia", Font.PLAIN, 13));
                } else {
                    l.setForeground(sel ? ACCENT : TEXT_SEC);
                    l.setFont(new Font("SansSerif", Font.PLAIN, 13));
                }
                return l;
            }
        };
        for (int i = 0; i < t.getColumnCount(); i++)
            t.getColumnModel().getColumn(i).setCellRenderer(cell);

        int[] widths = {80, 290, 190, 70, 130};
        for (int i = 0; i < widths.length; i++)
            t.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
    }

    // ── DATA — FIXED SORTING ──────────────────────────────────────────────────
    private void refreshTable() {
        // 1. Get search query (ignore placeholder text)
        String raw = searchField == null ? "" : searchField.getText().trim();
        String q = raw.equals("Search by title, author, ID or genre…") ? "" : raw.toLowerCase();

        // 2. Start from full list
        List<Book> books = new ArrayList<>(library.getAllBooks());

        // 3. Filter
        if (!q.isEmpty()) {
            books = books.stream().filter(b ->
                    b.getTitle().toLowerCase().contains(q) ||
                            b.getAuthor().toLowerCase().contains(q) ||
                            b.getBookId().toLowerCase().contains(q) ||
                            b.getGenre().toLowerCase().contains(q)
            ).collect(Collectors.toList());
        }

        // 4. Sort
        String sortKey = sortCombo == null ? "" : (String) sortCombo.getSelectedItem();
        if (sortKey != null && !books.isEmpty()) {
            switch (sortKey) {
                case "Title":
                    books.sort(Comparator.comparing(b -> b.getTitle().toLowerCase()));
                    break;
                case "Author":
                    books.sort(Comparator.comparing(b -> b.getAuthor().toLowerCase()));
                    break;
                case "Year ↑":
                    books.sort(Comparator.comparingInt(Book::getYear));
                    break;
                case "Year ↓":
                    books.sort(Comparator.comparingInt(Book::getYear).reversed());
                    break;
                case "Genre":
                    books.sort(Comparator.comparing(b -> b.getGenre().toLowerCase()));
                    break;
            }
        }

        // 5. Clear table
        tableModel.setRowCount(0);

        // 6. Show message if no results
        if (books.isEmpty()) {
            if (q.isEmpty()) {
                // Library is completely empty
                tableModel.addRow(new Object[]{"", "No books in library yet.", "", "", ""});
            } else {
                // Search returned no results
                tableModel.addRow(new Object[]{"", "No matching books found", "", "", ""});
            }
        }
        // 7. Normal data
        else {
            for (Book b : books) {
                tableModel.addRow(new Object[]{
                        b.getBookId(),
                        b.getTitle(),
                        b.getAuthor(),
                        b.getYear(),
                        b.getGenre()
                });
            }
        }

        updateStats();
    }
    private void updateStats() {
        List<Book> all = library.getAllBooks();
        statTotal.setText(String.valueOf(all.size()));
        statGenres.setText(String.valueOf(
                all.stream().map(Book::getGenre).distinct().count()));
        statAuthors.setText(String.valueOf(
                all.stream().map(Book::getAuthor).distinct().count()));
    }

    // ── DIALOGS ───────────────────────────────────────────────────────────────
    private void openAddDialog() {
        BookDialog dlg = new BookDialog(this, "Add New Book", null);
        dlg.setVisible(true);
        if (dlg.getResult() != null) {
            Book book = dlg.getResult();
            if (library.addBook(book)) {
                refreshTable();
                toast("Book added:  + book.getTitle() + ");
            } else {
                JOptionPane.showMessageDialog(this,
                        "A book with ID  + book.getBookId() + already exists.",
                        "Duplicate ID", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void openEditDialog() {
        int row = bookTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a book to edit.",
                    "No Selection", JOptionPane.INFORMATION_MESSAGE); return;
        }
        String id = (String) tableModel.getValueAt(row, 0);
        Book existing = library.getBookById(id);
        if (existing == null) { JOptionPane.showMessageDialog(this, "Book not found."); return; }
        BookDialog dlg = new BookDialog(this, "Edit Book", existing);
        dlg.setVisible(true);
        if (dlg.getResult() != null) {
            if (library.updateBook(id, dlg.getResult())) {
                refreshTable();
                toast("Book updated successfully.");
            }
        }
    }

    private void deleteSelected() {
        int row = bookTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a book to delete.",
                    "No Selection", JOptionPane.INFORMATION_MESSAGE); return;
        }
        String id    = (String) tableModel.getValueAt(row, 0);
        String title = (String) tableModel.getValueAt(row, 1);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Remove  + title +  from the collection?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION && library.deleteBook(id)) {
            refreshTable();
            toast("Book removed.");
        }
    }

    private void toast(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Codex", JOptionPane.INFORMATION_MESSAGE);
    }

    // ── BUTTON FACTORY ────────────────────────────────────────────────────────
    private JButton accentButton(String text, Color bg, Color hov, Color fg) {
        JButton b = new JButton(text) {
            boolean over = false;
            { addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { over=true;  repaint(); }
                public void mouseExited(MouseEvent e)  { over=false; repaint(); }
            }); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(over ? hov : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setForeground(fg);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setBorder(new EmptyBorder(7, 16, 7, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JButton outlineButton(String text) {
        JButton b = new JButton(text) {
            boolean over = false;
            { addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { over=true;  repaint(); }
                public void mouseExited(MouseEvent e)  { over=false; repaint(); }
            }); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(over ? new Color(0xE8, 0xE2, 0xD8) : BG_WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(BORDER_MED);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setForeground(TEXT_PRI);
        b.setFont(new Font("SansSerif", Font.PLAIN, 13));
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setBorder(new EmptyBorder(7, 14, 7, 14));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JButton dangerButton(String text) {
        JButton b = new JButton(text) {
            boolean over = false;
            { addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { over=true;  repaint(); }
                public void mouseExited(MouseEvent e)  { over=false; repaint(); }
            }); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(over ? new Color(0xFF, 0xEE, 0xEC) : BG_WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(new Color(DANGER.getRed(), DANGER.getGreen(), DANGER.getBlue(), 130));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setForeground(DANGER);
        b.setFont(new Font("SansSerif", Font.PLAIN, 13));
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setBorder(new EmptyBorder(7, 14, 7, 14));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // ── ENTRY POINT ───────────────────────────────────────────────────────────
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LibraryGUI().setVisible(true));
    }

    // ══════════════════════════════════════════════════════════════════════════
    // BookDialog — Add / Edit modal
    // ══════════════════════════════════════════════════════════════════════════
    class BookDialog extends JDialog {
        private JTextField fId, fTitle, fAuthor, fYear, fGenre;
        private Book result = null;

        BookDialog(Frame owner, String heading, Book prefill) {
            super(owner, heading, true);
            setSize(430, 400);
            setLocationRelativeTo(owner);
            setResizable(false);
            getContentPane().setBackground(BG_WHITE);
            setLayout(new BorderLayout());

            // Header strip
            JPanel strip = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 12)) {
                @Override protected void paintComponent(Graphics g) {
                    g.setColor(BG_PAGE);
                    g.fillRect(0, 0, getWidth(), getHeight());
                    g.setColor(BORDER_LT);
                    g.drawLine(0, getHeight()-1, getWidth(), getHeight()-1);
                }
            };
            strip.setOpaque(false);
            JLabel headLabel = new JLabel(heading);
            headLabel.setFont(new Font("Georgia", Font.BOLD, 15));
            headLabel.setForeground(TEXT_PRI);
            strip.add(headLabel);

            // Form
            JPanel form = new JPanel(new GridBagLayout());
            form.setBackground(BG_WHITE);
            form.setBorder(new EmptyBorder(20, 24, 10, 24));
            GridBagConstraints gc = new GridBagConstraints();
            gc.fill = GridBagConstraints.HORIZONTAL;
            gc.insets = new Insets(0, 0, 12, 0);
            gc.weightx = 1;

            fId     = dialogInput();
            fTitle  = dialogInput();
            fAuthor = dialogInput();
            fYear   = dialogInput();
            fGenre  = dialogInput();

            if (prefill != null) {
                fId.setText(prefill.getBookId());   fId.setEnabled(false);
                fTitle.setText(prefill.getTitle());
                fAuthor.setText(prefill.getAuthor());
                fYear.setText(String.valueOf(prefill.getYear()));
                fGenre.setText(prefill.getGenre());
            }

            gc.gridx = 0; gc.gridy = 0;
            form.add(formRow("Book ID", fId), gc);
            gc.gridy = 1;
            form.add(formRow("Title", fTitle), gc);
            gc.gridy = 2;
            form.add(formRow("Author", fAuthor), gc);

            // Year + Genre on same row
            JPanel half = new JPanel(new GridLayout(1, 2, 14, 0));
            half.setOpaque(false);
            half.add(formRow("Year", fYear));
            half.add(formRow("Genre", fGenre));
            gc.gridy = 3;
            form.add(half, gc);

            // Footer
            JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12)) {
                @Override protected void paintComponent(Graphics g) {
                    g.setColor(BG_PAGE);
                    g.fillRect(0, 0, getWidth(), getHeight());
                    g.setColor(BORDER_LT);
                    g.drawLine(0, 0, getWidth(), 0);
                }
            };
            footer.setOpaque(false);

            JButton cancel = outlineButton("Cancel");
            JButton save   = accentButton(
                    prefill == null ? "Add Book" : "Save Changes",
                    ACCENT_BTN, ACCENT_HOV, Color.WHITE);

            cancel.addActionListener(e -> dispose());
            save.addActionListener(e -> { if (doValidate()) dispose(); });
            getRootPane().setDefaultButton(save);

            footer.add(cancel);
            footer.add(save);

            add(strip,  BorderLayout.NORTH);
            add(form,   BorderLayout.CENTER);
            add(footer, BorderLayout.SOUTH);
        }

        private boolean doValidate() {
            String id    = fId.getText().trim();
            String title = fTitle.getText().trim();
            String auth  = fAuthor.getText().trim();
            String yr    = fYear.getText().trim();
            String genre = fGenre.getText().trim();
            if (id.isEmpty() || title.isEmpty() || auth.isEmpty() || yr.isEmpty() || genre.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields are required.",
                        "Validation", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            try {
                result = new Book(id, title, auth, Integer.parseInt(yr), genre);
                return true;
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Year must be a valid number.",
                        "Validation", JOptionPane.WARNING_MESSAGE);
                return false;
            }
        }

        Book getResult() { return result; }

        private JTextField dialogInput() {
            JTextField f = new JTextField();
            f.setFont(new Font("SansSerif", Font.PLAIN, 13));
            f.setForeground(TEXT_PRI);
            f.setBackground(BG_WHITE);
            f.setCaretColor(ACCENT);
            f.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_MED, 1),
                    new EmptyBorder(7, 10, 7, 10)));
            f.setDisabledTextColor(TEXT_MUTED);
            return f;
        }

        private JPanel formRow(String label, JTextField field) {
            JPanel p = new JPanel(new BorderLayout(0, 5));
            p.setOpaque(false);
            JLabel l = new JLabel(label.toUpperCase());
            l.setFont(new Font("SansSerif", Font.BOLD, 9));
            l.setForeground(TEXT_MUTED);
            p.add(l, BorderLayout.NORTH);
            p.add(field, BorderLayout.CENTER);
            return p;
        }
    }
}