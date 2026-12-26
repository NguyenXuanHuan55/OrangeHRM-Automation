package database;

import commons.GlobalConstants;
import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reads what OrangeHRM really saved. The connection is read-only, so a test cannot change the data behind the application's back;
 * the one exception is giveOldPassword(). Values always go in as parameters of the statement.
 */
public final class Database {
    /** "weak1234": too weak for the rules of today, but it may be in a database that was upgraded. */
    public static final String OLD_PASSWORD = "weak1234";
    private static final String OLD_PASSWORD_HASH = "$2y$10$xq9Gu0AclxldhEqiipV5de3FahdF.OBmu4p.hsCbRDvr2wDP6V6n6";
    private static final Logger log = LogManager.getLogger(Database.class);

    private Database() {
    }

    /** Every row as column label -> text ("" for NULL). */
    public static List<Map<String, String>> rows(String sql, Object... values) {
        return Allure.step("Database: " + sql.strip().replaceAll("\\s+", " "), () -> {
            List<Map<String, String>> rows = query(sql, values);
            Allure.addAttachment("Rows (" + rows.size() + ")", String.join("\n", rows.stream().map(String::valueOf).toList()));
            return rows;
        });
    }

    /** The only row; stops when there is none or more than one. */
    public static Map<String, String> row(String sql, Object... values) {
        List<Map<String, String>> rows = rows(sql, values);
        if (rows.size() != 1) {
            throw new IllegalStateException(rows.size() + " rows instead of 1: " + sql + " " + List.of(values));
        }
        return rows.get(0);
    }

    /** The only value of the first row, "" for NULL or no row. */
    public static String value(String sql, Object... values) {
        List<Map<String, String>> rows = rows(sql, values);
        return rows.isEmpty() ? "" : rows.get(0).values().iterator().next();
    }

    public static int count(String table, String where, Object... values) {
        return Integer.parseInt(value("select count(*) from " + table + " where " + where, values));
    }

    /** An account from the time before the password rules; the application itself no longer makes one. */
    @Step("The account {userId} has a password from before the rules")
    public static void giveOldPassword(int userId) {
        try (Connection connection = DriverManager.getConnection(GlobalConstants.DB_URL, GlobalConstants.DB_USERNAME, GlobalConstants.DB_PASSWORD);
             PreparedStatement statement = connection.prepareStatement("update ohrm_user set user_password = ? where id = ?")) {
            statement.setString(1, OLD_PASSWORD_HASH);
            statement.setInt(2, userId);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("The password of the account " + userId + " was not changed", e);
        }
    }

    private static List<Map<String, String>> query(String sql, Object... values) {
        try (Connection connection = DriverManager.getConnection(GlobalConstants.DB_URL, GlobalConstants.DB_USERNAME,
                GlobalConstants.DB_PASSWORD)) {
            connection.setReadOnly(true);
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                for (int i = 0; i < values.length; i++) {
                    statement.setObject(i + 1, values[i]);
                }
                List<Map<String, String>> rows = new ArrayList<>();
                try (ResultSet result = statement.executeQuery()) {
                    while (result.next()) {
                        Map<String, String> row = new LinkedHashMap<>();
                        for (int column = 1; column <= result.getMetaData().getColumnCount(); column++) {
                            String text = result.getString(column);
                            row.put(result.getMetaData().getColumnLabel(column), text == null ? "" : text);
                        }
                        rows.add(row);
                    }
                }
                log.debug("{} rows of {}", rows.size(), sql);
                return rows;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("The database refused: " + sql, e);
        }
    }
}
