package UI;

import javax.swing.*;
import java.awt.*;

/**
 * Sidebar
 * -------------------------------------------------
 * Left navigation panel shown inside ProductFrame.
 * "Manage Users" only appears for admin accounts.
 */
public class Sidebar extends JPanel {

   public Sidebar(ProductFrame parentFrame) {
      boolean isAdmin = "admin".equals(Auth.currentUserRole);

      setLayout(new GridLayout(isAdmin ? 4 : 3, 1, 0, 4));
      setPreferredSize(new Dimension(150, 0));
      setBorder(BorderFactory.createEmptyBorder(15, 8, 15, 8));

      JButton productsButton = new JButton("Products");
      JButton logoutButton = new JButton("Logout");

      productsButton.addActionListener(e -> parentFrame.showProductsPanel());
      logoutButton.addActionListener(e -> parentFrame.handleLogout());

      add(productsButton);

      if (isAdmin) {
         JButton usersButton = new JButton("Dashboard");
         usersButton.addActionListener(e -> parentFrame.showUsersPanel());
         add(usersButton);
      }

      add(logoutButton);
   }
}