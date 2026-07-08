package UI;

import javax.swing.*;
import java.awt.*;

/**
 * Sidebar
 * -------------------------------------------------
 * Left navigation panel shown inside ProductFrame.
 * Contains Dashboard, Products, and Logout options.
 */
public class Sidebar extends JPanel {

   public Sidebar(ProductFrame parentFrame) {
      setLayout(new GridLayout(3, 1, 0, 2));
      setBackground(new Color(255, 240, 245));
      setPreferredSize(new Dimension(180, 0));
      setBorder(BorderFactory.createEmptyBorder(15, 8, 15, 8));

      JButton dashboardButton = createSidebarButton("🏠 Dashboard");
      JButton productsButton = createSidebarButton("🧴 Products");
      JButton logoutButton = createSidebarButton("🚪 Logout");

      dashboardButton.addActionListener(e -> parentFrame.showDashboardPanel());
      productsButton.addActionListener(e -> parentFrame.showProductsPanel());
      logoutButton.addActionListener(e -> parentFrame.handleLogout());

      add(dashboardButton);
      add(productsButton);
      add(logoutButton);
   }

   private JButton createSidebarButton(String text) {
      JButton button = new JButton(text);
      button.setFont(new Font("Segoe UI", Font.PLAIN, 14));
      button.setHorizontalAlignment(SwingConstants.LEFT);
      button.setBackground(Color.WHITE);
      button.setFocusPainted(false);
      button.setCursor(new Cursor(Cursor.HAND_CURSOR));
      button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 10));
      return button;
   }
}