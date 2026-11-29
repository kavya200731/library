
import java.sql.*;
import java.util.Scanner;

// Abstract class
abstract class LibraryMember {
    int memberId;
    String memberName;
    String memberType;

    LibraryMember(int id, String name, String type) {
        memberId = id;
        memberName = name;
        memberType = type;
    }

    abstract int calculateBorrowLimit();
}

// Child class 1
class StudentMember extends LibraryMember {
    StudentMember(int id, String name) {
        super(id, name, "Student");
    }

    @Override
    int calculateBorrowLimit() {
        return 3;
    }
}

// Child class 2
class FacultyMember extends LibraryMember {
    FacultyMember(int id, String name) {
        super(id, name, "Faculty");
    }

    @Override
    int calculateBorrowLimit() {
        return 5;
    }
}

// Book class
class Book {
    int bookId;
    String bookName;
    String author;
    int availableCopies;

    Book(int id, String name, String author, int copies) {
        this.bookId = id;
        this.bookName = name;
        this.author = author;
        this.availableCopies = copies;
    }
}

// Library DAO class
class LibraryDAO {

    private final String url = "jdbc:mysql://localhost:3306/library_db";
    private final String user = "root";
    private final String password = "MySQL@123";

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    // Insert book
    void addBook(Book book) {
        String sql = "INSERT INTO books VALUES (?, ?, ?, ?)";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, book.bookId);
            ps.setString(2, book.bookName);
            ps.setString(3, book.author);
            ps.setInt(4, book.availableCopies);

            ps.executeUpdate();
            System.out.println("Book added successfully!");

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // Display all books
    void displayBooks() {
        String sql = "SELECT * FROM books";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\nID\tBook Name\tAuthor\tCopies");

            while (rs.next()) {
                System.out.println(
                    rs.getInt("bookId") + "\t" +
                    rs.getString("bookName") + "\t" +
                    rs.getString("author") + "\t" +
                    rs.getInt("availableCopies")
                );
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // Register member
    void registerMember(LibraryMember member) {
        String sql = "INSERT INTO members VALUES (?, ?, ?)";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, member.memberId);
            ps.setString(2, member.memberName);
            ps.setString(3, member.memberType);

            ps.executeUpdate();

            System.out.println("Member registered successfully!");
            System.out.println("Member Type: " + member.memberType);
            System.out.println("Borrow Limit: " +
                               member.calculateBorrowLimit());

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // Search book by ID
    void searchBook(int id) {
        String sql = "SELECT * FROM books WHERE bookId = ?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    System.out.println("Book ID: " +
                                       rs.getInt("bookId"));
                    System.out.println("Book Name: " +
                                       rs.getString("bookName"));
                    System.out.println("Author: " +
                                       rs.getString("author"));
                    System.out.println("Available Copies: " +
                                       rs.getInt("availableCopies"));
                } else {
                    System.out.println("Book not found!");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // Issue or return book
    void updateCopies(int id, int change) {
        String sql = "UPDATE books SET availableCopies = " +
                     "availableCopies + ? " +
                     "WHERE bookId = ? AND availableCopies + ? >= 0";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, change);
            ps.setInt(2, id);
            ps.setInt(3, change);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                if (change < 0) {
                    System.out.println("Book issued successfully!");
                } else {
                    System.out.println("Book returned successfully!");
                }
            } else {
                System.out.println(
                    "Book not found or insufficient available copies!"
                );
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // Display available books
    void displayAvailableBooks() {
        String sql = "SELECT * FROM books WHERE availableCopies > 0";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\nAvailable Books:");

            while (rs.next()) {
                System.out.println(
                    "ID: " + rs.getInt("bookId") +
                    " | Name: " + rs.getString("bookName") +
                    " | Author: " + rs.getString("author") +
                    " | Copies: " + rs.getInt("availableCopies")
                );
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}

// Main class
public class LibraryManagementSystem {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        LibraryDAO dao = new LibraryDAO();

        while (true) {

            System.out.println("\n===== LIBRARY MANAGEMENT SYSTEM =====");
            System.out.println("1. Add Book");
            System.out.println("2. Display All Books");
            System.out.println("3. Register Member");
            System.out.println("4. Search Book");
            System.out.println("5. Issue Book");
            System.out.println("6. Return Book");
            System.out.println("7. Display Available Books");
            System.out.println("8. Exit");

            System.out.print("Enter your choice: ");
            int choice = sc.nextInt();

            switch (choice) {

                case 1:
                    System.out.print("Enter Book ID: ");
                    int id = sc.nextInt();
                    sc.nextLine();

                    System.out.print("Enter Book Name: ");
                    String name = sc.nextLine();

                    System.out.print("Enter Author: ");
                    String author = sc.nextLine();

                    System.out.print("Enter Available Copies: ");
                    int copies = sc.nextInt();

                    dao.addBook(new Book(id, name, author, copies));
                    break;

                case 2:
                    dao.displayBooks();
                    break;

                case 3:
                    System.out.print("Enter Member ID: ");
                    int mid = sc.nextInt();
                    sc.nextLine();

                    System.out.print("Enter Member Name: ");
                    String mname = sc.nextLine();

                    System.out.print("Enter Member Type (Student/Faculty): ");
                    String type = sc.nextLine();

                    LibraryMember member;

                    if (type.equalsIgnoreCase("Student")) {
                        member = new StudentMember(mid, mname);
                    } else if (type.equalsIgnoreCase("Faculty")) {
                        member = new FacultyMember(mid, mname);
                    } else {
                        System.out.println("Invalid member type!");
                        break;
                    }

                    dao.registerMember(member);
                    break;

                case 4:
                    System.out.print("Enter Book ID: ");
                    int searchId = sc.nextInt();
                    dao.searchBook(searchId);
                    break;

                case 5:
                    System.out.print("Enter Book ID to issue: ");
                    int issueId = sc.nextInt();
                    dao.updateCopies(issueId, -1);
                    break;

                case 6:
                    System.out.print("Enter Book ID to return: ");
                    int returnId = sc.nextInt();
                    dao.updateCopies(returnId, 1);
                    break;

                case 7:
                    dao.displayAvailableBooks();
                    break;

                case 8:
                    System.out.println("Thank you for using Library System!");
                    sc.close();
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }
}
