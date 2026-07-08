package UI;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

/**
 * Register
 * -------------------------------------------------
 * Registration window. Validates input, ensures the
 * email is unique and the password/confirm-password
 * fields match, then saves the new user and redirects
 * to Login.
 */
public class Register extends JFrame {

   private JTextField fullNameField;
   private JTextField emailField;
   private JPasswordField passwordField;
   private JPasswordField confirmPasswordField;
   private JButton registerButton;
   private JButton goToLoginButton;

   public Register() {
      initComponents();
   }

   private void initComponents() {
      setTitle("Skincare Shop - Register");
      setSize(420, 470);
      setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
      setLocationRelativeTo(null); // center window
      setResizable(false);

      JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
      mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
      mainPanel.setBackground(Color.WHITE);

      // ---- Title ----
      JLabel titleLabel = new JLabel("Create Account", SwingConstants.CENTER);
      titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
      titleLabel.setForeground(new Color(219, 112, 147));

      JLabel subtitleLabel = new JLabel("Register to start managing your shop", SwingConstants.CENTER);
      subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
      subtitleLabel.setForeground(Color.GRAY);

      JPanel headerPanel = new JPanel(new GridLayout(2, 1));
      headerPanel.setBackground(Color.WHITE);
      headerPanel.add(titleLabel);
      headerPanel.add(subtitleLabel);

      // ---- Form fields ----
      JPanel formPanel = new JPanel(new GridLayout(8, 1, 4, 6));
      formPanel.setBackground(Color.WHITE);
      formPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));

      Font labelFont = new Font("Segoe UI", Font.PLAIN, 13);
      Font fieldFont = new Font("Segoe UI", Font.PLAIN, 14);

      JLabel nameLabel = new JLabel("Full Name");
      nameLabel.setFont(labelFont);
      fullNameField = new JTextField();
      fullNameField.setFont(fieldFont);

      JLabel emailLabel = new JLabel("Email");
      emailLabel.setFont(labelFont);
      emailField = new JTextField();
      emailField.setFont(fieldFont);

      JLabel passwordLabel = new JLabel("Password");
      passwordLabel.setFont(labelFont);
      passwordField = new JPasswordField();
      passwordField.setFont(fieldFont);

      JLabel confirmLabel = new JLabel("Confirm Password");
      confirmLabel.setFont(labelFont);
      confirmPasswordField = new JPasswordField();
      confirmPasswordField.setFont(fieldFont);

      formPanel.add(nameLabel);
      formPanel.add(fullNameField);
      formPanel.add(emailLabel);
      formPanel.add(emailField);
      formPanel.add(passwordLabel);
      formPanel.add(passwordField);
      formPanel.add(confirmLabel);
      formPanel.add(confirmPasswordField);

      // ---- Buttons ----
      JPanel buttonPanel = new JPanel(new GridLayout(2, 1, 0, 10));
      buttonPanel.setBackground(Color.WHITE);

      registerButton = new JButton("Register");
      styleButton(registerButton, new Color(219, 112, 147), Color.WHITE);
      registerButton.addActionListener(this::handleRegister);

      goToLoginButton = new JButton("Already have an account? Login");
      goToLoginButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
      goToLoginButton.setBorderPainted(false);
      goToLoginButton.setContentAreaFilled(false);
      goToLoginButton.setForeground(new Color(70, 130, 180));
      goToLoginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
      goToLoginButton.addActionListener(this::handleGoToLogin);

      buttonPanel.add(registerButton);
      buttonPanel.add(goToLoginButton);

      mainPanel.add(headerPanel, BorderLayout.NORTH);
      mainPanel.add(formPanel, BorderLayout.CENTER);
      mainPanel.add(buttonPanel, BorderLayout.SOUTH);

      getRootPane().setDefaultButton(registerButton);

      setContentPane(mainPanel);
   }

   private void styleButton(JButton button, Color bg, Color fg) {
      button.setFont(new Font("Segoe UI", Font.BOLD, 14));
      button.setBackground(bg);
      button.setForeground(fg);
      button.setFocusPainted(false);
      button.setCursor(new Cursor(Cursor.HAND_CURSOR));
   }

   private void handleRegister(ActionEvent e) {
      String fullName = fullNameField.getText().trim();
      String email = emailField.getText().trim();
      String password = new String(passwordField.getPassword());
      String confirmPassword = new String(confirmPasswordField.getPassword());

      // ---- Validation: no empty fields ----
      if (fullName.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
         JOptionPane.showMessageDialog(this,
                 "All fields are required.",
                 "Validation Error", JOptionPane.WARNING_MESSAGE);
         return;
      }

      // ---- Validation: basic email format ----
      if (!email.matches("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$")) {
         JOptionPane.showMessageDialog(this,
                 "Please enter a valid email address.",
                 "Validation Error", JOptionPane.WARNING_MESSAGE);
         return;
      }

      // ---- Validation: passwords match ----
      if (!password.equals(confirmPassword)) {
         JOptionPane.showMessageDialog(this,
                 "Password and Confirm Password do not match.",
                 "Validation Error", JOptionPane.WARNING_MESSAGE);
         return;
      }

      // ---- Validation: email uniqueness ----
      if (Auth.emailExists(email)) {
         JOptionPane.showMessageDialog(this,
                 "This email is already registered. Please login instead.",
                 "Registration Error", JOptionPane.WARNING_MESSAGE);
         return;
      }

      // ---- Save to database ----
      boolean success = Auth.registerUser(fullName, email, password);

      if (success) {
         JOptionPane.showMessageDialog(this,
                 "Registration successful! Please login.",
                 "Success", JOptionPane.INFORMATION_MESSAGE);

         // Redirect to Login
         Login loginFrame = new Login();
         loginFrame.setVisible(true);
         this.dispose();
      } else {
         JOptionPane.showMessageDialog(this,
                 "Registration failed. Please try again.",
                 "Error", JOptionPane.ERROR_MESSAGE);
      }
   }

   private void handleGoToLogin(ActionEvent e) {
      Login loginFrame = new Login();
      loginFrame.setVisible(true);
      this.dispose();
   }
}