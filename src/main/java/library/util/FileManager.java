package main.java.library.util;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import main.java.library.model.Book;

public class FileManager  {
    static final String BOOKS_TEXT_DIR = "data\\books_texts\\Files";
    static final String BOOK_LIST_CSV ="data\\books_text\\Files\\Book_List.txt" ;

    public static List<Book> loadBooksFromCSV(String[] args){
        List<Book> books = new ArrayList<>();
        File file = new File("data\\books_text\\Files\\Book_List.txt");
        int idcounter = 1;

        try (Scanner scn = new Scanner(file)) {
            scn.nextLine();//no header

            while (scn.hasNextLine()) {
                String line = scn.nextLine();
                String[] parts = line.split(",");
                Book book = new Book(
                         idcounter++,
                        parts[0].trim(),
                        parts[4].trim(),
                        parts[1].trim(),
                        parts[2].trim(),
                        Integer.parseInt(parts[3].trim()));

                books.add(book);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return books;
    }
}
