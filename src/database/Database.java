package database;

import java.io.Console;
import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.sql.*;
import java.util.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

// Stores project data in the MySQL health_monitoring database.
public class Database {
    private final Map<String, Table> tables = new LinkedHashMap<>();
    private final Connection connection;

    public Database(List<Table> list) throws IOException, SQLException {
        list.forEach(t -> tables.put(t.name(), t));

        String user = System.getenv("MYSQL_USER");
        if (user == null || user.isBlank()) user = "root";
        String password = System.getenv("MYSQL_PASSWORD");
        if (password == null) {
            Console console = System.console();
            if (console == null)
                throw new IllegalStateException("Set MYSQL_PASSWORD or start the app from run.bat so it can prompt for your MySQL password.");
            char[] entered = console.readPassword("MySQL password for %s: ", user);
            password = entered == null ? "" : new String(entered);
            if (entered != null) Arrays.fill(entered, '\0');
        }

        String url = "jdbc:mysql://127.0.0.1:3306/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
        connection = DriverManager.getConnection(url, user, password);
        try (Statement st = connection.createStatement()) {
            st.execute("CREATE DATABASE IF NOT EXISTS `health_monitoring` CHARACTER SET utf8mb4");
            st.execute("USE `health_monitoring`");
            // Creates any missing project tables on startup.
            for (String sql : Files.readString(Path.of("database/schema.sql")).split(";"))
                if (!sql.isBlank()) st.execute(sql);
        }
    }

    public Collection<Table> tables() { return tables.values(); }

    public Table table(String name) {
        Table t = tables.get(name);
        if (t == null) throw new IllegalArgumentException("Unknown table");
        return t;
    }

    public synchronized List<Map<String, String>> rows(Table t) throws SQLException {
        List<Map<String, String>> rows = new ArrayList<>();
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM " + quoteIdentifier(t.name()) + " ORDER BY " + quoteIdentifier(t.key()))) {
            ResultSetMetaData meta = rs.getMetaData();
            while (rs.next()) {
                Map<String, String> row = new LinkedHashMap<>();
                for (int i = 1; i <= meta.getColumnCount(); i++)
                    row.put(meta.getColumnName(i), Objects.toString(rs.getString(i), ""));
                rows.add(row);
            }
        }
        return rows;
    }

    public synchronized void add(Table t, Map<String, String> input) throws SQLException {
        List<String> columns = new ArrayList<>();
        List<String> values = new ArrayList<>();
        for (Table.Field f : t.fields()) {
            String value = input.getOrDefault(f.name(), "").trim();
            if (value.isEmpty() && !f.optional())
                throw new IllegalArgumentException(f.name() + " is required");
            if (f.type().equals("password")) value = hash(value);
            columns.add(quoteIdentifier(f.name()));
            values.add(value.isEmpty() ? null : value);
        }
        String sql = "INSERT INTO " + quoteIdentifier(t.name()) + " (" + String.join(", ", columns) + ") VALUES ("
                + String.join(", ", Collections.nCopies(columns.size(), "?")) + ")";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (int i = 0; i < values.size(); i++) ps.setString(i + 1, values.get(i));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw friendly(e, "A selected ID does not exist");
        }
    }

    public synchronized void update(Table t, String id, Map<String, String> input) throws SQLException {
        List<String> columns = new ArrayList<>();
        List<String> values = new ArrayList<>();
        for (Table.Field f : t.fields()) {
            String value = input.getOrDefault(f.name(), "").trim();
            boolean password = f.type().equals("password");
            if (password && value.isEmpty()) continue;
            if (value.isEmpty() && !f.optional())
                throw new IllegalArgumentException(f.name() + " is required");
            if (password) value = hash(value);
            columns.add(quoteIdentifier(f.name()) + " = ?");
            values.add(value.isEmpty() ? null : value);
        }
        String sql = "UPDATE " + quoteIdentifier(t.name()) + " SET " + String.join(", ", columns)
                + " WHERE " + quoteIdentifier(t.key()) + " = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (int i = 0; i < values.size(); i++) ps.setString(i + 1, values.get(i));
            ps.setString(values.size() + 1, id);
            if (ps.executeUpdate() == 0) throw new IllegalArgumentException("Record not found");
        } catch (SQLException e) {
            throw friendly(e, "A selected ID does not exist");
        }
    }

    public synchronized void delete(Table t, String id) throws SQLException {
        String sql = "DELETE FROM " + quoteIdentifier(t.name()) + " WHERE " + quoteIdentifier(t.key()) + " = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw friendly(e, "Cannot delete: this record is used in another table");
        }
    }

    private static String quoteIdentifier(String name) {
        return "`" + name.replace("`", "``") + "`";
    }

    private static SQLException friendly(SQLException e, String message) {
        if (String.valueOf(e.getMessage()).toLowerCase(Locale.ROOT).contains("foreign key"))
            throw new IllegalArgumentException(message);
        return e;
    }

    public static Map<String, String> decode(String line) {
        Map<String, String> map = new LinkedHashMap<>();
        for (String pair : line.split("&")) {
            String[] p = pair.split("=", 2);
            if (p.length == 2) map.put(p[0], URLDecoder.decode(p[1], StandardCharsets.UTF_8));
        }
        return map;
    }

    // Passwords are hashed before they are stored.
    private static String hash(String password) {
        try {
            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);
            KeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 210_000, 256);
            byte[] key = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(key);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}