package com.library.ui;

import com.library.model.Book;
import com.library.model.LibraryItem;
import com.library.service.Library;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.Year;
import java.util.List;

public class KestrelFrame extends JFrame {
    private final Library library;
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField titleField;
    private final JTextField authorField;
    private final JTextField yearField;
    private final JTextField searchField;
    private final JComboBox<String> genreBox;

    private int editingId = -1;

    public KestrelFrame() {
        library = new Library();

        setTitle("Personal Library Manager");
        setSize(1050, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        titleField = new JTextField();
        authorField = new JTextField();
        yearField = new JTextField();
        searchField = new JTextField(22);
        genreBox = new JComboBox<>(new String[]{
                "Fiction", "Non-Fiction", "Science", "Technology",
                "History", "Biography", "Fantasy", "Mystery", "Other"
        });

        JPanel formPanel = createFormPanel();
        JPanel searchPanel = createSearchPanel();

        JPanel topPanel = new JPanel(new BorderLayout(8, 8));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        String[] columns = {"ID", "Title", "Author", "Year", "Genre", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(25);
        table.removeColumn(table.getColumnModel().getColumn(0));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Your Library"));
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(5, 10, 5, 10),
                BorderFactory.createTitledBorder("Your Library")
        ));

        JPanel buttonPanel = createButtonPanel();

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent event) {
                if (event.getClickCount() == 2) {
                    showDetails();
                }
            }
        });

        refreshTable(library.getAll());
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 4, 8, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Book Information"));

        panel.add(new JLabel("Title:"));
        panel.add(new JLabel("Author:"));
        panel.add(new JLabel("Year:"));
        panel.add(new JLabel("Genre:"));

        panel.add(titleField);
        panel.add(authorField);
        panel.add(yearField);
        panel.add(genreBox);

        return panel;
    }

    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.add(new JLabel("Search title or author:"));
        panel.add(searchField);

        JButton clearSearchButton = new JButton("Clear Search");
        clearSearchButton.addActionListener(event -> {
            searchField.setText("");
            refreshTable(library.getAll());
        });
        panel.add(clearSearchButton);

        searchField.addActionListener(event ->
                refreshTable(library.search(searchField.getText())));

        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent event) {
                applySearch();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent event) {
                applySearch();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent event) {
                applySearch();
            }
        });

        return panel;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 10));

        JButton saveButton = new JButton("Add Book");
        JButton editButton = new JButton("Edit Selected");
        JButton deleteButton = new JButton("Delete Selected");
        JButton borrowButton = new JButton("Borrow / Return");
        JButton detailsButton = new JButton("View Details");
        JButton clearButton = new JButton("Clear Form");

        saveButton.addActionListener(event -> saveBook());
        editButton.addActionListener(event -> loadSelectedBookForEditing());
        deleteButton.addActionListener(event -> deleteSelectedItem());
        borrowButton.addActionListener(event -> borrowOrReturnSelectedBook());
        detailsButton.addActionListener(event -> showDetails());
        clearButton.addActionListener(event -> clearForm());

        panel.add(saveButton);
        panel.add(editButton);
        panel.add(deleteButton);
        panel.add(borrowButton);
        panel.add(detailsButton);
        panel.add(clearButton);

        return panel;
    }

    private void saveBook() {
        try {
            String title = titleField.getText().trim();
            String author = authorField.getText().trim();
            String yearText = yearField.getText().trim();
            String genre = (String) genreBox.getSelectedItem();

            if (title.isEmpty()) {
                throw new IllegalArgumentException("Please enter the book title.");
            }
            if (author.isEmpty()) {
                throw new IllegalArgumentException("Please enter the author's name.");
            }
            if (yearText.isEmpty()) {
                throw new IllegalArgumentException("Please enter the publication year.");
            }

            int year;
            try {
                year = Integer.parseInt(yearText);
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException("Year must be a whole number.");
            }

            if (year < 1450 || year > Year.now().getValue()) {
                throw new IllegalArgumentException(
                        "Year must be between 1450 and " + Year.now().getValue() + ".");
            }

            if (editingId == -1) {
                Book book = new Book(library.nextId(), title, author, year, genre);
                library.add(book);
                JOptionPane.showMessageDialog(this, "Book added successfully.");
            } else {
                LibraryItem item = library.findById(editingId);
                if (!(item instanceof Book)) {
                    throw new IllegalStateException("The selected book could not be found.");
                }

                Book book = (Book) item;
                book.setTitle(title);
                book.setAuthor(author);
                book.setYear(year);
                book.setGenre(genre);
                library.update(book);

                JOptionPane.showMessageDialog(this, "Book updated successfully.");
            }

            clearForm();
            refreshTable(library.search(searchField.getText()));
        } catch (IllegalArgumentException | IllegalStateException exception) {
            JOptionPane.showMessageDialog(
                    this, exception.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadSelectedBookForEditing() {
        LibraryItem item = getSelectedItem();

        if (item == null) {
            showSelectRowMessage();
            return;
        }

        if (!(item instanceof Book)) {
            JOptionPane.showMessageDialog(this, "Only books can be edited using this form.");
            return;
        }

        Book book = (Book) item;
        editingId = book.getId();
        titleField.setText(book.getTitle());
        authorField.setText(book.getAuthor());
        yearField.setText(String.valueOf(book.getYear()));
        genreBox.setSelectedItem(book.getGenre());

        JOptionPane.showMessageDialog(
                this, "Edit the information above, then click Add Book to save the changes.");
    }

    private void deleteSelectedItem() {
        LibraryItem item = getSelectedItem();

        if (item == null) {
            showSelectRowMessage();
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete \"" + item.getTitle() + "\"?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {
            library.remove(item.getId());
            clearForm();
            refreshTable(library.search(searchField.getText()));
            JOptionPane.showMessageDialog(this, "Item deleted successfully.");
        }
    }

    private void borrowOrReturnSelectedBook() {
        LibraryItem item = getSelectedItem();

        if (item == null) {
            showSelectRowMessage();
            return;
        }

        if (!(item instanceof Book)) {
            JOptionPane.showMessageDialog(this, "This item cannot be borrowed.");
            return;
        }

        Book book = (Book) item;

        try {
            if (book.isBorrowed()) {
                int choice = JOptionPane.showConfirmDialog(
                        this,
                        "Return this book from " + book.getBorrowerName() + "?",
                        "Confirm Return",
                        JOptionPane.YES_NO_OPTION
                );

                if (choice == JOptionPane.YES_OPTION) {
                    book.returnItem();
                    JOptionPane.showMessageDialog(this, "Book returned successfully.");
                }
            } else {
                String borrower = JOptionPane.showInputDialog(
                        this, "Enter the borrower's name:");

                if (borrower != null) {
                    book.borrow(borrower);
                    JOptionPane.showMessageDialog(this, "Book borrowed successfully.");
                }
            }

            refreshTable(library.search(searchField.getText()));
        } catch (IllegalArgumentException | IllegalStateException exception) {
            JOptionPane.showMessageDialog(
                    this, exception.getMessage(), "Borrowing Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showDetails() {
        LibraryItem item = getSelectedItem();

        if (item == null) {
            showSelectRowMessage();
            return;
        }

        JOptionPane.showMessageDialog(
                this,
                item.getDetails(),
                "Item Details",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private LibraryItem getSelectedItem() {
        int selectedViewRow = table.getSelectedRow();

        if (selectedViewRow == -1) {
            return null;
        }

        int selectedModelRow = table.convertRowIndexToModel(selectedViewRow);
        int id = (int) tableModel.getValueAt(selectedModelRow, 0);
        return library.findById(id);
    }

    private void refreshTable(List<LibraryItem> items) {
        tableModel.setRowCount(0);

        for (LibraryItem item : items) {
            if (item instanceof Book) {
                Book book = (Book) item;
                tableModel.addRow(new Object[]{
                        book.getId(),
                        book.getTitle(),
                        book.getAuthor(),
                        book.getYear(),
                        book.getGenre(),
                        book.getStatus()
                });
            } else {
                tableModel.addRow(new Object[]{
                        item.getId(),
                        item.getTitle(),
                        "—",
                        item.getYear(),
                        "Magazine",
                        "N/A"
                });
            }
        }
    }

    private void applySearch() {
        refreshTable(library.search(searchField.getText()));
    }

    private void clearForm() {
        titleField.setText("");
        authorField.setText("");
        yearField.setText("");
        genreBox.setSelectedIndex(0);
        editingId = -1;
        titleField.requestFocusInWindow();
    }

    private void showSelectRowMessage() {
        JOptionPane.showMessageDialog(
                this,
                "Please select an item from the table first.",
                "No Item Selected",
                JOptionPane.WARNING_MESSAGE
        );
    }
}