import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class AllBooksApp {
    public static void main(String[] args) {
        //  nicer look & feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}


//swing components creation , improve safety and hence no unpredictable behaviour of gui
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                Main frame = new Main();
                frame.setVisible(true);
            }
        });
    }
}