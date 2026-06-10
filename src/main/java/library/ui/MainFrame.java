package main.java.library.ui;

import main.java.library.model.Book;
import main.java.library.service.LibraryService;

import javax.swing.*;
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
}
