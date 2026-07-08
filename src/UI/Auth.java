package UI;

import Config.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Auth {

   public static int currentUserId;
   public static String currentUserFullName;
   public static String currentUserEmail;
   public static String currentUserRole;

   public static boolean registerUser(String fullName, String email, String password) {
      if (emailExists(email)) {
         return false;
      }

      String sql = "INSERT INTO users (fullname, email, password, role) VALUES (?, ?, ?, 'user')";

      try (Connection conn = DBConnection.getConnection();
           PreparedStatement stmt = conn.prepareStatement(sql)) {

         stmt.setString(1, fullName);
         stmt.setString(2, email);
         stmt.setString(3, password);

         int rowsInserted = stmt.executeUpdate();
         return rowsInserted > 0;

      } catch (SQLException e) {
         e.printStackTrace();
         return false;
      }
   }

   public static boolean emailExists(String email) {
      String sql = "SELECT id FROM users WHERE email = ?";

      try (Connection conn = DBConnection.getConnection();
           PreparedStatement stmt = conn.prepareStatement(sql)) {

         stmt.setString(1, email);

         try (ResultSet rs = stmt.executeQuery()) {
            return rs.next();
         }

      } catch (SQLException e) {
         e.printStackTrace();
         return false;
      }
   }

   public static boolean loginUser(String email, String password) {
      String sql = "SELECT id, fullname, email, role FROM users WHERE email = ? AND password = ?";

      try (Connection conn = DBConnection.getConnection();
           PreparedStatement stmt = conn.prepareStatement(sql)) {

         stmt.setString(1, email);
         stmt.setString(2, password);

         try (ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
               currentUserId = rs.getInt("id");
               currentUserFullName = rs.getString("fullname");
               currentUserEmail = rs.getString("email");
               currentUserRole = rs.getString("role");
               return true;
            }
            return false;
         }

      } catch (SQLException e) {
         e.printStackTrace();
         return false;
      }
   }

   public static void logout() {
      currentUserId = 0;
      currentUserFullName = null;
      currentUserEmail = null;
      currentUserRole = null;
   }

   public static List<Object[]> getAllUsers() {
      List<Object[]> list = new ArrayList<>();
      String sql = "SELECT id, fullname, email, role FROM users ORDER BY id ASC";

      try (Connection conn = DBConnection.getConnection();
           PreparedStatement stmt = conn.prepareStatement(sql);
           ResultSet rs = stmt.executeQuery()) {

         while (rs.next()) {
            list.add(new Object[]{
                    rs.getInt("id"),
                    rs.getString("fullname"),
                    rs.getString("email"),
                    rs.getString("role")
            });
         }

      } catch (SQLException e) {
         e.printStackTrace();
      }
      return list;
   }

   public static boolean updateUserRole(int userId, String role) {
      String sql = "UPDATE users SET role = ? WHERE id = ?";

      try (Connection conn = DBConnection.getConnection();
           PreparedStatement stmt = conn.prepareStatement(sql)) {

         stmt.setString(1, role);
         stmt.setInt(2, userId);
         return stmt.executeUpdate() > 0;

      } catch (SQLException e) {
         e.printStackTrace();
         return false;
      }
   }


   public static void seedInitialAdmin() {
      String countSql = "SELECT COUNT(*) FROM users";

      try (Connection conn = DBConnection.getConnection();
           PreparedStatement countStmt = conn.prepareStatement(countSql);
           ResultSet rs = countStmt.executeQuery()) {

         if (rs.next() && rs.getInt(1) == 0) {
            String insertSql = "INSERT INTO users (fullname, email, password, role) VALUES (?, ?, ?, ?)";
            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
               insertStmt.setString(1, "Sopheach Viseth");
               insertStmt.setString(2, "viseth@gmail.com");
               insertStmt.setString(3, "1234");
               insertStmt.setString(4, "admin");
               insertStmt.executeUpdate();
               System.out.println("Seeded default admin: viseth@gmail.com");
            }
         }

      } catch (SQLException e) {
         e.printStackTrace();
      }
   }

   public static boolean deleteUser(int userId) {
      String sql = "DELETE FROM users WHERE id = ?";

      try (Connection conn = DBConnection.getConnection();
           PreparedStatement stmt = conn.prepareStatement(sql)) {

         stmt.setInt(1, userId);
         return stmt.executeUpdate() > 0;

      } catch (SQLException e) {
         e.printStackTrace();
         return false;
      }
   }
}