package main.java.library.ui;

import main.java.library.model.Book;
import main.java.library.service.LibraryService;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class MainFrame {
    public void createBooksPanel(){
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel,BoxLayout.Y_AXIS));

        List<Book> books = LibraryService.getAllBooks();

        for( Book b : books){
            JButton bookButton = new JButton(b.getTitle());

            bookButton.addActionListener(e ->{
                    selectedBook = book;
                    showBookMenu();
            });

            panel.add(bookButton);
        }
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> {
            frame.getContentPane().removeAll();
            createBooksPanel();
            frame.revalidate();
            frame.repaint();
        });
        panel.add(refreshButton);

        frame.setContentPane(panel);
        frame.revalidate();
    }
    private void showBookMenu() {

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(7,2));

        JTextField titleField = new JTextField(selectedBook.getTitle());
        JTextField authorField = new JTextField(selectedBook.getAuthor());
        JTextField publisherField = new JTextField(selectedBook.getPublisher());
        JTextField yearField = new JTextField(String.valueOf(selectedBook.getYear()));

        JLabel linesLabel = new JLabel(
                "Lines: " + LibraryService.countLines(selectedBook)
        );

        panel.add(new JLabel("Title"));
        panel.add(titleField);

        panel.add(new JLabel("Author"));
        panel.add(authorField);

        panel.add(new JLabel("Publisher"));
        panel.add(publisherField);

        panel.add(new JLabel("Year"));
        panel.add(yearField);

        panel.add(linesLabel);

        JButton saveButton = new JButton("Save Metadata");

        saveButton.addActionListener(e -> {
            try {
                boolean success = LibraryService.editBookContent(
                        selectedBook.getId(),
                        titleField.getText(),
                        authorField.getText(),
                        publisherField.getText(),
                        Integer.parseInt(yearField.getText())
                );

                if(success)
                    JOptionPane.showMessageDialog(frame,"Saved successfully");
                else
                    JOptionPane.showMessageDialog(frame,"Error saving");

            } catch(Exception ex) {
                JOptionPane.showMessageDialog(frame,"Error");
            }
        });

        JButton readButton = new JButton("Read Book");
        readButton.addActionListener(e -> openBook(false));

        JButton editButton = new JButton("Edit Book");
        editButton.addActionListener(e -> openBook(true));

        JButton backButton = new JButton("Back");
        backButton.addActionListener(e -> createBooksPanel());

        panel.add(saveButton);
        panel.add(readButton);
        panel.add(editButton);
        panel.add(backButton);

        frame.setContentPane(panel);
        frame.revalidate();
    }
    private void openBook(boolean editable) {

        JPanel panel = new JPanel(new BorderLayout());

        pages = libraryService.getBookPages(selectedBook, 20);
        currentPage = 0;

        JTextArea pageArea = new JTextArea(pages.get(currentPage));

        pageArea.setEditable(editable);
        pageArea.setLineWrap(true);
        pageArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(pageArea);

        panel.add(scrollPane, BorderLayout.CENTER);

        JButton prevButton = new JButton("<");
        JButton nextButton = new JButton(">");

        prevButton.addActionListener(e -> {
            if(currentPage > 0){
                currentPage--;
                pageArea.setText(pages.get(currentPage));
            }
        });

        nextButton.addActionListener(e -> {
            if(currentPage < pages.size()-1){
                currentPage++;
                pageArea.setText(pages.get(currentPage));
            }
        });

        JPanel navPanel = new JPanel();
        navPanel.add(prevButton);
        navPanel.add(nextButton);

        if(editable){

            JButton applyButton = new JButton("Apply");

            applyButton.addActionListener(e -> {
                try{

                    StringBuilder newContent = new StringBuilder();

                    for(int i=0;i<pages.size();i++){
                        if(i == currentPage)
                            newContent.append(pageArea.getText());
                        else
                            newContent.append(pages.get(i));

                        newContent.append("\n");
                    }

                    boolean success = libraryService.editBookContent(
                            selectedBook.getId(),
                            newContent.toString()
                    );

                    if(success)
                        JOptionPane.showMessageDialog(frame,"Saved");
                    else
                        JOptionPane.showMessageDialog(frame,"Error");

                }catch(Exception ex){
                    JOptionPane.showMessageDialog(frame,"File error");
                }
            });

            navPanel.add(applyButton);
        }

        JButton backButton = new JButton("Back");
        backButton.addActionListener(e -> showBookMenu());

        navPanel.add(backButton);

        panel.add(navPanel, BorderLayout.SOUTH);

        frame.setContentPane(panel);
        frame.revalidate();
    }


}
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
