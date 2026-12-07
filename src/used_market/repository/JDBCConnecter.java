package used_market.repository;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class JDBCConnecter {
    private static final String DRIVER = "oracle.jdbc.driver.OracleDriver";

    private static final String DEFAULT_URL = "jdbc:oracle:thin:@localhost:1522:xe";
    private static final String DEFAULT_USER = "c##usedmarket";
    private static final String DEFAULT_PASSWORD = "1234";

    private static String url = DEFAULT_URL;
    private static String user = DEFAULT_USER;
    private static String password = DEFAULT_PASSWORD;

    static {
        loadPropertiesIfExists();
    }

    private static void loadPropertiesIfExists() {
        File propFile = new File("db.properties");
        if (!propFile.exists()) {
            return;
        }
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(propFile)) {
            props.load(fis);
            String propUrl = props.getProperty("db.url");
            String propUser = props.getProperty("db.user");
            String propPassword = props.getProperty("db.password");
            if (propUrl != null && !propUrl.trim().isEmpty()) {
                url = propUrl.trim();
            }
            if (propUser != null && !propUser.trim().isEmpty()) {
                user = propUser.trim();
            }
            if (propPassword != null) {
                password = propPassword.trim();
            }
        } catch (IOException e) {
            System.err.println("db.properties 읽기 실패 (기본 설정 사용): " + e.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                    "Oracle JDBC 드라이버(ojdbc)를 찾을 수 없습니다.\n" +
                    "IntelliJ Project Structure > Libraries에 ojdbc JAR 파일을 추가해 주세요.", e);
        }
        return DriverManager.getConnection(url, user, password);
    }

    public static void testConnection() throws SQLException {
        try (Connection conn = getConnection()) {
            if (conn == null || conn.isClosed()) {
                throw new SQLException("DB 연결을 생성할 수 없습니다.");
            }
        }
    }

    public static String getUrl() {
        return url;
    }

    public static String getUser() {
        return user;
    }
}
