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
        backBtn.addActionListener(e -> {
            getContentPane().removeAll();
            createBooksPanel();
            revalidate();
            repaint();
        });

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(saveMetaBtn);
        buttonPanel.add(readBtn);
        buttonPanel.add(editBtn);
        buttonPanel.add(backBtn);
        
        JPanel container = new JPanel(new BorderLayout());
        container.add(menuPanel, BorderLayout.CENTER);
        container.add(buttonPanel, BorderLayout.SOUTH);

        setContentPane(new JScrollPane(menuPanel));
        revalidate();
        repaint();    }
    private void openBook(boolean editable) {
        pages = service.getBookPages(selectedBook, 50);
        currentPage = 0;

        readerPanel = new JPanel(new BorderLayout());

        pageArea = new JTextArea();
        pageArea.setLineWrap(true);
        pageArea.setWrapStyleWord(true);
        pageArea.setEditable(editable);
        if (!pages.isEmpty()) pageArea.setText(pages.get(currentPage));

        JPanel navPanel = new JPanel();
        JButton prevBtn = new JButton("<");
        JButton nextBtn = new JButton(">");

        prevBtn.addActionListener(e -> {
            if (currentPage > 0) {
                if (editable) pages.set(currentPage, pageArea.getText());
                currentPage--;
                pageArea.setText(pages.get(currentPage));}
        });
        nextBtn.addActionListener(e -> {
            if (currentPage < pages.size() - 1) {
                if (editable) pages.set(currentPage, pageArea.getText());
                currentPage++;
                pageArea.setText(pages.get(currentPage));
            }
        });

        navPanel.add(prevBtn);
        navPanel.add(nextBtn);

        if (editable) {
            JButton applyBtn = new JButton("Apply");
            applyBtn.addActionListener(e -> {
                pages.set(currentPage, pageArea.getText());
                StringBuilder fullText = new StringBuilder();
                for (String p : pages) fullText.append(p);
                try {
                    boolean ok = service.editBookContent(selectedBook.getId(), fullText.toString());
                    JOptionPane.showMessageDialog(this, ok ? "Content saved." : "Book not found.");
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(this, "Error saving: " + ex.getMessage());
                }
            });
            navPanel.add(applyBtn);
        }

        JButton backBtn = new JButton("Back");
        backBtn.addActionListener(e -> showBookMenu());
        navPanel.add(backBtn);

        readerPanel.add(new JScrollPane(pageArea), BorderLayout.CENTER);
        readerPanel.add(navPanel, BorderLayout.SOUTH);

        setContentPane(readerPanel);
        revalidate();
        repaint();
    }


}