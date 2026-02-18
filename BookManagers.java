import java.util.ArrayList;    //  resizable list to store book objects
import java.util.Collections; //  utility methods for sorting collections
import java.util.List;         // Interface for working with ordered collections of objects


/*
 * This class manages all book-related operations in the system.
 * It stores books in memory and controls adding, searching, updating, and listing books.
 * Validation rules are enforced using the student registration ID.
 * Book IDs and publication years must follow specific constraints.
 * This class separates application logic from the GUI.
 */

public class BookManagers {

    
    private static final String REGISTRATION_ID = "336949";

    private final List<Book> bookList; //store all books
    private final String idPrefix;      // first 2 digits
    private final boolean allowAfter2000; // true if last digit is odd

    public BookManagers() {
        this.bookList = new ArrayList<>();

        if (REGISTRATION_ID.length() < 2) { //length check
            throw new IllegalStateException("Registration ID must have at least 2 digits.");
        }

        this.idPrefix = REGISTRATION_ID.substring(0, 2);

        char lastChar = REGISTRATION_ID.charAt(REGISTRATION_ID.length() - 1);
        if (!Character.isDigit(lastChar)) {
            throw new IllegalStateException("Registration ID must end with a digit.");
        }
        int lastDigit = lastChar - '0';
        this.allowAfter2000 = (lastDigit % 2 == 1); // odd → after 2000
    }

    
     /* Add a new book after validating: format, year rules, and duplicates id. */
    public void addBook(Book book) {
        validateBook(book);

        if (searchBookById(book.getBookID()) != null) {
            throw new IllegalArgumentException("Book ID already exists: " + book.getBookID());
        }

        bookList.add(book);
    }

    /**
     * Search a book by its ID.
     * @return Book if found, null otherwise.
     */
    public Book searchBookById(String bookID) {
        for (Book b : bookList) {
            if (b.getBookID().equals(bookID)) {
                return b;
            }
        }
        return null;
    }

    /* Update an existing book by its book ID.
     * Applies the same validation rules as adding.*/
    public void updateBook(String bookID, String newTitle, String newAuthor, int newYear, String newGenre) {
        Book existing = searchBookById(bookID);
        if (existing == null) {
            throw new IllegalArgumentException("Book with ID " + bookID + " not found.");
        }

        Book temp = new Book(bookID, newTitle, newAuthor, newYear, newGenre);
        validateBook(temp);

        existing.setTitle(newTitle);
        existing.setAuthor(newAuthor);
        existing.setYear(newYear);
        existing.setGenre(newGenre);
    }

    /**
     * Return a new list with all books sorted by bookID (ascending).
     */
    public List<Book> getAllBooksSorted() {
        List<Book> copy = new ArrayList<>(bookList);
        Collections.sort(copy);  // Uses Book.compareTo (by bookID)
        return copy;
    }

    // VALIDATION HELPERS 

    private void validateBook(Book book) {
        if (book.getBookID() == null || book.getBookID().isEmpty()) {
            throw new IllegalArgumentException("Book ID cannot be empty.");
        }

        if (!isValidBookId(book.getBookID())) {
            throw new IllegalArgumentException("Invalid Book ID format. "
                    + "Must start with '" + idPrefix + "' followed by 4 digits (e.g. "
                    + idPrefix + "0001).");
        }

        if (!isValidYear(book.getYear())) {
            if (allowAfter2000) {
                throw new IllegalArgumentException("Invalid year. Only books published AFTER 2000 are allowed.");
            } else {
                throw new IllegalArgumentException("Invalid year. Only books published BEFORE 2000 are allowed.");
            }
        }

        if (book.getTitle() == null || book.getTitle().isBlank()) {
            throw new IllegalArgumentException("Title cannot be empty.");
        }

        if (book.getAuthor() == null || book.getAuthor().isBlank()) {
            throw new IllegalArgumentException("Author cannot be empty.");
        }

        if (book.getGenre() == null || book.getGenre().isBlank()) {
            throw new IllegalArgumentException("Genre cannot be empty.");
        }
    }

    /**
     * Book ID rule:
     *  - Must start with the first 2 digits of registration ID
     *  - Then exactly 4 digits (total length = 6)
     */
    private boolean isValidBookId(String bookID) {
        if (bookID.length() != 6) return false;
        if (!bookID.startsWith(idPrefix)) return false;

        String lastFour = bookID.substring(2);
        for (char c : lastFour.toCharArray()) {
            if (!Character.isDigit(c)) {
                return false;
            }
        }

        return true;
    }

    /**
     * Year rule based on last digit of REGISTRATION_ID.
     */
    private boolean isValidYear(int year) {
        if (allowAfter2000) {
            return year > 2000;
        } else {
            return year < 2000;
        }
    }

    public String getRegInfoDescription() {
        StringBuilder sb = new StringBuilder();
        sb.append("Registration ID: ").append(REGISTRATION_ID).append("\n");
        sb.append("Required Book ID prefix: ").append(idPrefix).append("\n");
        sb.append("Year rule: ");
        if (allowAfter2000) {
            sb.append("only books published AFTER 2000 are allowed.\n");
        } else {
            sb.append("only books published BEFORE 2000 are allowed.\n");
        }
        return sb.toString();
    }
}