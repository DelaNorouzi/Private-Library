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
