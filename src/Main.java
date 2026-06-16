import ui.LoginFrame;
import utils.UITheme;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UITheme.applyTheme();
            new LoginFrame().setVisible(true);
        });
    }
}
