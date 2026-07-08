package UI;

import javax.swing.*;
import java.awt.*;

public class Navbarr extends JPanel {

   public Navbarr(ProductFrame parentFrame) {
      setLayout(new BorderLayout());
      setBackground(new Color(70, 70, 90));
      setPreferredSize(new Dimension(0, 50));
      setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));

      JLabel title = new JLabel("Skincare Shop Management");
      title.setForeground(Color.WHITE);

      JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
      right.setOpaque(false);

      String name = Auth.currentUserFullName == null ? "User" : Auth.currentUserFullName;
      JLabel userLabel = new JLabel("Hi, " + name);
      userLabel.setForeground(Color.WHITE);

      JButton logoutButton = new JButton("Logout");
      logoutButton.addActionListener(e -> parentFrame.handleLogout());

      right.add(userLabel);
      right.add(logoutButton);

      add(title, BorderLayout.WEST);
      add(right, BorderLayout.EAST);
   }
}