import javax.swing.SwingUtilities;

import ui.JsonDictViewer;

public class EducationTool {
    public static void main(String[] args) {
        System.setProperty("sun.java2d.uiScale", "1.5");
        
        
        SwingUtilities.invokeLater(() -> {
            new JsonDictViewer().setVisible(true);
        });
        
    }
}
