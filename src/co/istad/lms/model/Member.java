// src/main/java/co/istad/lms/model/Member.java
package co.istad.lms.model;

import java.util.Objects;

public class Member {
    private String memberId;
    private String name;
    private String password;
    private boolean isAdmin;

    public Member(String memberId, String name, String password, boolean isAdmin) {
        if (memberId == null || memberId.trim().isEmpty() ||
                name == null || name.trim().isEmpty() ||
                password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Member details cannot be null or empty.");
        }
        this.memberId = memberId.trim();
        this.name = name.trim();
        this.password = password; // In a real app, hash this password!
        this.isAdmin = isAdmin;
    }

    // --- Getters ---
    public String getMemberId() { return memberId; }
    public String getName() { return name; }
    public String getPassword() { return password; }
    public boolean isAdmin() { return isAdmin; }

    // --- Setters (for editable fields) ---
    public void setName(String name) {
        if (name != null && !name.trim().isEmpty()) {
            this.name = name.trim();
        }
    }
    public void setPassword(String password) {
        if (password != null && !password.trim().isEmpty()) {
            this.password = password; // In a real app, hash this password!
        }
    }
    public void setAdmin(boolean admin) {
        isAdmin = admin;
    }
    // No setter for Member ID as it's a unique identifier

    // --- Utility Methods ---
    @Override
    public String toString() {
        return "ID: " + memberId + ", Name: '" + name + "', Admin: " + (isAdmin ? "Yes" : "No");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Member member = (Member) o;
        return Objects.equals(memberId, member.memberId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(memberId);
    }
}