import javax.swing.*;                    // building the GUI
import javax.swing.border.EmptyBorder;   // Adds padding around Swing components
import javax.swing.border.LineBorder;    // Draws simple borders around panels and buttons
import java.awt.*;                       // Provides layouts, colors, fonts, and graphics utilities
import java.util.List;                   // Used to store and manage collections of Book objects


public class Main extends JFrame {

    private final BookManagers bookManager = new BookManagers();

    // Input fields
    private JTextField txtBookID, txtTitle, txtAuthor, txtYear, txtGenre;

    // Logs
    private JTextArea activityLog;
    private JTextArea errorLog;

    // Displays
    private JLabel selectedBookLabel;
    private JList<String> allBooksList;
    private DefaultListModel<String> allBooksModel;

    //  COLOR PALETTE 
    private static final Color MAROON = new Color(128, 0, 32);
    private static final Color BEIGE = new Color(245, 240, 230);
    private static final Color WHITE = Color.WHITE;
    private static final Color ERROR_RED = new Color(170, 50, 50);

    public Main() {
        super("AllBooks Library Manager");
        initUI();
        logActivity("Application started.");
        logActivity(bookManager.getRegInfoDescription());
    }

    //  UI SETUP (initilization)

    private void initUI() {
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        getContentPane().setBackground(BEIGE);
        ((JComponent) getContentPane()).setBorder(new EmptyBorder(10,10,10,10));

        add(createInputPanel(), BorderLayout.NORTH);
        add(createCenterPanel(), BorderLayout.CENTER);
        add(createButtonPanel(), BorderLayout.SOUTH);
        add(createLogPanel(), BorderLayout.EAST);
    }

    //  PANELS CREATION

    //book details input panel

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 5, 10, 5));
        panel.setBackground(WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
                new LineBorder(MAROON, 2),
                "Book Details"
        ));

        txtBookID = styledField();
        txtTitle = styledField();
        txtAuthor = styledField();
        txtYear = styledField();
        txtGenre = styledField();
        

        panel.add(styledLabel("Book ID"));
        panel.add(styledLabel("Title"));
        panel.add(styledLabel("Author"));
        panel.add(styledLabel("Year"));
        panel.add(styledLabel("Genre"));
        

        panel.add(txtBookID);
        panel.add(txtTitle);
        panel.add(txtAuthor);
        panel.add(txtYear);
        panel.add(txtGenre);
        

        return panel;
    }

    private JPanel createCenterPanel() {
        JPanel center = new JPanel(new GridLayout(1, 2, 10, 10));
        center.setBackground(BEIGE);

        // Selected book display
        selectedBookLabel = new JLabel("No book selected", SwingConstants.CENTER);
        selectedBookLabel.setOpaque(true);
        selectedBookLabel.setBackground(WHITE);
        selectedBookLabel.setBorder(new LineBorder(MAROON, 2));
        selectedBookLabel.setFont(selectedBookLabel.getFont().deriveFont(Font.BOLD, 14f));

        // All books list
        allBooksModel = new DefaultListModel<>();
        allBooksList = new JList<>(allBooksModel);
        allBooksList.setBackground(WHITE);

        JScrollPane listScroll = new JScrollPane(allBooksList);
        listScroll.setBorder(BorderFactory.createTitledBorder(
                new LineBorder(MAROON, 2),
                "All Books"
        ));

        center.add(selectedBookLabel);
        center.add(listScroll);

        return center;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        panel.setBackground(BEIGE);

        JButton btnAdd = styledButton("Add");
        JButton btnSearch = styledButton("Search");
        JButton btnUpdate = styledButton("Update");
        JButton btnDisplay = styledButton("Display All");
        

        btnAdd.addActionListener(e -> addBook());
        btnSearch.addActionListener(e -> searchBook());
        btnUpdate.addActionListener(e -> updateBook());
        btnDisplay.addActionListener(e -> displayAll());


        panel.add(btnAdd);
        panel.add(btnSearch);
        panel.add(btnUpdate);
        panel.add(btnDisplay);


        return panel;
    }

    private JPanel createLogPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 5, 5));
        panel.setBackground(BEIGE);

