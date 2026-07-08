package UI;

import javax.swing.*;
import java.awt.*;

public class Navbarr extends JPanel {

   public Navbarr(ProductFrame parentFrame) {
      setLayout(new BorderLayout());
      setBackground(new Color(219, 112, 147));
      setPreferredSize(new Dimension(0, 60));
      setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));

      JLabel shopTitle = new JLabel("Skincare Shop Management System");
      shopTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
      shopTitle.setForeground(Color.WHITE);

      JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
      rightPanel.setOpaque(false);

      String fullName = Auth.currentUserFullName == null ? "User" : Auth.currentUserFullName;
      JLabel userLabel = new JLabel("Hi, " + fullName);
      userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
      userLabel.setForeground(Color.WHITE);

      JButton logoutButton = new JButton("Logout");
      logoutButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
      logoutButton.setBackground(Color.WHITE);
      logoutButton.setForeground(new Color(219, 112, 147));
      logoutButton.setFocusPainted(false);
      logoutButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
      logoutButton.addActionListener(e -> parentFrame.handleLogout());

      rightPanel.add(userLabel);
      rightPanel.add(logoutButton);

      add(shopTitle, BorderLayout.WEST);
      add(rightPanel, BorderLayout.EAST);
   }
}
