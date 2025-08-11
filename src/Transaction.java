import java.time.LocalDate;
import java.time.LocalDateTime;

public class Transaction {
    private int id;
    private int memberId;
    private int bookId;
    private String action; // "BORROW" or "RETURN"
    private LocalDateTime transactionDate;
    private LocalDate dueDate;
    
    // Additional fields for display
    private String memberName;
    private String bookTitle;
    
    // Constructors
    public Transaction() {}
    
    public Transaction(int memberId, int bookId, String action) {
        this.memberId = memberId;
        this.bookId = bookId;
        this.action = action;
    }
    
    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getMemberId() { return memberId; }
    public void setMemberId(int memberId) { this.memberId = memberId; }
    
    public int getBookId() { return bookId; }
    public void setBookId(int bookId) { this.bookId = bookId; }
    
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    
    public LocalDateTime getTransactionDate() { return transactionDate; }
    public void setTransactionDate(LocalDateTime transactionDate) { this.transactionDate = transactionDate; }
    
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    
    public String getMemberName() { return memberName; }
    public void setMemberName(String memberName) { this.memberName = memberName; }
    
    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }
    
    @Override
    public String toString() {
        return String.format("Transaction{id=%d, member='%s', book='%s', action='%s', date=%s}",
                id, memberName, bookTitle, action, transactionDate);
    }
}