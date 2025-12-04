// src/main/java/co/istad/lms/util/TableFormatter.java
package co.istad.lms.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

public class TableFormatter {

    private static final int DEFAULT_PAGE_SIZE = 5; // Default items per page

    // Method to print a list of objects as a paginated table
    public static <T> void printPaginatedTable(String title, List<T> items, String[] headers, List<Function<T, String>> extractors) {
        if (items == null || items.isEmpty()) {
            System.out.println("\n--- " + title + " ---");
            System.out.println("No items to display.");
            return;
        }

        int pageSize = DEFAULT_PAGE_SIZE;
        int totalPages = (int) Math.ceil((double) items.size() / pageSize);
        int currentPage = 1;

        while (true) {
            System.out.println("\n--- " + title + " --- (Page " + currentPage + "/" + totalPages + ")");

            int startIndex = (currentPage - 1) * pageSize;
            int endIndex = Math.min(startIndex + pageSize, items.size());
            List<T> currentPageItems = items.subList(startIndex, endIndex);

            printTable(headers, currentPageItems, extractors);

            if (totalPages == 1) {
                System.out.println("\nPress Enter to continue...");
                InputHandler.getString(""); // Wait for user
                break;
            }

            System.out.println("\nNavigation: (P)revious | (N)ext | (Any other key to exit) | (E)xit");
            String choice = InputHandler.getString("Enter your choice: ").toLowerCase();

            if (choice.equals("n")) {
                if (currentPage < totalPages) {
                    currentPage++;
                } else {
                    System.out.println("You are on the last page.");
                }
            } else if (choice.equals("p")) {
                if (currentPage > 1) {
                    currentPage--;
                } else {
                    System.out.println("You are on the first page.");
                }
            } else if (choice.equals("e")) {
                break;
            } else {
                break; // Exit pagination
            }
        }
    }


    // Generic method to print a table from a list of objects
    public static <T> void printTable(String[] headers, List<T> items, List<Function<T, String>> extractors) {
        if (items == null || items.isEmpty()) {
            System.out.println("No items to display.");
            return;
        }

        // Calculate column widths
        List<Integer> columnWidths = new ArrayList<>();
        for (String header : headers) {
            columnWidths.add(header.length());
        }

        for (T item : items) {
            for (int i = 0; i < extractors.size(); i++) {
                String data = extractors.get(i).apply(item);
                if (data != null && data.length() > columnWidths.get(i)) {
                    columnWidths.set(i, data.length());
                }
            }
        }

        // Add padding to widths and ensure minimum width
        for (int i = 0; i < columnWidths.size(); i++) {
            columnWidths.set(i, Math.max(columnWidths.get(i), headers[i].length()) + 2); // At least header width + padding
        }

        // Print header
        printSeparator(columnWidths);
        for (int i = 0; i < headers.length; i++) {
            System.out.printf("| %-" + (columnWidths.get(i) - 2) + "s", headers[i]);
        }
        System.out.println("|");
        printSeparator(columnWidths);

        // Print data rows
        for (T item : items) {
            for (int i = 0; i < extractors.size(); i++) {
                String data = extractors.get(i).apply(item);
                System.out.printf("| %-" + (columnWidths.get(i) - 2) + "s", data);
            }
            System.out.println("|");
        }
        printSeparator(columnWidths);
    }

    private static void printSeparator(List<Integer> columnWidths) {
        for (int width : columnWidths) {
            System.out.print("+" + "-".repeat(width -1)); // -1 for the | on the left
        }
        System.out.println("+");
    }
}