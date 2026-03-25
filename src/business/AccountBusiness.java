package business;

import java.math.BigDecimal;
import java.sql.*;

public class AccountBusiness {
    public static BigDecimal getBalance(Connection conn, String accountId) throws SQLException {
        String sql = "SELECT Balance FROM Accounts WHERE AccountId = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    BigDecimal b = rs.getBigDecimal("Balance");
                    return b != null ? b : BigDecimal.ZERO;
                }
                return null;
            }
        }
    }

    public static void displayAccountResult(Connection conn, String fromId, String toId) throws SQLException {
        String sql = "SELECT AccountId, FullName, Balance FROM Accounts WHERE AccountId IN (?, ?) ORDER BY AccountId";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fromId);
            ps.setString(2, toId);

            try (ResultSet rs = ps.executeQuery()) {
                System.out.println("-------------------------------------------");
                System.out.printf("%-10s %-20s %12s%n", "AccountId", "FullName", "Balance");

                while (rs.next()) {
                    BigDecimal balance = rs.getBigDecimal("Balance");
                    if (balance == null) balance = BigDecimal.ZERO;

                    System.out.printf(
                            "%-10s %-20s %12.2f%n",
                            rs.getString("AccountId"),
                            rs.getString("FullName"),
                            balance.doubleValue()
                    );
                }

                System.out.println("-------------------------------------------");
            }
        }
    }
}