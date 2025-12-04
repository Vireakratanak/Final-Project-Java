// src/main/java/co/istad/lms/LibraryApp.java
package co.istad.lms;

import co.istad.lms.model.Book;
import co.istad.lms.model.BorrowRecord;
import co.istad.lms.model.Member;
import co.istad.lms.util.InputHandler;
import co.istad.lms.util.TableFormatter;

import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public class LibraryApp {

    private static final LibraryService libraryService = new LibraryServiceImpl();
    private static Member loggedInUser = null;

    public static void main(String[] args) {
        run();
    }

    public static void run() {
        while (true) {
            displayMainMenu();
            int choice = InputHandler.getInt("Enter your choice: ");

            switch (choice) {
                case 1: // Librarian Login
                    handleLogin(true);
                    break;
                case 2: // Member Login
                    handleLogin(false);
                    break;
                case 3: // Exit
                    System.out.println("Exiting Nano Banana Pro Library System. Goodbye!");
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void displayMainMenu() {
        System.out.println("\n--- Welcome to Private Library ---");
        System.out.println("1. Admin Login");
        System.out.println("2. Member Login");
        System.out.println("3. Exit");
    }

    private static void handleLogin(boolean isAdminLogin) {
        String idPrompt = isAdminLogin ? "Enter Admin ID: " : "Enter Member ID: ";
        String id = InputHandler.getNonEmptyString(idPrompt, "ID cannot be empty.");
        String password = InputHandler.getNonEmptyString("Enter Password: ", "Password cannot be empty.");

        Optional<Member> memberOpt = libraryService.authenticate(id, password);

        if (memberOpt.isPresent()) {
            Member member = memberOpt.get();
            if (member.isAdmin() == isAdminLogin) {
                loggedInUser = member;
                System.out.println("Login successful! Welcome, " + loggedInUser.getName() + ".");
                if (loggedInUser.isAdmin()) {
                    adminMenu();
                } else {
                    memberMenu();
                }
                loggedInUser = null; // Logout after menu exits
            } else {
                System.out.println("Login failed: Incorrect role for ID '" + id + "'.");
            }
        } else {
            System.out.println("Login failed: Invalid ID or password.");
        }
    }

    // --- Admin Menu ---
    private static void adminMenu() {
        while (loggedInUser != null && loggedInUser.isAdmin()) {
            System.out.println("\n--- Librarian Panel (" + loggedInUser.getName() + ") ---");
            System.out.println("1. Book Management");
            System.out.println("2. Member Management");
            System.out.println("3. Issue Book");
            System.out.println("4. Return Book");
            System.out.println("5. View All Borrowed Books");
            System.out.println("6. View Overdue Books"); // Added overdue view
            System.out.println("0. Logout");
            int choice = InputHandler.getInt("Enter your choice: ");

            switch (choice) {
                case 1: bookManagementMenu(); break;
                case 2: memberManagementMenu(); break;
                case 3: issueBook(); break;
                case 4: returnBook(); break;
                case 5: viewAllBorrowedBooks(); break;
                case 6: viewOverdueBooks(); break;
                case 0: System.out.println("Librarian " + loggedInUser.getName() + " logged out."); loggedInUser = null; break;
                default: System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    // --- Admin Book Management Sub-Menu ---
    private static void bookManagementMenu() {
        while (loggedInUser != null && loggedInUser.isAdmin()) {
            System.out.println("\n--- Book Management ---");
            System.out.println("1. Add New Book");
            System.out.println("2. Edit Book Details");
            System.out.println("3. Delete Book");
            System.out.println("4. View All Books (Paginated)");
            System.out.println("5. Search Books");
            System.out.println("0. Back to Admin Panel");
            int choice = InputHandler.getInt("Enter your choice: ");

            switch (choice) {
                case 1: addNewBook(); break;
                case 2: editBook(); break;
                case 3: deleteBook(); break;
                case 4: viewAllBooks(true); break; // Admin view all
                case 5: searchBooks(true); break; // Admin search
                case 0: return; // Exit this sub-menu
                default: System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void addNewBook() {
        System.out.println("\n--- Add New Book ---");
        String id = InputHandler.getNonEmptyString("Enter ID: ", "ID cannot be empty.");
        if (libraryService.getBookById(id).isPresent()) {
            System.out.println("Error: A book with this ID already exists.");
            return;
        }
        String title = InputHandler.getNonEmptyString("Enter Title: ", "Title cannot be empty.");
        String author = InputHandler.getNonEmptyString("Enter Author: ", "Author cannot be empty.");
        int totalCopies = InputHandler.getPositiveInt("Enter Total Copies: ");

        try {
            Book newBook = new Book(id, title, author, totalCopies);
            if (libraryService.addBook(newBook)) {
                System.out.println("Book '" + title + "' added successfully.");
            } else {
                System.out.println("Failed to add book. Check ID for duplicates.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Error adding book: " + e.getMessage());
        }
    }

    private static void editBook() {
        System.out.println("\n--- Edit Book Details ---");
        String id = InputHandler.getNonEmptyString("Enter ISBN of the book to edit: ", "ISBN cannot be empty.");
        Optional<Book> bookOpt = libraryService.getBookById(id);

        if (bookOpt.isPresent()) {
            Book book = bookOpt.get();
            System.out.println("Current Book Details: " + book);
            System.out.println("Enter new details (leave blank to keep current value):");

            String newTitle = InputHandler.getString("New Title [" + book.getTitle() + "]: ");
            if (!newTitle.isEmpty()) book.setTitle(newTitle);

            String newAuthor = InputHandler.getString("New Author [" + book.getAuthor() + "]: ");
            if (!newAuthor.isEmpty()) book.setAuthor(newAuthor);

            System.out.print("New Total Copies [" + book.getTotalCopies() + "]: ");
            String newTotalCopiesStr = InputHandler.getString(""); // Allow empty to skip
            if (!newTotalCopiesStr.isEmpty()) {
                try {
                    int newTotalCopies = Integer.parseInt(newTotalCopiesStr);
                    if (newTotalCopies < 0) {
                        System.out.println("Total copies cannot be negative. Value not updated.");
                    } else if (newTotalCopies < (book.getTotalCopies() - book.getAvailableCopies())) {
                        System.out.println("Error: Cannot set total copies less than currently borrowed copies (" + (book.getTotalCopies() - book.getAvailableCopies()) + "). Value not updated.");
                    } else {
                        book.setTotalCopies(newTotalCopies);
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Invalid number format for total copies. Value not updated.");
                }
            }
            if (libraryService.updateBook(book)) {
                System.out.println("Book details updated successfully.");
            } else {
                System.out.println("Failed to update book. (Should not happen if book exists).");
            }
        } else {
            System.out.println("Book with ID '" + id + "' not found.");
        }
    }

    private static void deleteBook() {
        System.out.println("\n--- Delete Book ---");
        String id = InputHandler.getNonEmptyString("Enter ID of the book to delete: ", "ID cannot be empty.");
        if (libraryService.deleteBook(id)) {
            System.out.println("Book with ID '" + id + "' deleted successfully.");
        } else {
            System.out.println("Failed to delete book. Check if it exists or if copies are borrowed.");
        }
    }

    private static void viewAllBooks(boolean isAdminView) {
        System.out.println("\n--- " + (isAdminView ? "All Books in Catalog" : "Available Books") + " ---");
        List<Book> books = isAdminView ? libraryService.getAllBooks() :
                libraryService.getAllBooks().stream()
                        .filter(b -> b.getAvailableCopies() > 0)
                        .collect(Collectors.toList());

        String[] headers = {"ID", "Title", "Author", "Total Copies", "Available"};
        List<Function<Book, String>> extractors = Arrays.asList(
                Book::getId,
                Book::getTitle,
                Book::getAuthor,
                b -> String.valueOf(b.getTotalCopies()),
                b -> String.valueOf(b.getAvailableCopies())
        );
        TableFormatter.printPaginatedTable("Books", books, headers, extractors);
    }

    private static void searchBooks(boolean isAdminSearch) {
        System.out.println("\n--- Search Books ---");
        String query = InputHandler.getNonEmptyString("Enter search query (Title, Author, or ID): ", "Search query cannot be empty.");
        List<Book> results = libraryService.searchBooks(query);

        if (!isAdminSearch) {
            results = results.stream()
                    .filter(b -> b.getAvailableCopies() > 0)
                    .collect(Collectors.toList());
        }

        if (results.isEmpty()) {
            System.out.println("No books found matching '" + query + "'.");
        } else {
            String[] headers = {"ID", "Title", "Author", "Total Copies", "Available"};
            List<Function<Book, String>> extractors = Arrays.asList(
                    Book::getId,
                    Book::getTitle,
                    Book::getAuthor,
                    b -> String.valueOf(b.getTotalCopies()),
                    b -> String.valueOf(b.getAvailableCopies())
            );
            TableFormatter.printPaginatedTable("Search Results for '" + query + "'", results, headers, extractors);
        }
    }


    // --- Admin Member Management Sub-Menu ---
    private static void memberManagementMenu() {
        while (loggedInUser != null && loggedInUser.isAdmin()) {
            System.out.println("\n--- Member Management ---");
            System.out.println("1. Add New Member");
            System.out.println("2. Edit Member Details");
            System.out.println("3. Delete Member");
            System.out.println("4. View All Members (Paginated)");
            System.out.println("5. Search Members");
            System.out.println("0. Back to Admin Panel");
            int choice = InputHandler.getInt("Enter your choice: ");

            switch (choice) {
                case 1: addNewMember(); break;
                case 2: editMember(); break;
                case 3: deleteMember(); break;
                case 4: viewAllMembers(); break;
                case 5: searchMembers(); break;
                case 0: return;
                default: System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void addNewMember() {
        System.out.println("\n--- Add New Member ---");
        String memberId = InputHandler.getNonEmptyString("Enter Member ID: ", "Member ID cannot be empty.");
        if (libraryService.getMemberById(memberId).isPresent()) {
            System.out.println("Error: A member with this ID already exists.");
            return;
        }
        String name = InputHandler.getNonEmptyString("Enter Member Name: ", "Member name cannot be empty.");
        String password = InputHandler.getNonEmptyString("Enter Password for Member: ", "Password cannot be empty.");
        boolean isAdmin = InputHandler.getBoolean("Is this member an Admin?");

        try {
            Member newMember = new Member(memberId, name, password, isAdmin);
            if (libraryService.addMember(newMember)) {
                System.out.println("Member '" + name + "' added successfully.");
            } else {
                System.out.println("Failed to add member. Member ID might be duplicate.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Error adding member: " + e.getMessage());
        }
    }

    private static void editMember() {
        System.out.println("\n--- Edit Member Details ---");
        String memberId = InputHandler.getNonEmptyString("Enter ID of the member to edit: ", "Member ID cannot be empty.");
        Optional<Member> memberOpt = libraryService.getMemberById(memberId);

        if (memberOpt.isPresent()) {
            Member member = memberOpt.get();
            System.out.println("Current Member Details: " + member);
            System.out.println("Enter new details (leave blank to keep current value):");

            String newName = InputHandler.getString("New Name [" + member.getName() + "]: ");
            if (!newName.isEmpty()) member.setName(newName);

            String newPassword = InputHandler.getString("New Password (leave blank to keep current): ");
            if (!newPassword.isEmpty()) member.setPassword(newPassword); // In real app, hash this!

            boolean newIsAdmin = InputHandler.getBoolean("Is this member an Admin? (Current: " + (member.isAdmin() ? "Yes" : "No") + ")");
            member.setAdmin(newIsAdmin);

            if (libraryService.updateMember(member)) {
                System.out.println("Member details updated successfully.");
            } else {
                System.out.println("Failed to update member.");
            }
        } else {
            System.out.println("Member with ID '" + memberId + "' not found.");
        }
    }

    private static void deleteMember() {
        System.out.println("\n--- Delete Member ---");
        String memberId = InputHandler.getNonEmptyString("Enter ID of the member to delete: ", "Member ID cannot be empty.");
        if (libraryService.deleteMember(memberId)) {
            System.out.println("Member with ID '" + memberId + "' deleted successfully.");
        } else {
            System.out.println("Failed to delete member. Check if they exist or have unreturned books.");
        }
    }

    private static void viewAllMembers() {
        System.out.println("\n--- All Registered Members ---");
        List<Member> members = libraryService.getAllMembers();
        String[] headers = {"ID", "Name", "Is Admin"};
        List<Function<Member, String>> extractors = Arrays.asList(
                Member::getMemberId,
                Member::getName,
                m -> m.isAdmin() ? "Yes" : "No"
        );
        TableFormatter.printPaginatedTable("Members", members, headers, extractors);
    }

    private static void searchMembers() {
        System.out.println("\n--- Search Members ---");
        String query = InputHandler.getNonEmptyString("Enter search query (ID or Name): ", "Search query cannot be empty.");
        List<Member> results = libraryService.searchMembers(query);

        if (results.isEmpty()) {
            System.out.println("No members found matching '" + query + "'.");
        } else {
            String[] headers = {"ID", "Name", "Is Admin"};
            List<Function<Member, String>> extractors = Arrays.asList(
                    Member::getMemberId,
                    Member::getName,
                    m -> m.isAdmin() ? "Yes" : "No"
            );
            TableFormatter.printPaginatedTable("Search Results for '" + query + "'", results, headers, extractors);
        }
    }

    // --- Admin/Librarian Borrow/Return Specific Actions ---
    private static void issueBook() {
        System.out.println("\n--- Issue Book ---");
        String memberId = InputHandler.getNonEmptyString("Enter Member ID: ", "Member ID cannot be empty.");
        String bookId = InputHandler.getNonEmptyString("Enter Book ID: ", "Book ID cannot be empty.");

        if (libraryService.issueBook(memberId, bookId)) {
            System.out.println("Book issued successfully!");
        } else {
            System.out.println("Failed to issue book. Check messages above for details.");
        }
    }

    private static void returnBook() {
        System.out.println("\n--- Return Book ---");
        String memberId = InputHandler.getNonEmptyString("Enter Member ID: ", "Member ID cannot be empty.");
        String bookIsbn = InputHandler.getNonEmptyString("Enter Book ID: ", "Book ID cannot be empty.");

        if (libraryService.returnBook(memberId, bookIsbn)) {
            System.out.println("Book returned successfully!");
        } else {
            System.out.println("Failed to return book. Check messages above for details.");
        }
    }

    private static void viewAllBorrowedBooks() {
        System.out.println("\n--- All Borrow Records (Current & Historical) ---");
        List<BorrowRecord> records = libraryService.getAllBorrowRecords();
        printBorrowRecordsTable("All Borrow Records", records);
    }

    private static void viewOverdueBooks() {
        System.out.println("\n--- Overdue Books ---");
        List<BorrowRecord> overdueRecords = libraryService.getOverdueBooks();
        printBorrowRecordsTable("Overdue Books", overdueRecords);
    }


    // --- Member Menu ---
    private static void memberMenu() {
        while (loggedInUser != null && !loggedInUser.isAdmin()) {
            System.out.println("\n--- Member Panel (" + loggedInUser.getName() + ") ---");
            System.out.println("1. Search Books");
            System.out.println("2. View My Borrowed Books");
            System.out.println("3. Check Available Books (Paginated)");
            System.out.println("0. Logout");
            int choice = InputHandler.getInt("Enter your choice: ");

            switch (choice) {
                case 1: searchBooks(false); break; // Member search (only available)
                case 2: viewMyBorrowedBooks(); break;
                case 3: viewAllBooks(false); break; // Member view available books
                case 0: System.out.println("Member " + loggedInUser.getName() + " logged out."); loggedInUser = null; break;
                default: System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void viewMyBorrowedBooks() {
        System.out.println("\n--- Books Currently Borrowed by " + loggedInUser.getName() + " ---");
        List<BorrowRecord> records = libraryService.getBorrowedBooksByMember(loggedInUser.getMemberId());
        // Filter for unreturned books to show current borrows
        List<BorrowRecord> currentBorrows = records.stream()
                .filter(r -> !r.isReturned())
                .collect(Collectors.toList());
        printBorrowRecordsTable("My Borrowed Books", currentBorrows);
    }

    // --- Helper to print borrow records consistently ---
    private static void printBorrowRecordsTable(String title, List<BorrowRecord> records) {
        String[] headers = {"Record ID", "Member ID", "Book ISBN", "Title", "Borrowed Date", "Due Date", "Return Date", "Status"};
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        List<Function<BorrowRecord, String>> extractors = Arrays.asList(
                r -> r.getRecordId().substring(0, 8),
                BorrowRecord::getMemberId,
                BorrowRecord::getBookId,
                r -> libraryService.getBookById(r.getBookId()).map(Book::getTitle).orElse("N/A"),
                r -> r.getBorrowDate().format(dateFormatter),
                r -> r.getDueDate().format(dateFormatter),
                r -> r.isReturned() ? r.getReturnDate().format(dateFormatter) : "---",
                r -> r.isOverdue() ? "OVERDUE" : (r.isReturned() ? "Returned" : "Active")
        );
        TableFormatter.printPaginatedTable(title, records, headers, extractors);
    }
}