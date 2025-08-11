import java.util.List;
import java.util.Scanner;

public class LibrarySystem {
    private LibraryDAO libraryDAO;
    private Scanner scanner;
    
    public LibrarySystem() {
        this.libraryDAO = new LibraryDAO();
        this.scanner = new Scanner(System.in);
    }
    
    public void start() {
        System.out.println("📚 Welcome to Simple Library Management System");
        System.out.println("============================================");
        
        while (true) {
            showMenu();
            int choice = getChoice();
            
            switch (choice) {
                case 1: addBook(); break;
                case 2: viewAllBooks(); break;
                case 3: searchBooks(); break;
                case 4: addMember(); break;
                case 5: viewAllMembers(); break;
                case 6: borrowBook(); break;
                case 7: returnBook(); break;
                case 8: viewTransactions(); break;
                case 9: 
                    System.out.println("👋 Thank you for using Library Management System!");
                    DatabaseConnection.closeConnection();
                    System.exit(0);
                    break;
                default:
                    System.out.println("❌ Invalid choice. Please try again.");
            }
        }
    }
    
    private void showMenu() {
        System.out.println("\n📋 MENU:");
        System.out.println("1. Add Book");
        System.out.println("2. View All Books");
        System.out.println("3. Search Books");
        System.out.println("4. Add Member");
        System.out.println("5. View All Members");
        System.out.println("6. Borrow Book");
        System.out.println("7. Return Book");
        System.out.println("8. View Transactions");
        System.out.println("9. Exit");
        System.out.print("Enter your choice (1-9): ");
    }
    
    private int getChoice() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
    
    private void addBook() {
        System.out.println("\n📖 Add New Book");
        System.out.print("Enter title: ");
        String title = scanner.nextLine();
        
        System.out.print("Enter author: ");
        String author = scanner.nextLine();
        
        System.out.print("Enter ISBN: ");
        String isbn = scanner.nextLine();
        
        System.out.print("Enter category: ");
        String category = scanner.nextLine();
        
        Book book = new Book(title, author, isbn, category);
        
        if (libraryDAO.addBook(book)) {
            System.out.println("✅ Book added successfully!");
        } else {
            System.out.println("❌ Failed to add book.");
        }
    }
    
    private void viewAllBooks() {
        System.out.println("\n📚 All Books");
        List<Book> books = libraryDAO.getAllBooks();
        
        if (books.isEmpty()) {
            System.out.println("No books available.");
            return;
        }
        
        System.out.printf("%-5s %-30s %-25s %-20s %-15s %-10s%n", 
                "ID", "Title", "Author", "ISBN", "Category", "Available");
        System.out.println("-".repeat(110));
        
        for (Book book : books) {
            System.out.printf("%-5d %-30s %-25s %-20s %-15s %-10s%n",
                    book.getId(), 
                    truncate(book.getTitle(), 30),
                    truncate(book.getAuthor(), 25),
                    book.getIsbn(),
                    truncate(book.getCategory(), 15),
                    book.isAvailable() ? "Yes" : "No");
        }
    }
    
    private void searchBooks() {
        System.out.println("\n🔍 Search Books");
        System.out.print("Enter search term (title or author): ");
        String searchTerm = scanner.nextLine();
        
        List<Book> books = libraryDAO.searchBooks(searchTerm);
        
        if (books.isEmpty()) {
            System.out.println("No books found matching your search.");
            return;
        }
        
        System.out.printf("%-5s %-30s %-25s %-20s %-15s %-10s%n", 
                "ID", "Title", "Author", "ISBN", "Category", "Available");
        System.out.println("-".repeat(110));
        
        for (Book book : books) {
            System.out.printf("%-5d %-30s %-25s %-20s %-15s %-10s%n",
                    book.getId(), 
                    truncate(book.getTitle(), 30),
                    truncate(book.getAuthor(), 25),
                    book.getIsbn(),
                    truncate(book.getCategory(), 15),
                    book.isAvailable() ? "Yes" : "No");
        }
    }
    
    private void addMember() {
        System.out.println("\n👤 Add New Member");
        System.out.print("Enter name: ");
        String name = scanner.nextLine();
        
        System.out.print("Enter email: ");
        String email = scanner.nextLine();
        
        System.out.print("Enter phone: ");
        String phone = scanner.nextLine();
        
        System.out.print("Enter address: ");
        String address = scanner.nextLine();
        
        Member member = new Member(name, email, phone, address);
        
        if (libraryDAO.addMember(member)) {
            System.out.println("✅ Member added successfully!");
        } else {
            System.out.println("❌ Failed to add member. Email might already exist.");
        }
    }
    
    private void viewAllMembers() {
        System.out.println("\n👥 All Members");
        List<Member> members = libraryDAO.getAllMembers();
        
        if (members.isEmpty()) {
            System.out.println("No members registered.");
            return;
        }
        
        System.out.printf("%-5s %-25s %-30s %-15s %-20s%n", 
                "ID", "Name", "Email", "Phone", "Join Date");
        System.out.println("-".repeat(100));
        
        for (Member member : members) {
            System.out.printf("%-5d %-25s %-30s %-15s %-20s%n",
                    member.getId(),
                    truncate(member.getName(), 25),
                    truncate(member.getEmail(), 30),
                    member.getPhone(),
                    member.getJoinDate() != null ? 
                        member.getJoinDate().toLocalDate().toString() : "N/A");
        }
    }
    
    private void borrowBook() {
        System.out.println("\n📤 Borrow Book");
        viewAllBooks();
        
        System.out.print("Enter Member ID: ");
        int memberId = getChoice();
        
        System.out.print("Enter Book ID: ");
        int bookId = getChoice();
        
        if (libraryDAO.borrowBook(memberId, bookId)) {
            System.out.println("✅ Book borrowed successfully!");
        } else {
            System.out.println("❌ Failed to borrow book. Book might not be available or invalid IDs.");
        }
    }
    
    private void returnBook() {
        System.out.println("\n📥 Return Book");
        
        System.out.print("Enter Member ID: ");
        int memberId = getChoice();
        
        System.out.print("Enter Book ID: ");
        int bookId = getChoice();
        
        if (libraryDAO.returnBook(memberId, bookId)) {
            System.out.println("✅ Book returned successfully!");
        } else {
            System.out.println("❌ Failed to return book.");
        }
    }
    
    private void viewTransactions() {
        System.out.println("\n📋 All Transactions");
        List<Transaction> transactions = libraryDAO.getAllTransactions();
        
        if (transactions.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }
        
        System.out.printf("%-5s %-20s %-25s %-10s %-20s %-12s%n", 
                "ID", "Member", "Book", "Action", "Date", "Due Date");
        System.out.println("-".repeat(95));
        
        for (Transaction transaction : transactions) {
            System.out.printf("%-5d %-20s %-25s %-10s %-20s %-12s%n",
                    transaction.getId(),
                    truncate(transaction.getMemberName(), 20),
                    truncate(transaction.getBookTitle(), 25),
                    transaction.getAction(),
                    transaction.getTransactionDate() != null ? 
                        transaction.getTransactionDate().toLocalDate().toString() : "N/A",
                    transaction.getDueDate() != null ? 
                        transaction.getDueDate().toString() : "N/A");
        }
    }
    
    private String truncate(String str, int maxLength) {
        if (str == null) return "";
        return str.length() <= maxLength ? str : str.substring(0, maxLength - 3) + "...";
    }
    
    public static void main(String[] args) {
        LibrarySystem system = new LibrarySystem();
        system.start();
    }
}