public  class Book implements Comparable<Book> {

    private String bookID;
    private String title;
    private String author;
    private int year;
    private String genre;

    public Book(String bookID, String title, String author, int year, String genre) {
        this.bookID = bookID;
        this.title = title;
        this.author = author;
        this.year = year;
        this.genre = genre;
    }

    // Getters and setters
    public String getBookID() {
        return bookID;
    }

    public void setBookID(String bookID) {
        this.bookID = bookID;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    /* Used for sorting books by bookID in ascending order.
     */
    @Override
    public int compareTo(Book other) {
        return this.bookID.compareTo(other.bookID);
    }

    /**  format in log **/
    public String display() {
        return "Book ID: " + bookID + "\n"
                + "Title  : " + title + "\n"
                + "Author : " + author + "\n"
                + "Year   : " + year + "\n"
                + "Genre  : " + genre + "\n";
    }

    @Override
    public String toString() {
        // Keep toString concise; display() is more verbose
        return "[" + bookID + "] " + title + " by " + author + " (" + year + ", " + genre + ")";
    }
}