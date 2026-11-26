
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.HashSet;
import java.util.Map;

public class Library extends LibraryOperations {

    private ArrayList<Book> books = new ArrayList<>();
    private ArrayList<LibraryMember> members = new ArrayList<>();

    private HashMap<Integer, Book> bookMap = new HashMap<>();

    private LinkedHashMap<Integer, IssueRecord> issueRecords =
            new LinkedHashMap<>();

    private HashSet<Integer> issuedBookIds = new HashSet<>();

    private int nextMemberId = 1001;
    private int nextIssueId = 1;

    // Add Book
    @Override
    public void addBook(Book book) {
        if (bookMap.containsKey(book.getBookId())) {
            System.out.println("Book ID already exists!");
            return;
        }

        books.add(book);
        bookMap.put(book.getBookId(), book);

        System.out.println("Book Added Successfully!");
    }

    // Display All Books
    @Override
    public void displayBooks() {
        if (books.isEmpty()) {
            System.out.println("No books available.");
            return;
        }

        System.out.println("\n===== ALL BOOKS =====");

        for (Book book : books) {
            book.displayBookDetails();

            if (book.getAvailableCopies() == 0) {
                System.out.println("Status: Currently Unavailable");
            }

            System.out.println("----------------------");
        }

        System.out.println("Total Books Registered: " + books.size());
    }

    // Search Book
    public void searchBook(int bookId) {
        Book book = bookMap.get(bookId);

        if (book == null) {
            System.out.println("Book not found!");
        } else {
            book.displayBookDetails();
        }
    }

    // Register Student
    public void registerStudent(String name, String contact,
                                String department, int year) {
        Student student = new Student(
                nextMemberId, name, contact, department, year);

        members.add(student);

        System.out.println("Student Registered Successfully!");
        System.out.println("Generated Member ID: " + nextMemberId);

        nextMemberId++;
    }

    // Register Faculty
    public void registerFaculty(String name, String contact,
                                String department, String designation) {
        Faculty faculty = new Faculty(
                nextMemberId, name, contact, department, designation);

        members.add(faculty);

        System.out.println("Faculty Registered Successfully!");
        System.out.println("Generated Member ID: " + nextMemberId);

        nextMemberId++;
    }

    // Display All Members
    public void displayMembers() {
        if (members.isEmpty()) {
            System.out.println("No members registered.");
            return;
        }

        for (LibraryMember member : members) {
            member.displayMemberDetails();
        }
    }

    // Search Member
    public LibraryMember searchMember(int memberId) {
        for (LibraryMember member : members) {
            if (member.getMemberId() == memberId) {
                return member;
            }
        }

        return null;
    }

    // Issue Book
    @Override
    public void issueBook(int bookId, int memberId) {
        LibraryMember member = searchMember(memberId);
        Book book = bookMap.get(bookId);

        if (member == null) {
            System.out.println("Member does not exist!");
            return;
        }

        if (book == null) {
            System.out.println("Book does not exist!");
            return;
        }

        if (book.getAvailableCopies() <= 0) {
            System.out.println("No copies available!");
            return;
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);

        IssueRecord record = new IssueRecord(
                nextIssueId, bookId, memberId);

        issueRecords.put(nextIssueId, record);
        issuedBookIds.add(bookId);

        nextIssueId++;

        System.out.println("Book Issued Successfully!");
        System.out.println("Member: " + member.getMemberName());
        System.out.println("Book: " + book.getBookName());
        System.out.println("Available Copies: "
                + book.getAvailableCopies());
    }

    // Return Book
    @Override
    public void returnBook(int bookId, int memberId) {
        Book book = bookMap.get(bookId);

        if (book == null) {
            System.out.println("Book does not exist!");
            return;
        }

        IssueRecord activeRecord = null;

        for (IssueRecord record : issueRecords.values()) {
            if (record.getBookId() == bookId
                    && record.getMemberId() == memberId
                    && record.isActive()) {

                activeRecord = record;
                break;
            }
        }

        if (activeRecord == null) {
            System.out.println("No active issue record found!");
            return;
        }

        activeRecord.markReturned();

        book.setAvailableCopies(book.getAvailableCopies() + 1);

        // Remove book ID only if no active issue remains
        boolean stillIssued = false;

        for (IssueRecord record : issueRecords.values()) {
            if (record.getBookId() == bookId && record.isActive()) {
                stillIssued = true;
                break;
            }
        }

        if (!stillIssued) {
            issuedBookIds.remove(bookId);
        }

        System.out.println("Book Returned Successfully!");
        System.out.println("Book: " + book.getBookName());
        System.out.println("Available Copies: "
                + book.getAvailableCopies());
    }

    // Display Issued Books
    public void displayIssuedBooks(boolean activeOnly) {
        if (issueRecords.isEmpty()) {
            System.out.println("No issue records available.");
            return;
        }

        System.out.println("\n===== ISSUE RECORDS =====");

        for (IssueRecord record : issueRecords.values()) {
            if (activeOnly && !record.isActive()) {
                continue;
            }

            Book book = bookMap.get(record.getBookId());

            System.out.println("Issue ID: " + record.getIssueId());
            System.out.println("Member ID: " + record.getMemberId());
            System.out.println("Book ID: " + record.getBookId());

            if (book != null) {
                System.out.println("Book Name: " + book.getBookName());
            }

            System.out.println("Status: " + record.getStatus());
            System.out.println("----------------------");
        }
    }

    // Library Statistics
    public void generateReport() {
        int activeIssues = 0;
        int totalCopies = 0;

        System.out.println("\n===== LIBRARY REPORT =====");

        for (IssueRecord record : issueRecords.values()) {
            if (record.isActive()) {
                activeIssues++;
            }
        }

        for (Book book : books) {
            totalCopies += book.getAvailableCopies();
        }

        System.out.println("Total Books Registered: " + books.size());
        System.out.println("Total Members: " + members.size());
        System.out.println("Active Issue Records: " + activeIssues);
        System.out.println("Total Available Copies: " + totalCopies);

        System.out.println("\nUnavailable Books:");

        boolean found = false;

        for (Book book : books) {
            if (book.getAvailableCopies() == 0) {
                System.out.println(book.getBookName()
                        + " (Book ID: " + book.getBookId() + ")");
                found = true;
            }
        }

        if (!found) {
            System.out.println("All books have available copies.");
        }

        System.out.println("Unique Currently Issued Book IDs: "
                + issuedBookIds.size());
    }
}
