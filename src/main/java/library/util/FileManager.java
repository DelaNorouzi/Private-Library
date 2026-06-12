package main.java.library.util;

import java.io.*;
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
    public static void saveBooksToCSV(List<Book> books){
        try (BufferedWriter bw  = new BufferedWriter(new FileWriter(BOOK_LIST_CSV))){
            bw.write("Title,Author,Publisher,Publication Year,Path");
            bw.newLine();

            String line = String.format("%s,%s,%s,%d,%s",
                    book.gettitle(),
                    book.getAuthor(),
                    book.getPublisher(),
                    book.getYear(),
                    book.getPath()
            );
            bw.write(line);
            bw.newLine();
        } catch (IOException e ){
            System.err.println("eror "+e.getMessage());
        }
    }
    public static List<String> readBookPages(String filePath, int linesPerPage){
        List<String> pages = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) {
            pages.add("خطا: فایل کتاب در مسیر مورد نظر یافت نشد.");
            return pages;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))){
            StringBuilder currentPage = new StringBuilder();
            String line;
            int lineCount = 0;

            while ((line = br.readLine())!= null){
                currentPage.append(line).append("\n");
                lineCount++;

                if(lineCount==linesPerPage){
                    pages.add(currentPage.toString());
                    currentPage.setLength(0);
                    lineCount = 0;

                }
                if (currentPage.length() > 0) {
                    pages.add(currentPage.toString());
                }

            }
        }catch (IOException e) {
                pages.clear();
                pages.add("خطا در خواندن فایل: " + e.getMessage());
            }

            return pages;
        }
        public static int countLines(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) {
            return 0;
        }
        int totalLines =0;
        try(BufferedReader br = new BufferedReader(new FileReader(file))) {
            while (br.readLine()!= null){
                totalLines++;
            }
        }catch (IOException e ){
            System.err.println("خطا در محاسبه تعداد خطوط فایل: " + e.getMessage());

        }
        return totalLines;

    }
    public static void writeBookText(String filePath, String content){
        File file = new File(filePath);
        try(BufferedWriter br = new BufferedWriter(new FileWriter(filePath,false))) {
            br.write(content);
        }catch (IOException e ){
            System.err.println("خطا در نوشتن محتوا در فایل: " + e.getMessage());
        }

    }
    public static String readFullText(String filePath) {
        File file = new File(filePath);
        StringBuilder fullText = new StringBuilder();

        if (!file.exists()) {
            return "";
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                fullText.append(line).append("\n");
            }
        } catch (IOException e) {
            System.err.println("Error reading full text: " + e.getMessage());
            return "";
        }

        return fullText.toString();
    }



}

import main.java.library.model.Book;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileManager {
    public static final String BOOKS_TEXT_DIR = "data/books_text/";
    public static final String BOOK_LIST_CSV = "data/BookList.txt";

    public static List<Book> loadBooksFromCSV() {
        List<Book> books = new ArrayList<>();
        File file = new File(BOOK_LIST_CSV);
        if (!file.exists()) return books;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            boolean isFirstLine = true;
            int idCounter = 1;
            while ((line = br.readLine()) != null) {
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }
                String[] parts = line.split(",");
                if (parts.length >= 5) {
                    books.add(new Book(idCounter++, parts[0].trim(), parts[4].trim(), parts[1].trim(), parts[2].trim(), Integer.parseInt(parts[3].trim())));
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading books: " + e.getMessage());
        }
        return books;
    }

}
