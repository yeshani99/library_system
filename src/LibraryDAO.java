import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LibraryDAO {
    private Connection connection;
    
    public LibraryDAO() {
        this.connection = DatabaseConnection.getConnection();
    }
    
    // Book operations
    public boolean addBook(Book book) {
        String sql = "INSERT INTO books (title, author, isbn, category) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, book.getTitle());
            stmt.setString(2, book.getAuthor());
            stmt.setString(3, book.getIsbn());
            stmt.setString(4, book.getCategory());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error adding book: " + e.getMessage());
            return false;
        }
    }
    
    public List<Book> getAllBooks() {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM books ORDER BY title";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Book book = new Book();
                book.setId(rs.getInt("id"));
                book.setTitle(rs.getString("title"));
                book.setAuthor(rs.getString("author"));
                book.setIsbn(rs.getString("isbn"));
                book.setCategory(rs.getString("category"));
                book.setAvailable(rs.getBoolean("available"));
                
                Timestamp timestamp = rs.getTimestamp("created_at");
                if (timestamp != null) {
                    book.setCreatedAt(timestamp.toLocalDateTime());
                }
                
                books.add(book);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching books: " + e.getMessage());
        }
        
        return books;
    }
    
    public List<Book> searchBooks(String searchTerm) {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM books WHERE title LIKE ? OR author LIKE ? ORDER BY title";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            String pattern = "%" + searchTerm + "%";
            stmt.setString(1, pattern);
            stmt.setString(2, pattern);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Book book = new Book();
                    book.setId(rs.getInt("id"));
                    book.setTitle(rs.getString("title"));
                    book.setAuthor(rs.getString("author"));
                    book.setIsbn(rs.getString("isbn"));
                    book.setCategory(rs.getString("category"));
                    book.setAvailable(rs.getBoolean("available"));
                    books.add(book);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error searching books: " + e.getMessage());
        }
        
        return books;
    }
    
    // Member operations
    public boolean addMember(Member member) {
        String sql = "INSERT INTO members (name, email, phone, address) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, member.getName());
            stmt.setString(2, member.getEmail());
            stmt.setString(3, member.getPhone());
            stmt.setString(4, member.getAddress());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error adding member: " + e.getMessage());
            return false;
        }
    }
    
    public List<Member> getAllMembers() {
        List<Member> members = new ArrayList<>();
        String sql = "SELECT * FROM members ORDER BY name";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Member member = new Member();
                member.setId(rs.getInt("id"));
                member.setName(rs.getString("name"));
                member.setEmail(rs.getString("email"));
                member.setPhone(rs.getString("phone"));
                member.setAddress(rs.getString("address"));
                
                Timestamp timestamp = rs.getTimestamp("join_date");
                if (timestamp != null) {
                    member.setJoinDate(timestamp.toLocalDateTime());
                }
                
                members.add(member);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching members: " + e.getMessage());
        }
        
        return members;
    }
    
    // Transaction operations
    public boolean borrowBook(int memberId, int bookId) {
        String checkSql = "SELECT available FROM books WHERE id = ?";
        String borrowSql = "INSERT INTO transactions (member_id, book_id, action, due_date) VALUES (?, ?, 'BORROW', ?)";
        String updateSql = "UPDATE books SET available = FALSE WHERE id = ?";
        
        try {
            connection.setAutoCommit(false);
            
            // Check if book is available
            try (PreparedStatement checkStmt = connection.prepareStatement(checkSql)) {
                checkStmt.setInt(1, bookId);
                ResultSet rs = checkStmt.executeQuery();
                
                if (!rs.next() || !rs.getBoolean("available")) {
                    connection.rollback();
                    return false;
                }
            }
            
            // Create borrow transaction
            try (PreparedStatement borrowStmt = connection.prepareStatement(borrowSql)) {
                borrowStmt.setInt(1, memberId);
                borrowStmt.setInt(2, bookId);
                borrowStmt.setDate(3, Date.valueOf(LocalDate.now().plusDays(14))); // 14 days due date
                borrowStmt.executeUpdate();
            }
            
            // Update book availability
            try (PreparedStatement updateStmt = connection.prepareStatement(updateSql)) {
                updateStmt.setInt(1, bookId);
                updateStmt.executeUpdate();
            }
            
            connection.commit();
            return true;
            
        } catch (SQLException e) {
            try {
                connection.rollback();
            } catch (SQLException rollbackEx) {
                System.err.println("Error during rollback: " + rollbackEx.getMessage());
            }
            System.err.println("Error borrowing book: " + e.getMessage());
            return false;
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                System.err.println("Error resetting auto-commit: " + e.getMessage());
            }
        }
    }
    
    public boolean returnBook(int memberId, int bookId) {
        String returnSql = "INSERT INTO transactions (member_id, book_id, action) VALUES (?, ?, 'RETURN')";
        String updateSql = "UPDATE books SET available = TRUE WHERE id = ?";
        
        try {
            connection.setAutoCommit(false);
            
            // Create return transaction
            try (PreparedStatement returnStmt = connection.prepareStatement(returnSql)) {
                returnStmt.setInt(1, memberId);
                returnStmt.setInt(2, bookId);
                returnStmt.executeUpdate();
            }
            
            // Update book availability
            try (PreparedStatement updateStmt = connection.prepareStatement(updateSql)) {
                updateStmt.setInt(1, bookId);
                updateStmt.executeUpdate();
            }
            
            connection.commit();
            return true;
            
        } catch (SQLException e) {
            try {
                connection.rollback();
            } catch (SQLException rollbackEx) {
                System.err.println("Error during rollback: " + rollbackEx.getMessage());
            }
            System.err.println("Error returning book: " + e.getMessage());
            return false;
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                System.err.println("Error resetting auto-commit: " + e.getMessage());
            }
        }
    }
    
    public List<Transaction> getAllTransactions() {
        List<Transaction> transactions = new ArrayList<>();
        String sql = """
            SELECT t.id, t.member_id, t.book_id, t.action, t.transaction_date, t.due_date,
                   m.name as member_name, b.title as book_title
            FROM transactions t
            JOIN members m ON t.member_id = m.id
            JOIN books b ON t.book_id = b.id
            ORDER BY t.transaction_date DESC
            """;
        
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Transaction transaction = new Transaction();
                transaction.setId(rs.getInt("id"));
                transaction.setMemberId(rs.getInt("member_id"));
                transaction.setBookId(rs.getInt("book_id"));
                transaction.setAction(rs.getString("action"));
                transaction.setMemberName(rs.getString("member_name"));
                transaction.setBookTitle(rs.getString("book_title"));
                
                Timestamp timestamp = rs.getTimestamp("transaction_date");
                if (timestamp != null) {
                    transaction.setTransactionDate(timestamp.toLocalDateTime());
                }
                
                Date dueDate = rs.getDate("due_date");
                if (dueDate != null) {
                    transaction.setDueDate(dueDate.toLocalDate());
                }
                
                transactions.add(transaction);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching transactions: " + e.getMessage());
        }
        
        return transactions;
    }
}