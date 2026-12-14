import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBconnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/haruforest?serverTimezone=Asia/Seoul&characterEncoding=UTF-8";

    private static final String USER = "root";

    private static final String PASSWORD = "Mgmltj111318*";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}