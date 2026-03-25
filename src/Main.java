import java.math.BigDecimal;
import java.sql.*;
import java.util.Scanner;
import util.DatabaseConnection;
import business.AccountBusiness;

public class Main {
    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            System.out.print("Tài khoản gửi: ");
            String fromId = sc.nextLine().trim();

            System.out.print("Tài khoản nhận: ");
            String toId = sc.nextLine().trim();

            if (fromId.isEmpty() || toId.isEmpty()) {
                System.out.println("Tài khoản không được rỗng");
                return;
            }

            if (fromId.equals(toId)) {
                System.out.println("Hai tài khoản phải khác nhau");
                return;
            }

            System.out.print("Số tiền chuyển: ");
            BigDecimal amount;

            try {
                amount = new BigDecimal(sc.nextLine().trim());
            } catch (Exception e) {
                System.out.println("Số tiền khong hợp lệ");
                return;
            }

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                System.out.println("Số tiền phải lớn hơn không");
                return;
            }

            transfer(fromId, toId, amount);
        }
    }

    private static void transfer(String fromId, String toId, BigDecimal amount) {
        String call = "{CALL sp_UpdateBalance(?, ?)}";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (CallableStatement cs = conn.prepareCall(call)) {
                BigDecimal fromBalance = AccountBusiness.getBalance(conn, fromId);
                BigDecimal toBalance = AccountBusiness.getBalance(conn, toId);

                if (fromBalance == null) throw new SQLException("Không tồn tại tài khoản gửi");
                if (toBalance == null) throw new SQLException("Không tồn tại tài khoản nhận");

                if (fromBalance.compareTo(amount) < 0)
                    throw new SQLException("Số dư tài khoản gửi không đủ");

                cs.setString(1, fromId);
                cs.setBigDecimal(2, amount.negate());
                if (cs.executeUpdate() == 0)
                    throw new SQLException("Trừ tiền thất bại");

                cs.setString(1, toId);
                cs.setBigDecimal(2, amount);
                if (cs.executeUpdate() == 0)
                    throw new SQLException("Cộng tiền thất bại");

                conn.commit();
                System.out.println("Chuyển tiền thành công!");

                AccountBusiness.displayAccountResult(conn, fromId, toId);

            } catch (Exception e) {
                conn.rollback();
                System.out.println("Giao dịch thất bại: " + e.getMessage());
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (Exception e) {
            System.out.println("Lỗi kết nối: " + e.getMessage());
        }
    }
}