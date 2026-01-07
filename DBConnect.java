import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnect {

    public static Connection getConnection() {
        Connection con = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/bankdb",
                "root",
                "Kiri@1503"   // 👉 change your MySQL password
            );
        } catch (Exception e) {
            System.out.println("DB Connection Error: " + e);
        }
        return con;
    }
}
