package main.java.library.service;

import main.java.library.model.Book;
import main.java.library.util.FileManager;

import java.util.List;

public class LibraryService {

    public List<String> getBookPages(Book book, int linesPerPage) {
        if (book == null || book.getPath() == null) {
            return List.of("خطا: اطلاعات کتاب ناقص است.");
        }
        return FileManager.readBookPages(book.getPath(), linesPerPage);
    }
    public String readFullText(int bookId){
        Book foundbook = null;
        for (Book b : books){
            if(b.getId() == bookId){
                foundbook = b ;
                break;;
            }
        }
        if(foundbook != null){
            return FileManager.readFullText(foundbook.getPath());
        }else {
            return "";
        }
    }
    public boolean editBookContent(int bookId, String newContent) throws java.io.IOException{
        Book foundbook = null;
        for (Book b : books){
            if(b.getId() == bookId) {
                foundbook = b;
                break;
            }
        }
        if(foundbook == null){
            return false;
        }try {
            FileManager.writeBookText(foundbook.getPath(), newContent);
            return true;
        } catch (java.io.IOException e) {
            throw e;
        }
    }
    public static int countLines(Book book){
        String filePath = book.getTextFilePath();
        return FileManager.countLines(filePath);
    }

}
import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class LibraryService {
    private List<Book> books;

    public LibraryService() {
        this.books = FileManager.loadBooksFromCSV();
        FileManager.saveBooksToCSV(this.books);
    }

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
