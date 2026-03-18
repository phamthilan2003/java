package com.example.scoremanager.dao;

import com.example.scoremanager.model.Student;
import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAOSQLite implements StudentDAOInterface {
    private final String url;

    public StudentDAOSQLite(String dbFilePath) {
        this.url = "jdbc:sqlite:" + dbFilePath;
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url);
    }

    private void ensureTable() throws SQLException {
        try (Connection c = connect(); Statement s = c.createStatement()) {
            s.execute("CREATE TABLE IF NOT EXISTS students (id TEXT PRIMARY KEY, name TEXT, subject TEXT, score REAL)");
        }
    }

    private void ensureHistoryTable() throws SQLException {
        try (Connection c = connect(); Statement s = c.createStatement()) {
            s.execute("CREATE TABLE IF NOT EXISTS students_history (hid INTEGER PRIMARY KEY AUTOINCREMENT, ts TEXT, data TEXT)");
        }
    }

    @Override
    public List<Student> loadAll() throws IOException {
        List<Student> out = new ArrayList<>();
        try {
            ensureTable();
            try (Connection c = connect(); PreparedStatement ps = c.prepareStatement("SELECT id,name,subject,score FROM students")) {
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Student s = new Student();
                        s.setId(rs.getString(1));
                        s.setName(rs.getString(2));
                        s.setSubject(rs.getString(3));
                        s.setScore(rs.getDouble(4));
                        out.add(s);
                    }
                }
            }
        } catch (SQLException e) {
            throw new IOException(e);
        }
        return out;
    }

    @Override
    public void saveAll(List<Student> students) throws IOException {
        try {
            ensureTable();
            ensureHistoryTable();
            try (Connection c = connect()) {
                c.setAutoCommit(false);
                // save current snapshot into history
                try (PreparedStatement ps = c.prepareStatement("SELECT id,name,subject,score FROM students")) {
                    StringBuilder sb = new StringBuilder();
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            String line = escapeForCsv(rs.getString(1)) + "," + escapeForCsv(rs.getString(2)) + "," + escapeForCsv(rs.getString(3)) + "," + rs.getDouble(4);
                            if (sb.length() > 0) sb.append("\n");
                            sb.append(line);
                        }
                    }
                    if (sb.length() > 0) {
                        try (PreparedStatement hist = c.prepareStatement("INSERT INTO students_history (ts,data) VALUES (datetime('now'),?)")) {
                            hist.setString(1, sb.toString());
                            hist.executeUpdate();
                        }
                    }
                }

                try (PreparedStatement del = c.prepareStatement("DELETE FROM students")) {
                    del.executeUpdate();
                }
                try (PreparedStatement ins = c.prepareStatement("INSERT INTO students (id,name,subject,score) VALUES (?,?,?,?)")) {
                    for (Student s : students) {
                        ins.setString(1, s.getId());
                        ins.setString(2, s.getName());
                        ins.setString(3, s.getSubject());
                        ins.setDouble(4, s.getScore());
                        ins.addBatch();
                    }
                    ins.executeBatch();
                }
                c.commit();
            }
        } catch (SQLException e) {
            throw new IOException(e);
        }
    }

    private static String escapeForCsv(String v) {
        if (v == null) return "";
        if (v.contains(",") || v.contains("\"") || v.contains("\n")) {
            return "\"" + v.replace("\"", "\"\"") + "\"";
        }
        return v;
    }

    @Override
    public List<StudentDAOInterface.HistoryEntry> getHistory() throws IOException {
        List<StudentDAOInterface.HistoryEntry> out = new ArrayList<>();
        try {
            ensureHistoryTable();
            try (Connection c = connect(); PreparedStatement ps = c.prepareStatement("SELECT hid,ts FROM students_history ORDER BY hid DESC")) {
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        out.add(new StudentDAOInterface.HistoryEntry(rs.getLong(1), rs.getString(2)));
                    }
                }
            }
        } catch (SQLException e) {
            throw new IOException(e);
        }
        return out;
    }

    @Override
    public void restoreHistory(long id) throws IOException {
        try {
            ensureTable();
            ensureHistoryTable();
            try (Connection c = connect(); PreparedStatement ps = c.prepareStatement("SELECT data FROM students_history WHERE hid = ?")) {
                ps.setLong(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) throw new IOException("History entry not found: " + id);
                    String data = rs.getString(1);
                    // parse CSV lines and replace students table
                    List<Student> parsed = new ArrayList<>();
                    String[] lines = data.split("\\n");
                    for (String l : lines) {
                        Student s = Student.fromCSV(l);
                        if (s != null) parsed.add(s);
                    }
                    c.setAutoCommit(false);
                    try (PreparedStatement del = c.prepareStatement("DELETE FROM students")) { del.executeUpdate(); }
                    try (PreparedStatement ins = c.prepareStatement("INSERT INTO students (id,name,subject,score) VALUES (?,?,?,?)")) {
                        for (Student s : parsed) {
                            ins.setString(1, s.getId());
                            ins.setString(2, s.getName());
                            ins.setString(3, s.getSubject());
                            ins.setDouble(4, s.getScore());
                            ins.addBatch();
                        }
                        ins.executeBatch();
                    }
                    c.commit();
                }
            }
        } catch (SQLException e) {
            throw new IOException(e);
        }
    }

    @Override
    public void deleteHistory(long id) throws IOException {
        try {
            ensureHistoryTable();
            try (Connection c = connect(); PreparedStatement ps = c.prepareStatement("DELETE FROM students_history WHERE hid = ?")) {
                ps.setLong(1, id);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new IOException(e);
        }
    }
}
