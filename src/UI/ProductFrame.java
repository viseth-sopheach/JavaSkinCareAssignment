package UI;

import Config.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ProductFrame extends JFrame {

   //  Layout containers 
   private final CardLayout cardLayout = new CardLayout();
   private final JPanel contentPanel = new JPanel(cardLayout);

   //  Product table 
   private JTable productTable;
   private DefaultTableModel tableModel;
   private TableRowSorter<DefaultTableModel> rowSorter;

   //  Product form fields
   private JTextField productNameField;
   private JTextField brandField;
   private JTextField priceField;
   private JTextField quantityField;
   private JTextField searchField;

   //  Users table (admin)
   private JTable usersTable;
   private DefaultTableModel usersTableModel;

   // Currently selected product id (for Update / Delete). -1 = none selected.
   private int selectedProductId = -1;

   private static final String CARD_DASHBOARD = "dashboard";
   private static final String CARD_PRODUCTS = "products";
   private static final String CARD_USERS = "users";

   public ProductFrame() {
      initFrame();
      loadProducts(); // Read: load all products on open
   }

   private void initFrame() {
      setTitle("Skincare Shop - Dashboard");
      setSize(1100, 650);
      setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
      setLocationRelativeTo(null); // center window
      setLayout(new BorderLayout());

      //  Navbar (top)
      Navbarr navbar = new Navbarr(this);
      add(navbar, BorderLayout.NORTH);

      //  Sidebar (left)
      Sidebar sidebar = new Sidebar(this);
      add(sidebar, BorderLayout.WEST);

      //  Content area (center)
      contentPanel.add(buildDashboardPanel(), CARD_DASHBOARD);
      contentPanel.add(buildProductsPanel(), CARD_PRODUCTS);
      contentPanel.add(buildUsersPanel(), CARD_USERS);
      add(contentPanel, BorderLayout.CENTER);

      cardLayout.show(contentPanel, CARD_PRODUCTS);
   }


   // DASHBOARD PANEL

   private JPanel buildDashboardPanel() {
      JPanel panel = new JPanel(new BorderLayout());
      panel.setBackground(Color.WHITE);

      JLabel welcomeLabel = new JLabel(
              "<html><center>Welcome, " + Auth.currentUserFullName + "!<br>"
                      + "<span style='font-size:14px;color:gray;'>"
                      + "Use the sidebar to manage your skincare products.</span></center></html>",
              SwingConstants.CENTER);
      welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
      panel.add(welcomeLabel, BorderLayout.CENTER);

      return panel;
   }


   // PRODUCTS PANEL (CRUD UI)

   private JPanel buildProductsPanel() {
      JPanel panel = new JPanel(new BorderLayout(10, 10));
      panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
      panel.setBackground(Color.WHITE);

      //  Search bar (top)
      JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
      searchPanel.setBackground(Color.WHITE);
      JLabel searchLabel = new JLabel("Search Product:");
      searchField = new JTextField(25);
      searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
         public void insertUpdate(javax.swing.event.DocumentEvent e) {
            filterTable();
         }

         public void removeUpdate(javax.swing.event.DocumentEvent e) {
            filterTable();
         }

         public void changedUpdate(javax.swing.event.DocumentEvent e) {
            filterTable();
         }
      });
      searchPanel.add(searchLabel);
      searchPanel.add(searchField);

      //  Table (center)
      String[] columns = {"ID", "Product Name", "Brand", "Price", "Quantity"};
      tableModel = new DefaultTableModel(columns, 0) {
         @Override
         public boolean isCellEditable(int row, int column) {
            return false; // table is read-only; editing happens via the form
         }
      };
      productTable = new JTable(tableModel);
      productTable.setRowHeight(24);
      productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

      rowSorter = new TableRowSorter<>(tableModel);
      productTable.setRowSorter(rowSorter);

      productTable.getSelectionModel().addListSelectionListener(e -> {
         if (!e.getValueIsAdjusting() && productTable.getSelectedRow() != -1) {
            populateFormFromSelectedRow();
         }
      });

      JScrollPane tableScrollPane = new JScrollPane(productTable);
      tableScrollPane.setPreferredSize(new Dimension(0, 300));

      JPanel topPanel = new JPanel(new BorderLayout());
      topPanel.setBackground(Color.WHITE);
      topPanel.add(searchPanel, BorderLayout.NORTH);
      topPanel.add(tableScrollPane, BorderLayout.CENTER);

      //  Form + buttons (bottom)
      JPanel formPanel = buildFormPanel();

      panel.add(topPanel, BorderLayout.CENTER);
      panel.add(formPanel, BorderLayout.SOUTH);

      return panel;
   }

   private JPanel buildFormPanel() {
      JPanel outerPanel = new JPanel(new BorderLayout(5, 5));
      outerPanel.setBackground(Color.WHITE);
      outerPanel.setBorder(BorderFactory.createTitledBorder("Product Details"));

      //  Text fields, arranged with GridLayout
      JPanel fieldsPanel = new JPanel(new GridLayout(2, 2, 10, 8));
      fieldsPanel.setBackground(Color.WHITE);

      productNameField = new JTextField();
      brandField = new JTextField();
      priceField = new JTextField();
      quantityField = new JTextField();

      fieldsPanel.add(labeledField("Product Name", productNameField));
      fieldsPanel.add(labeledField("Brand", brandField));
      fieldsPanel.add(labeledField("Price", priceField));
      fieldsPanel.add(labeledField("Quantity", quantityField));

      //  Buttons
      JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
      buttonPanel.setBackground(Color.WHITE);

      JButton addButton = new JButton("Add");
      JButton updateButton = new JButton("Update");
      JButton deleteButton = new JButton("Delete");
      JButton clearButton = new JButton("Clear");
      JButton refreshButton = new JButton("Refresh");

      styleActionButton(addButton, new Color(46, 139, 87));
      styleActionButton(updateButton, new Color(70, 130, 180));
      styleActionButton(deleteButton, new Color(178, 34, 34));
      styleActionButton(clearButton, new Color(128, 128, 128));
      styleActionButton(refreshButton, new Color(219, 112, 147));

      addButton.addActionListener(this::handleAdd);
      updateButton.addActionListener(this::handleUpdate);
      deleteButton.addActionListener(this::handleDelete);
      clearButton.addActionListener(e -> clearForm());
      refreshButton.addActionListener(e -> loadProducts());

      buttonPanel.add(addButton);
      buttonPanel.add(updateButton);
      buttonPanel.add(deleteButton);
      buttonPanel.add(clearButton);
      buttonPanel.add(refreshButton);

      outerPanel.add(fieldsPanel, BorderLayout.CENTER);
      outerPanel.add(buttonPanel, BorderLayout.SOUTH);

      return outerPanel;
   }

   private JPanel labeledField(String labelText, JComponent field) {
      JPanel panel = new JPanel(new BorderLayout());
      panel.setBackground(Color.WHITE);
      panel.add(new JLabel(labelText), BorderLayout.NORTH);
      panel.add(field, BorderLayout.CENTER);
      return panel;
   }

   private void styleActionButton(JButton button, Color bg) {
      button.setFont(new Font("Segoe UI", Font.BOLD, 12));
      button.setBackground(bg);
      button.setForeground(Color.BLACK);
      button.setFocusPainted(false);
      button.setPreferredSize(new Dimension(100, 32));
      button.setCursor(new Cursor(Cursor.HAND_CURSOR));
   }


   // PRODUCT CRUD OPERATIONS


   private void handleAdd(ActionEvent e) {
      if (!validateForm()) return;

      String sql = "INSERT INTO products (product_name, brand, price, quantity) VALUES (?, ?, ?, ?)";

      try (Connection conn = DBConnection.getConnection();
           PreparedStatement stmt = conn.prepareStatement(sql)) {

         stmt.setString(1, productNameField.getText().trim());
         stmt.setString(2, brandField.getText().trim());
         stmt.setDouble(3, Double.parseDouble(priceField.getText().trim()));
         stmt.setInt(4, Integer.parseInt(quantityField.getText().trim()));

         int rows = stmt.executeUpdate();
         if (rows > 0) {
            JOptionPane.showMessageDialog(this, "Product added successfully.");
            clearForm();
            loadProducts();
         }

      } catch (NumberFormatException ex) {
         JOptionPane.showMessageDialog(this,
                 "Price must be a number and Quantity must be an integer.",
                 "Validation Error", JOptionPane.WARNING_MESSAGE);
      } catch (SQLException ex) {
         ex.printStackTrace();
         JOptionPane.showMessageDialog(this,
                 "Failed to add product:\n" + ex.getMessage(),
                 "Database Error", JOptionPane.ERROR_MESSAGE);
      }
   }

   private void handleUpdate(ActionEvent e) {
      if (selectedProductId == -1) {
         JOptionPane.showMessageDialog(this,
                 "Please select a product from the table to update.",
                 "No Selection", JOptionPane.WARNING_MESSAGE);
         return;
      }
      if (!validateForm()) return;

      String sql = "UPDATE products SET product_name = ?, brand = ?, price = ?, quantity = ? WHERE id = ?";

      try (Connection conn = DBConnection.getConnection();
           PreparedStatement stmt = conn.prepareStatement(sql)) {

         stmt.setString(1, productNameField.getText().trim());
         stmt.setString(2, brandField.getText().trim());
         stmt.setDouble(3, Double.parseDouble(priceField.getText().trim()));
         stmt.setInt(4, Integer.parseInt(quantityField.getText().trim()));
         stmt.setInt(5, selectedProductId);

         int rows = stmt.executeUpdate();
         if (rows > 0) {
            JOptionPane.showMessageDialog(this, "Product updated successfully.");
            clearForm();
            loadProducts();
         }

      } catch (NumberFormatException ex) {
         JOptionPane.showMessageDialog(this,
                 "Price must be a number and Quantity must be an integer.",
                 "Validation Error", JOptionPane.WARNING_MESSAGE);
      } catch (SQLException ex) {
         ex.printStackTrace();
         JOptionPane.showMessageDialog(this,
                 "Failed to update product:\n" + ex.getMessage(),
                 "Database Error", JOptionPane.ERROR_MESSAGE);
      }
   }

   private void handleDelete(ActionEvent e) {
      if (selectedProductId == -1) {
         JOptionPane.showMessageDialog(this,
                 "Please select a product from the table to delete.",
                 "No Selection", JOptionPane.WARNING_MESSAGE);
         return;
      }

      int confirm = JOptionPane.showConfirmDialog(this,
              "Are you sure you want to delete this product?",
              "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

      if (confirm != JOptionPane.YES_OPTION) return;

      String sql = "DELETE FROM products WHERE id = ?";

      try (Connection conn = DBConnection.getConnection();
           PreparedStatement stmt = conn.prepareStatement(sql)) {

         stmt.setInt(1, selectedProductId);
         int rows = stmt.executeUpdate();

         if (rows > 0) {
            JOptionPane.showMessageDialog(this, "Product deleted successfully.");
            clearForm();
            loadProducts();
         }

      } catch (SQLException ex) {
         ex.printStackTrace();
         JOptionPane.showMessageDialog(this,
                 "Failed to delete product:\n" + ex.getMessage(),
                 "Database Error", JOptionPane.ERROR_MESSAGE);
      }
   }

   private void loadProducts() {
      tableModel.setRowCount(0); // clear existing rows

      String sql = "SELECT id, product_name, brand, price, quantity FROM products ORDER BY id ASC";

      try (Connection conn = DBConnection.getConnection();
           PreparedStatement stmt = conn.prepareStatement(sql);
           ResultSet rs = stmt.executeQuery()) {

         while (rs.next()) {
            Object[] row = {
                    rs.getInt("id"),
                    rs.getString("product_name"),
                    rs.getString("brand"),
                    rs.getDouble("price"),
                    rs.getInt("quantity")
            };
            tableModel.addRow(row);
         }

      } catch (SQLException ex) {
         ex.printStackTrace();
         JOptionPane.showMessageDialog(this,
                 "Failed to load products:\n" + ex.getMessage(),
                 "Database Error", JOptionPane.ERROR_MESSAGE);
      }
   }


   // PRODUCT HELPERS


   private void populateFormFromSelectedRow() {
      int viewRow = productTable.getSelectedRow();
      if (viewRow == -1) return;
      int modelRow = productTable.convertRowIndexToModel(viewRow);

      selectedProductId = (int) tableModel.getValueAt(modelRow, 0);
      productNameField.setText(String.valueOf(tableModel.getValueAt(modelRow, 1)));
      brandField.setText(String.valueOf(tableModel.getValueAt(modelRow, 2)));
      priceField.setText(String.valueOf(tableModel.getValueAt(modelRow, 3)));
      quantityField.setText(String.valueOf(tableModel.getValueAt(modelRow, 4)));
   }

   private void clearForm() {
      selectedProductId = -1;
      productNameField.setText("");
      brandField.setText("");
      priceField.setText("");
      quantityField.setText("");
      productTable.clearSelection();
   }

   private boolean validateForm() {
      if (productNameField.getText().trim().isEmpty()
              || brandField.getText().trim().isEmpty()
              || priceField.getText().trim().isEmpty()
              || quantityField.getText().trim().isEmpty()) {
         JOptionPane.showMessageDialog(this,
                 "Please fill in all fields.",
                 "Validation Error", JOptionPane.WARNING_MESSAGE);
         return false;
      }
      try {
         Double.parseDouble(priceField.getText().trim());
         Integer.parseInt(quantityField.getText().trim());
      } catch (NumberFormatException ex) {
         JOptionPane.showMessageDialog(this,
                 "Price must be a number and Quantity must be an integer.",
                 "Validation Error", JOptionPane.WARNING_MESSAGE);
         return false;
      }
      return true;
   }

   private void filterTable() {
      String text = searchField.getText().trim();
      if (text.isEmpty()) {
         rowSorter.setRowFilter(null);
      } else {
         // Column index 1 = Product Name; case-insensitive regex filter
         rowSorter.setRowFilter(RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(text), 1));
      }
   }


   // MANAGE USERS PANEL (admin only)


   private JPanel buildUsersPanel() {
      JPanel panel = new JPanel(new BorderLayout(10, 10));
      panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
      panel.setBackground(Color.WHITE);

      String[] columns = {"ID", "Full Name", "Email", "Role"};
      usersTableModel = new DefaultTableModel(columns, 0) {
         @Override
         public boolean isCellEditable(int row, int column) {
            return column == 3; // only Role is editable inline
         }
      };
      usersTable = new JTable(usersTableModel);
      usersTable.setRowHeight(24);

      JComboBox<String> roleCombo = new JComboBox<>(new String[]{"admin", "user"});
      usersTable.getColumnModel().getColumn(3).setCellEditor(new DefaultCellEditor(roleCombo));

      JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
      buttonPanel.setBackground(Color.WHITE);

      JButton saveButton = new JButton("Save Role");
      JButton deleteButton = new JButton("Delete User");
      JButton refreshButton = new JButton("Refresh");

      saveButton.setForeground(Color.BLACK);
      deleteButton.setForeground(Color.BLACK);
      refreshButton.setForeground(Color.BLACK);

      saveButton.addActionListener(e -> handleSaveUserRole());
      deleteButton.addActionListener(e -> handleDeleteUser());
      refreshButton.addActionListener(e -> loadUsers());

      buttonPanel.add(saveButton);
      buttonPanel.add(deleteButton);
      buttonPanel.add(refreshButton);

      panel.add(new JScrollPane(usersTable), BorderLayout.CENTER);
      panel.add(buttonPanel, BorderLayout.SOUTH);

      return panel;
   }

   private void loadUsers() {
      usersTableModel.setRowCount(0);
      for (Object[] row : Auth.getAllUsers()) {
         usersTableModel.addRow(row);
      }
   }

   private void handleSaveUserRole() {
      int row = usersTable.getSelectedRow();
      if (row == -1) {
         JOptionPane.showMessageDialog(this,
                 "Select a user first.", "No Selection", JOptionPane.WARNING_MESSAGE);
         return;
      }
      int userId = (int) usersTableModel.getValueAt(row, 0);
      String role = String.valueOf(usersTableModel.getValueAt(row, 3));

      if (Auth.updateUserRole(userId, role)) {
         JOptionPane.showMessageDialog(this, "Role updated.");
      } else {
         JOptionPane.showMessageDialog(this,
                 "Failed to update role.", "Database Error", JOptionPane.ERROR_MESSAGE);
      }
   }

   private void handleDeleteUser() {
      int row = usersTable.getSelectedRow();
      if (row == -1) {
         JOptionPane.showMessageDialog(this,
                 "Select a user first.", "No Selection", JOptionPane.WARNING_MESSAGE);
         return;
      }
      int userId = (int) usersTableModel.getValueAt(row, 0);

      if (userId == Auth.currentUserId) {
         JOptionPane.showMessageDialog(this,
                 "You cannot delete your own account.", "Not Allowed", JOptionPane.WARNING_MESSAGE);
         return;
      }

      int confirm = JOptionPane.showConfirmDialog(this,
              "Are you sure you want to delete this user?",
              "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

      if (confirm != JOptionPane.YES_OPTION) return;

      if (Auth.deleteUser(userId)) {
         JOptionPane.showMessageDialog(this, "User deleted.");
         loadUsers();
      } else {
         JOptionPane.showMessageDialog(this,
                 "Failed to delete user.", "Database Error", JOptionPane.ERROR_MESSAGE);
      }
   }


   // NAVIGATION (called from Sidebar / Navbar)


   public void showDashboardPanel() {
      cardLayout.show(contentPanel, CARD_DASHBOARD);
   }

   public void showProductsPanel() {
      cardLayout.show(contentPanel, CARD_PRODUCTS);
   }

   public void showUsersPanel() {
      loadUsers();
      cardLayout.show(contentPanel, CARD_USERS);
   }

   /**
    * Logs the user out and returns to the Login screen.
    */
   public void handleLogout() {
      int confirm = JOptionPane.showConfirmDialog(this,
              "Are you sure you want to logout?",
              "Confirm Logout", JOptionPane.YES_NO_OPTION);

      if (confirm == JOptionPane.YES_OPTION) {
         Auth.logout();
         Login loginFrame = new Login();
         loginFrame.setVisible(true);
         this.dispose();
      }
   }
}