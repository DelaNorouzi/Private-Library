package main.java.library.service;

import main.java.library.model.Book;
import main.java.library.util.FileManager;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class LibraryService {
    private List<Book> books;

    public LibraryService() {
        this.books = FileManager.loadBooksFromCSV();
        FileManager.saveBooksToCSV(this.books);
    }
    git checkout main
    git pull origin main
    git merge feature-book-content
    git push origin main

    public List<Book> getAllBooks() {
        return books;
    }

    public Optional<Book> findBookById(int id) {
        return books.stream().filter(b -> b.getId() == id).findFirst();
    }

    public void saveBooks() {
        FileManager.saveBooksToCSV(this.books);
    }

    public boolean editBookMetadata(int bookId, String newTitle, String newAuthor, String newPublisher, Integer newYear) {
        Optional<Book> bookOpt = findBookById(bookId);
        if (bookOpt.isPresent()) {
            Book book = bookOpt.get();
            if (newTitle != null && !newTitle.trim().isEmpty()) book.setTitle(newTitle);
            if (newAuthor != null && !newAuthor.trim().isEmpty()) book.setAuthor(newAuthor);
            if (newPublisher != null && !newPublisher.trim().isEmpty()) book.setPublisher(newPublisher);
            if (newYear != null) book.setPublicationYear(newYear);
            saveBooks();
            return true;
        }
        return false;
    }
}