//activity log; stores successful operations
        activityLog = new JTextArea();
        activityLog.setEditable(false);
        activityLog.setBackground(WHITE);

        //error log : probs / invalid actions
        errorLog = new JTextArea();
        errorLog.setEditable(false);
        errorLog.setBackground(WHITE);
        errorLog.setForeground(ERROR_RED);

        panel.add(wrapLog("Activity Log", activityLog));
        panel.add(wrapLog("Error Log", errorLog));

        return panel;
    }

    private JScrollPane wrapLog(String title, JTextArea area) {
        JScrollPane sp = new JScrollPane(area);
        sp.setBorder(BorderFactory.createTitledBorder(
                new LineBorder(MAROON, 2),
                title
        ));
        return sp;
    }

    //  LOGIC 

    private void addBook() {
        try {
            Book book = readBook();
            bookManager.addBook(book);
            logActivity("Book added:\n" + book.display());
            updateSelected(book);
        } catch (Exception e) {
            logError(e.getMessage());
        }
    }

    private void searchBook() {
        Book book = bookManager.searchBookById(txtBookID.getText().trim());
        if (book == null) {
            logError("Book not found.");
        } else {
            fillFields(book);
            updateSelected(book);
            logActivity("Book found:\n" + book.display());
        }
    }

    private void updateBook() {
        try {
            bookManager.updateBook(
                    txtBookID.getText().trim(),
                    txtTitle.getText().trim(),
                    txtAuthor.getText().trim(),
                    Integer.parseInt(txtYear.getText().trim()),
                    txtGenre.getText().trim()
            );
            Book book = bookManager.searchBookById(txtBookID.getText().trim());
            updateSelected(book);
            logActivity("Book updated successfully.");
        } catch (Exception e) {
            logError(e.getMessage());
        }
    }

    private void displayAll() {
        allBooksModel.clear();
        List<Book> books = bookManager.getAllBooksSorted();
        for (Book b : books) {
            allBooksModel.addElement(b.toString());
        }
        logActivity("Displayed all books.");
    }

    //  HELPERS 

    private Book readBook() {
        return new Book(
                txtBookID.getText().trim(),
                txtTitle.getText().trim(),
                txtAuthor.getText().trim(),
                Integer.parseInt(txtYear.getText().trim()),
                txtGenre.getText().trim()
        );
    }

    private void fillFields(Book b) {
        txtTitle.setText(b.getTitle());
        txtAuthor.setText(b.getAuthor());
        txtYear.setText(String.valueOf(b.getYear()));
        txtGenre.setText(b.getGenre());
    }

    private void updateSelected(Book b) {
        selectedBookLabel.setText(
                "<html><div style='padding:10px;'>"
                        + "<h2 style='color:#800020;'>" + b.getTitle() + "</h2>"
                        + "<p><b>ID:</b> " + b.getBookID() + "</p>"
                        + "<p><b>Author:</b> " + b.getAuthor() + "</p>"
                        + "<p><b>Year:</b> " + b.getYear() + "</p>"
                        + "<p><b>Genre:</b> " + b.getGenre() + "</p>"
                        + "</div></html>"
        );
    }

    private void logActivity(String msg) {
        activityLog.append(msg + "\n");
    }

    private void logError(String msg) {
        errorLog.append("ERROR: " + msg + "\n");
    }

    //  STYLING HELPERS 

    private JTextField styledField() {
        JTextField field = new JTextField();
        field.setBackground(WHITE);
        field.setBorder(new LineBorder(MAROON, 1));
        return field;
    }

    private JLabel styledLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(MAROON);
        lbl.setFont(lbl.getFont().deriveFont(Font.BOLD));
        return lbl;
    }

    private JButton styledButton(String text) {
        JButton btn = new JButton(text);

        btn.setBackground(new Color(40, 90, 140));   // deep blue

        btn.setOpaque(true);
        btn.setBorder(new LineBorder(MAROON, 1));

        btn.setFont(btn.getFont().deriveFont(Font.BOLD, 15f));
        btn.setPreferredSize(new Dimension(150, 42));

        return btn;
    }

}
