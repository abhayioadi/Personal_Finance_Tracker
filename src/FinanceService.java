import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FinanceService {
    public void addTransaction(String type, String category, double amount, String note, LocalDate date)
            throws SQLException {
        String insertSql = """
                INSERT INTO transactions(type, category, amount, note, txn_date)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(insertSql)) {
            statement.setString(1, type);
            statement.setString(2, category);
            statement.setDouble(3, amount);
            statement.setString(4, note);
            statement.setString(5, date.toString());
            statement.executeUpdate();
        }
    }

    public List<TransactionRecord> getAllTransactions() throws SQLException {
        String querySql = """
                SELECT id, type, category, amount, note, txn_date
                FROM transactions
                ORDER BY txn_date DESC, id DESC
                """;

        List<TransactionRecord> transactions = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(querySql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                transactions.add(new TransactionRecord(
                        resultSet.getInt("id"),
                        resultSet.getString("type"),
                        resultSet.getString("category"),
                        resultSet.getDouble("amount"),
                        resultSet.getString("note"),
                        resultSet.getString("txn_date")
                ));
            }
        }

        return transactions;
    }

    public boolean deleteTransactionById(int id) throws SQLException {
        String deleteSql = "DELETE FROM transactions WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(deleteSql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        }
    }

    public FinancialSummary getSummary() throws SQLException {
        double income = getTotalForType("Income");
        double expense = getTotalForType("Expense");
        return new FinancialSummary(income, expense);
    }

    private double getTotalForType(String type) throws SQLException {
        String sumSql = "SELECT COALESCE(SUM(amount), 0) AS total FROM transactions WHERE type = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sumSql)) {
            statement.setString(1, type);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getDouble("total");
                }
            }
        }

        return 0;
    }
}
