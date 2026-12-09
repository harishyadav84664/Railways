package railway;
import javax.swing.*;
public class Main {
    public static void main(String[] args) {
        try {
            DBConnection.initialize();
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
        } catch(Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                "Cannot connect to MySQL. Start MySQL and check DBConnection.java password.\\n\\n"+e.getMessage(),
                "Startup error",JOptionPane.ERROR_MESSAGE);
        }
    }
}
