// src/main/java/co/istad/lms/LibraryServiceImpl.java
package co.istad.lms;

import co.istad.lms.model.Book;
import co.istad.lms.model.BorrowRecord;
import co.istad.lms.model.Member;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class LibraryServiceImpl implements LibraryService {

    // In-memory data store (similar to what was LibraryDataStore)
    private final Map<String, Book> bookMap = new HashMap<>(); // Key: ISBN
    private final Map<String, Member> memberMap = new HashMap<>(); // Key: Member ID
    private final List<BorrowRecord> borrowRecords = new ArrayList<>(); // List of all borrow records

    public LibraryServiceImpl() {
        // --- Initialize with some dummy data ---
        // Books
        addBook(new Book("001", "Kolab pailin", "Nhok Them", 5));
        addBook(new Book("002", "Pka Sropon", "Nu Haj", 3));
        addBook(new Book("003", "The moon", "George Orwell", 2));
        addBook(new Book("004", "The Sky", "Suzanne Collins", 4));
        addBook(new Book("005", "Dummy Book 1", "Dummy Author", 1));
        addBook(new Book("006", "Dummy Book 2", "Dummy Author", 1));
        addBook(new Book("007", "Dummy Book 3", "Dummy Author", 1));
        addBook(new Book("008", "Dummy Book 4", "Dummy Author", 1));
        addBook(new Book("009", "Dummy Book 5", "Dummy Author", 1));
        addBook(new Book("010", "Dummy Book 6", "Dummy Author", 1));
        addBook(new Book("011", "Dummy Book 7", "Dummy Author", 1));
        addBook(new Book("012", "Dummy Book 8", "Dummy Author", 1));
        addBook(new Book("013", "Dummy Book 9", "Dummy Author", 1));
        addBook(new Book("014", "Dummy Book 10", "Dummy Author", 1));

        // Members
        addMember(new Member("admin", "Librarian Alice", "adminpass", true));
        addMember(new Member("mem001", "Ratanak", "memberpass", false));
        addMember(new Member("mem002", "Somrach", "memberpass", false));
        addMember(new Member("mem003", "Tolfary", "memberpass", false));
    }


    @Override
    public boolean addBook(Book book) {
        if (bookMap.containsKey(book.getId())) {
            System.err.println("Error: Book with ID '" + book.getId() + "' already exists.");
            return false;
        }
        bookMap.put(book.getId(), book);
        return true;
    }

    @Override
    public Optional<Book> getBookById(String id) {
        return Optional.ofNullable(bookMap.get(id));
    }

    @Override
    public boolean updateBook(Book updatedBook) {
        if (bookMap.containsKey(updatedBook.getId())) {
            bookMap.put(updatedBook.getId(), updatedBook); // Overwrites the old book object
            return true;
        }
        System.err.println("Error: Book with ID '" + updatedBook.getId() + "' not found for update.");
        return false;
    }

    @Override
    public boolean deleteBook(String id) {
        if (!bookMap.containsKey(id)) {
            System.err.println("Error: Book with ID '" + id + "' not found.");
            return false;
        }
        long borrowedCount = borrowRecords.stream()
                .filter(record -> record.getBookId().equals(id) && !record.isReturned())
                .count();
        if (borrowedCount > 0) {
            System.err.println("Error: Cannot delete book. " + borrowedCount + " copies are currently borrowed.");
            return false;
        }
        bookMap.remove(id);
        // Clean up historical records (optional, depending on requirements)
        borrowRecords.removeIf(record -> record.getBookId().equals(id));
        return true;
    }

    @Override
    public List<Book> getAllBooks() {
        return new ArrayList<>(bookMap.values());
    }

    @Override
    public List<Book> searchBooks(String query) {
        String lowerCaseQuery = query.toLowerCase();
        return bookMap.values().stream()
                .filter(book -> book.getTitle().toLowerCase().contains(lowerCaseQuery) ||
                        book.getAuthor().toLowerCase().contains(lowerCaseQuery) ||
                        book.getId().toLowerCase().contains(lowerCaseQuery))
                .collect(Collectors.toList());
    }

    @Override
    public boolean addMember(Member member) {
        if (memberMap.containsKey(member.getMemberId())) {
            System.err.println("Error: Member with ID '" + member.getMemberId() + "' already exists.");
            return false;
        }
        memberMap.put(member.getMemberId(), member);
        return true;
    }

    @Override
    public Optional<Member> getMemberById(String memberId) {
        return Optional.ofNullable(memberMap.get(memberId));
    }

    @Override
    public boolean updateMember(Member updatedMember) {
        if (memberMap.containsKey(updatedMember.getMemberId())) {
            memberMap.put(updatedMember.getMemberId(), updatedMember); // Overwrites the old member object
            return true;
        }
        System.err.println("Error: Member with ID '" + updatedMember.getMemberId() + "' not found for update.");
        return false;
    }

    @Override
    public boolean deleteMember(String memberId) {
        if (!memberMap.containsKey(memberId)) {
            System.err.println("Error: Member with ID '" + memberId + "' not found.");
            return false;
        }
        long unreturnedCount = borrowRecords.stream()
                .filter(record -> record.getMemberId().equals(memberId) && !record.isReturned())
                .count();
        if (unreturnedCount > 0) {
            System.err.println("Error: Cannot delete member. " + unreturnedCount + " books are currently unreturned by this member.");
            return false;
        }
        memberMap.remove(memberId);
        // Clean up historical records for this member (optional)
        borrowRecords.removeIf(record -> record.getMemberId().equals(memberId));
        return true;
    }

    @Override
    public List<Member> getAllMembers() {
        return new ArrayList<>(memberMap.values());
    }

    @Override
    public List<Member> searchMembers(String query) {
        String lowerCaseQuery = query.toLowerCase();
        return memberMap.values().stream()
                .filter(member -> member.getName().toLowerCase().contains(lowerCaseQuery) ||
                        member.getMemberId().toLowerCase().contains(lowerCaseQuery))
                .collect(Collectors.toList());
    }

    @Override
    public boolean issueBook(String memberId, String bookId) {
        Optional<Member> memberOpt = getMemberById(memberId);
        Optional<Book> bookOpt = getBookById(bookId);

        if (memberOpt.isEmpty()) {
            System.err.println("Error: Member with ID '" + memberId + "' not found.");
            return false;
        }
        if (bookOpt.isEmpty()) {
            System.err.println("Error: Book with ID '" + bookId + "' not found.");
            return false;
        }

        Book book = bookOpt.get();
        if (!book.borrowCopy()) { // Decrements available count within the Book object
            System.err.println("Error: No available copies of '" + book.getTitle() + "'.");
            return false;
        }

        BorrowRecord record = new BorrowRecord(memberId, bookId);
        borrowRecords.add(record);
        return true;
    }

    @Override
    public boolean returnBook(String memberId, String bookId) {
        Optional<Book> bookOpt = getBookById(bookId);
        if (bookOpt.isEmpty()) {
            System.err.println("Error: Book with ID '" + bookId + "' not found.");
            return false;
        }

        // Find an unreturned borrow record for this member and book
        Optional<BorrowRecord> recordToReturnOpt = borrowRecords.stream()
                .filter(r -> r.getMemberId().equals(memberId) &&
                        r.getBookId().equals(bookId) &&
                        !r.isReturned())
                .findFirst(); // Find just one instance to mark as returned

        if (recordToReturnOpt.isEmpty()) {
            System.err.println("Error: No active borrow record found for member '" + memberId + "' and book '" + bookId + "'.");
            return false;
        }

        BorrowRecord record = recordToReturnOpt.get();
        record.setReturnDate(LocalDate.now()); // Mark as returned
        bookOpt.get().returnCopy(); // Increment available count in the Book object
        return true;
    }

    @Override
    public List<BorrowRecord> getAllBorrowRecords() {
        return new ArrayList<>(borrowRecords);
    }

    @Override
    public List<BorrowRecord> getBorrowedBooksByMember(String memberId) {
        return borrowRecords.stream()
                .filter(record -> record.getMemberId().equals(memberId))
                .collect(Collectors.toList());
    }

    @Override
    public List<BorrowRecord> getCurrentlyBorrowedBooks() {
        return borrowRecords.stream()
                .filter(record -> !record.isReturned())
                .collect(Collectors.toList());
    }

    @Override
    public List<BorrowRecord> getOverdueBooks() {
        return borrowRecords.stream()
                .filter(BorrowRecord::isOverdue)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Member> authenticate(String id, String password) {
        Optional<Member> memberOpt = getMemberById(id);
        if (memberOpt.isPresent() && memberOpt.get().getPassword().equals(password)) {
            return memberOpt;
        }
        return Optional.empty();
    }
}