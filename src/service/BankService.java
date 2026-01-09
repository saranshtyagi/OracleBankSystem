package service;
import db.DBUtil;
import java.sql.*;

public class BankService {

    public static void transfer(int from, int to, double amt) throws Exception {

        Connection conn = DBUtil.getConnection();

        try {
            conn.setAutoCommit(false);
            conn.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);

            // Lock sender row
            PreparedStatement check = conn.prepareStatement(
                "SELECT balance FROM accounts WHERE acc_id=? FOR UPDATE");
            check.setInt(1, from);
            ResultSet rs = check.executeQuery();
            rs.next();

            if(rs.getDouble(1) < amt)
                throw new RuntimeException("Insufficient Balance");

            // Debit sender
            PreparedStatement debit = conn.prepareStatement(
                "UPDATE accounts SET balance = balance - ? WHERE acc_id=?");
            debit.setDouble(1, amt);
            debit.setInt(2, from);
            debit.executeUpdate();

            // Credit receiver
            PreparedStatement credit = conn.prepareStatement(
                "UPDATE accounts SET balance = balance + ? WHERE acc_id=?");
            credit.setDouble(1, amt);
            credit.setInt(2, to);
            credit.executeUpdate();

            // Log transaction
            PreparedStatement log = conn.prepareStatement(
                "INSERT INTO transactions(from_acc,to_acc,amount,status) VALUES(?,?,?,?)");
            log.setInt(1, from);
            log.setInt(2, to);
            log.setDouble(3, amt);
            log.setString(4, "SUCCESS");
            log.executeUpdate();

            conn.commit();
        } catch(Exception e) {
            conn.rollback();
            throw e;
        } finally {
            conn.close();
        }
    }
}
