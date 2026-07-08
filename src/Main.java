import UI.Login;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/*
 Entry point of the Skincare Shop Management System.
 Flow: Main -> Login -> ProductFrame
 */
public class Main {

   public static void main(String[] args) {
      try {
         UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
      } catch (Exception e) {
         e.printStackTrace();
      }

      SwingUtilities.invokeLater(() -> {
         Login loginFrame = new Login();
         loginFrame.setVisible(true);
      });
   }
}