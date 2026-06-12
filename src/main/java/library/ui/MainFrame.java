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
                selectedBook = book;
                showBookMenu();
            });
            booksPanel.add(bookBtn);
        }
        
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> {
            booksPanel.removeAll();
            createBooksPanel();
            booksPanel.revalidate();
            booksPanel.repaint();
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


}