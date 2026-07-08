package Config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

   private static final String URL = "jdbc:mysql://localhost:3306/skincare";
   private static final String USER = "root";
   private static final String PASSWORD = "";

   private static Connection connection = null;

   private DBConnection() {
   }

   public static Connection getConnection() throws SQLException {
      try {
         if (connection == null || connection.isClosed()) {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
         }
      } catch (ClassNotFoundException e) {
         throw new SQLException("MySQL JDBC Driver not found. Make sure mysql-connector-j is on the classpath.", e);
      }
      return connection;
   }

   public static void closeConnection() {
      try {
         if (connection != null && !connection.isClosed()) {
            connection.close();
         }
      } catch (SQLException e) {
         e.printStackTrace();
      }
   }
}
