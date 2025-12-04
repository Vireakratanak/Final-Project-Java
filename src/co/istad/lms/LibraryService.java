// src/main/java/co/istad/lms/LibraryService.java
package co.istad.lms;

import co.istad.lms.model.Book;
import co.istad.lms.model.BorrowRecord;
import co.istad.lms.model.Member;

import java.util.List;
import java.util.Optional;

public interface LibraryService {

    // --- Book Management ---
    boolean addBook(Book book);
    Optional<Book> getBookById(String id);
    boolean updateBook(Book updatedBook); // Updates existing book properties
    boolean deleteBook(String id);
    List<Book> getAllBooks();
    List<Book> searchBooks(String query);

    // --- Member Management ---
    boolean addMember(Member member);
    Optional<Member> getMemberById(String memberId);
    boolean updateMember(Member updatedMember); // Updates existing member properties
    boolean deleteMember(String memberId);
    List<Member> getAllMembers();
    List<Member> searchMembers(String query);

    // --- Borrow & Return Management ---
    boolean issueBook(String memberId, String bookIsbn);
    boolean returnBook(String memberId, String bookIsbn);
    List<BorrowRecord> getAllBorrowRecords(); // All historical and current
    List<BorrowRecord> getBorrowedBooksByMember(String memberId); // For a specific member
    List<BorrowRecord> getCurrentlyBorrowedBooks(); // All unreturned books
    List<BorrowRecord> getOverdueBooks(); // All unreturned books past due date

    // --- Authentication ---
    Optional<Member> authenticate(String id, String password);
}