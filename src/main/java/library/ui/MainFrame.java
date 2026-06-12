package main.java.library.ui;

import main.java.library.model.Book;
import main.java.library.service.LibraryService;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.List;

public class MainFrame extends JFrame {
    private LibraryService service;
    private JPanel booksPanel;
    private JPanel menuPanel;
    private JPanel readerPanel;
    private Book selectedBook;

    private JTextField titleField;
    private JTextField authorField;
    private JTextField publisherField;
    private JTextField yearField;

    private JTextArea pageArea;
    private List<String> pages;
    private int currentPage;

    public MainFrame() {
        service = new LibraryService();
        setTitle("Personal Library System");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        createBooksPanel();
        add(booksPanel);
        setVisible(true);
    }

    private void createBooksPanel() {
        booksPanel = new JPanel();
        booksPanel.setLayout(new FlowLayout());

        List<Book> books = service.getAllBooks();
        for (Book book : books) {
            JButton bookBtn = new JButton(book.getTitle());
            bookBtn.addActionListener(e -> {
                System.out.println("Clicked on: " + book.getTitle());
                try {
                    selectedBook = book;
                    showBookMenu();
                } catch (Exception ex) {
                    System.err.println("Error showing book menu!");
                    ex.printStackTrace();
                }
            });
            booksPanel.add(bookBtn);
        }

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> {
            // ساخت مجدد پنل کتاب‌ها
            createBooksPanel();
            // استفاده از این متد برای جایگزینی اصولی پنل جدید در صفحه اصلی
            switchPanel(booksPanel);
        });
        booksPanel.add(refreshBtn);
    }

    private void showBookMenu() {
        menuPanel = new JPanel(new GridLayout(6, 2));

        titleField = new JTextField(selectedBook.getTitle());
        authorField = new JTextField(selectedBook.getAuthor());
        publisherField = new JTextField(selectedBook.getPublisher());
        yearField = new JTextField(String.valueOf(selectedBook.getPublicationYear()));

        menuPanel.add(new JLabel("Title:"));
        menuPanel.add(titleField);
        menuPanel.add(new JLabel("Author:"));
        menuPanel.add(authorField);
        menuPanel.add(new JLabel("Publisher:"));
        menuPanel.add(publisherField);
        menuPanel.add(new JLabel("Year:"));
        menuPanel.add(yearField);

        int lines = service.countLines(selectedBook);
        menuPanel.add(new JLabel("Total Lines:"));
        menuPanel.add(new JLabel(String.valueOf(lines)));

        JButton saveMetaBtn = new JButton("Save Metadata");
        saveMetaBtn.addActionListener(e -> {
            try {
                service.editBookMetadata(selectedBook.getId(), titleField.getText(), authorField.getText(),
                        publisherField.getText(), Integer.parseInt(yearField.getText()));
                JOptionPane.showMessageDialog(this, "Metadata saved successfully.");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid year format.");
            }
        });

        JButton readBtn = new JButton("Read Book");
        readBtn.addActionListener(e -> openBook(false));

        JButton editBtn = new JButton("Edit Book");
        editBtn.addActionListener(e -> openBook(true));

        JButton backBtn = new JButton("Back");
        backBtn.addActionListener(e -> switchPanel(booksPanel));

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(saveMetaBtn);
        buttonPanel.add(readBtn);
        buttonPanel.add(editBtn);
        buttonPanel.add(backBtn);

        JPanel container = new JPanel(new BorderLayout());
        container.add(menuPanel, BorderLayout.CENTER);
        container.add(buttonPanel, BorderLayout.SOUTH);

        switchPanel(container);
    }

    private void openBook(boolean editable) {
        readerPanel = new JPanel(new BorderLayout());

        pages = service.getBookPages(selectedBook, 20); // Using 20 lines per page as an example
        currentPage = 0;

        pageArea = new JTextArea();
        pageArea.setEditable(editable);
        pageArea.setLineWrap(true);
        pageArea.setWrapStyleWord(true);

        if (!pages.isEmpty()) {
            pageArea.setText(pages.get(currentPage));
        }

        JPanel navPanel = new JPanel();
        JButton prevBtn = new JButton("<");
        prevBtn.addActionListener(e -> {
            if (currentPage > 0) {
                // If editing, save current page text back to the list before turning
                if(editable && !pages.isEmpty()) pages.set(currentPage, pageArea.getText());
                currentPage--;
                pageArea.setText(pages.get(currentPage));
            }
        });

        JButton nextBtn = new JButton(">");
        nextBtn.addActionListener(e -> {
            if (currentPage < pages.size() - 1) {
                if(editable && !pages.isEmpty()) pages.set(currentPage, pageArea.getText());
                currentPage++;
                pageArea.setText(pages.get(currentPage));
            }
        });

        JButton backBtn = new JButton("Back");
        backBtn.addActionListener(e -> showBookMenu());

        navPanel.add(prevBtn);
        navPanel.add(nextBtn);
        navPanel.add(backBtn);

        if (editable) {
            JButton applyBtn = new JButton("Apply");
            applyBtn.addActionListener(e -> {
                if(!pages.isEmpty()) pages.set(currentPage, pageArea.getText());
                String fullContent = String.join("", pages);
                try {
                    service.editBookContent(selectedBook.getId(), fullContent);
                    JOptionPane.showMessageDialog(this, "Content updated successfully!");
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(this, "Error saving content.");
                }
            });
            navPanel.add(applyBtn);
        }

        readerPanel.add(new JScrollPane(pageArea), BorderLayout.CENTER);
        readerPanel.add(navPanel, BorderLayout.SOUTH);

        switchPanel(readerPanel);
    }

    private void switchPanel(JPanel panel) {
        getContentPane().removeAll();
        add(panel);
        revalidate();
        repaint();
    }
}