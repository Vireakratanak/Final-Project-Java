// src/main/java/co/istad/lms/model/BorrowRecord.java
package co.istad.lms.model;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public class BorrowRecord {
    private String recordId;
    private String memberId;
    private String bookId;
    private LocalDate borrowDate;
    private LocalDate dueDate; // Added due date for more complete system
    private LocalDate returnDate;

    // Constructor for when a book is borrowed
    public BorrowRecord(String memberId, String bookId) {
        if (memberId == null || memberId.trim().isEmpty() ||
                bookId == null || bookId.trim().isEmpty()) {
            throw new IllegalArgumentException("Member ID and Book ID cannot be null or empty for a borrow record.");
        }
        this.recordId = UUID.randomUUID().toString();
        this.memberId = memberId.trim();
        this.bookId = bookId.trim();
        this.borrowDate = LocalDate.now();
        this.dueDate = LocalDate.now().plusWeeks(2); // Default 2 weeks due period
        this.returnDate = null;
    }

    // --- Getters ---
    public String getRecordId() { return recordId; }
    public String getMemberId() { return memberId; }
    public String getBookId() { return bookId; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public boolean isReturned() { return returnDate != null; }
    public boolean isOverdue() {
        return !isReturned() && LocalDate.now().isAfter(dueDate);
    }

    // --- Setter for return date ---
    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    // --- Utility Methods ---
    @Override
    public String toString() {
        return "RecordID: " + recordId.substring(0, 8) +
                ", MemberID: " + memberId +
                ", ID: " + bookId +
                ", Borrowed: " + borrowDate +
                ", Due: " + dueDate +
                ", Returned: " + (returnDate != null ? returnDate : "N/A") +
                (isOverdue() ? " (OVERDUE)" : "");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BorrowRecord that = (BorrowRecord) o;
        return Objects.equals(recordId, that.recordId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(recordId);
    }
}