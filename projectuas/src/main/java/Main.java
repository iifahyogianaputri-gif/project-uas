import view.PesananView;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            PesananView view = new PesananView("http://localhost:8080");
            view.setVisible(true);
        });
    }
}