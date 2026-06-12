package main.java.library.util;
import main.java.library.model.Book;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileManager {
    public static final String BOOKS_TEXT_DIR = "data/books_text/";
    public static final String BOOK_LIST_CSV = "data/BookList.txt";

    public static List<Book> loadBooksFromCSV() {
        List<Book> books = new ArrayList<>();
        File file = new File("books.csv");

        if (!file.exists()) {
            System.out.println("books.csv not found!");
            return books;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");

                if (parts.length == 6) {
                    int id = Integer.parseInt(parts[0].trim());
                    String title = parts[1].trim();
                    String path = parts[2].trim();
                    String author = parts[3].trim();
                    String publisher = parts[4].trim();
                    int year = Integer.parseInt(parts[5].trim());

                    books.add(new Book(id, title, path, author, publisher, year));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return books;
    }

    public static void saveBooksToCSV(List<Book> books) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(BOOK_LIST_CSV))) {
            bw.write("title,author,publisher,year,file");
            bw.newLine();
            for (Book b : books) {
                bw.write(b.getTitle() + "," + b.getAuthor() + "," + b.getPublisher() + ","
                        + b.getPublicationYear() + "," + b.getTextFilePath());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving books: " + e.getMessage());
        }
    }
    public static List<String> readBookPages(String filePath, int linesPerPage) {
        List<String> pages = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) {
            pages.add("File not found: " + filePath);
            return pages;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            StringBuilder page = new StringBuilder();
            String line;
            int count = 0;
            while ((line = br.readLine()) != null) {
                page.append(line).append("\n");
                count++;
                if (count == linesPerPage) {
                    pages.add(page.toString());
                    page = new StringBuilder();
                    count = 0;
                }
            }
            if (page.length() > 0) pages.add(page.toString());
        } catch (IOException e) {
            pages.add("Error reading file: " + e.getMessage());
        }
        return pages;
    }

    public static int countLines(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) return 0;
        int count = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            while (br.readLine() != null) count++;
        } catch (IOException e) {
            System.out.println("Error counting lines: " + e.getMessage());
        }
        return count;
    }

    public static void writeBookText(String filePath, String content) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
            bw.write(content);
        }
    }

    public static String readFullText(String filePath) {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append("\n");
            }
        } catch (IOException e) {
            return "";
        }
        return sb.toString();
    }


}