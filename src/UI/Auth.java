package UI;

import Config.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Auth {

   public static int currentUserId;
   public static String currentUserFullName;
   public static String currentUserEmail;

   public static boolean registerUser(String fullName, String email, String password) {
      if (emailExists(email)) {
         return false;
      }

      String sql = "INSERT INTO users (fullname, email, password) VALUES (?, ?, ?)";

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
      String sql = "SELECT id, fullname, email FROM users WHERE email = ? AND password = ?";

      try (Connection conn = DBConnection.getConnection();
           PreparedStatement stmt = conn.prepareStatement(sql)) {

         stmt.setString(1, email);
         stmt.setString(2, password);

         try (ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
               currentUserId = rs.getInt("id");
               currentUserFullName = rs.getString("fullname");
               currentUserEmail = rs.getString("email");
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
   }
}