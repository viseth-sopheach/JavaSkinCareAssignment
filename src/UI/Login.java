package UI;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class Login extends JFrame {

   private JTextField emailField;
   private JPasswordField passwordField;

   public Login() {
      initComponents();
   }

   private void initComponents() {
      setTitle("Skincare Shop - Login");
      setSize(420, 360);
      setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
      setLocationRelativeTo(null);
      setResizable(false);

      JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
      mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
      mainPanel.setBackground(Color.WHITE);

      JLabel titleLabel = new JLabel("Login", SwingConstants.CENTER);
      titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
      titleLabel.setForeground(new Color(219, 112, 147));

      JLabel subtitleLabel = new JLabel("Sign in to manage your skincare shop", SwingConstants.CENTER);
      subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
      subtitleLabel.setForeground(Color.GRAY);

      JPanel headerPanel = new JPanel(new GridLayout(2, 1));
      headerPanel.setBackground(Color.WHITE);
      headerPanel.add(titleLabel);
      headerPanel.add(subtitleLabel);

      JPanel formPanel = new JPanel();
      formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
      formPanel.setBackground(Color.WHITE);
      formPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

      Font labelFont = new Font("Segoe UI", Font.PLAIN, 13);
      Font fieldFont = new Font("Segoe UI", Font.PLAIN, 14);

      JLabel emailLabel = new JLabel("Email");
      emailLabel.setFont(labelFont);
      emailField = new JTextField();
      emailField.setFont(fieldFont);

      JLabel passwordLabel = new JLabel("Password");
      passwordLabel.setFont(labelFont);
      passwordField = new JPasswordField();
      passwordField.setFont(fieldFont);

      formPanel.add(emailLabel);
      formPanel.add(emailField);
      formPanel.add(passwordLabel);
      formPanel.add(passwordField);

      JPanel buttonPanel = new JPanel(new GridLayout(2, 1, 0, 10));
      buttonPanel.setBackground(Color.WHITE);

      JButton loginButton = new JButton("Login");
      styleButton(loginButton, new Color(219, 112, 147), Color.BLACK);
      loginButton.addActionListener(this::handleLogin);

      JButton goToRegisterButton = new JButton("Don't have an account? Register");
      goToRegisterButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
      goToRegisterButton.setBorderPainted(false);
      goToRegisterButton.setContentAreaFilled(false);
      goToRegisterButton.setForeground(new Color(70, 130, 180));
      goToRegisterButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
      goToRegisterButton.addActionListener(this::handleGoToRegister);

      buttonPanel.add(loginButton);
      buttonPanel.add(goToRegisterButton);

      mainPanel.add(headerPanel, BorderLayout.NORTH);
      mainPanel.add(formPanel, BorderLayout.CENTER);
      mainPanel.add(buttonPanel, BorderLayout.SOUTH);

      getRootPane().setDefaultButton(loginButton);
      setContentPane(mainPanel);
   }

   private void styleButton(JButton button, Color bg, Color fg) {
      button.setFont(new Font("Segoe UI", Font.BOLD, 14));
      button.setBackground(bg);
      button.setForeground(fg);
      button.setFocusPainted(false);
      button.setCursor(new Cursor(Cursor.HAND_CURSOR));
   }

   private void handleLogin(ActionEvent e) {
      String email = emailField.getText().trim();
      String password = new String(passwordField.getPassword());

      if (email.isEmpty() || password.isEmpty()) {
         JOptionPane.showMessageDialog(this,
                 "Email and password are required.",
                 "Validation Error", JOptionPane.WARNING_MESSAGE);
         return;
      }

      if (Auth.loginUser(email, password)) {
         ProductFrame productFrame = new ProductFrame();
         productFrame.setVisible(true);
         dispose();
      } else {
         JOptionPane.showMessageDialog(this,
                 "Invalid email or password.",
                 "Login Failed", JOptionPane.WARNING_MESSAGE);
      }
   }

   private void handleGoToRegister(ActionEvent e) {
      Register registerFrame = new Register();
      registerFrame.setVisible(true);
      dispose();
   }
}
