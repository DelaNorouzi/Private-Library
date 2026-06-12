package main.java.library.util;
import main.java.library.model.Book;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileManager {
    public static final String BOOKS_TEXT_DIR = "data/books_text";
    public static final String BOOK_LIST_CSV = "data/Book_List.txt";

    public static List<Book> loadBooksFromCSV() {
        File file = new File(BOOK_LIST_CSV);
        System.out.println("Looking for file at: " + file.getAbsolutePath());
        List<Book> books = new ArrayList<>();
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

        if (!file.isAbsolute() && !file.exists()) {
            file = new File(BOOKS_TEXT_DIR +"/"+ filePath);
        }

        if (!file.exists()) {
            pages.add("File not found: " + file.getAbsolutePath());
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

            if (page.length() > 0) {
                pages.add(page.toString());
            }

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
            while (br.readLine() != null) {
                count++;
            }
        } catch (IOException e) {
            System.out.println("Error counting lines: " + e.getMessage());
        }
        return count;
    }

    public static void writeBookText(String filePath, String content) throws IOException {
        File file = new File(BOOKS_TEXT_DIR,filePath);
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