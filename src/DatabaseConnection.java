import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseConnection {
    private static final String DB_URL = "jdbc:sqlite:finance_tracker.db";

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException exception) {
            throw new SQLException(
                    "SQLite JDBC driver not found. Add sqlite-jdbc to the classpath before running the app.",
                    exception
            );
        }

        return DriverManager.getConnection(DB_URL);
    }

    public static void initializeDatabase() throws SQLException {
        String createTableSql = """
                CREATE TABLE IF NOT EXISTS transactions (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    type TEXT NOT NULL,
                    category TEXT NOT NULL,
                    amount REAL NOT NULL CHECK(amount >= 0),
                    note TEXT,
                    txn_date TEXT NOT NULL
                )
                """;

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(createTableSql);
        }
    }
}
