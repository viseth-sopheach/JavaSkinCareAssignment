package UI;

import javax.swing.*;
import java.awt.*;

public class Sidebar extends JPanel {

   public Sidebar(ProductFrame parentFrame) {
      setLayout(new GridLayout(3, 1, 0, 4));
      setPreferredSize(new Dimension(150, 0));
      setBorder(BorderFactory.createEmptyBorder(15, 8, 15, 8));

      JButton dashboardButton = new JButton("Dashboard");
      JButton productsButton = new JButton("Products");
      JButton logoutButton = new JButton("Logout");

      dashboardButton.addActionListener(e -> parentFrame.showDashboardPanel());
      productsButton.addActionListener(e -> parentFrame.showProductsPanel());
      logoutButton.addActionListener(e -> parentFrame.handleLogout());

      add(dashboardButton);
      add(productsButton);
      add(logoutButton);
   }
}