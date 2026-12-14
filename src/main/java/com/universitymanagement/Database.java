package com.universitymanagement;

import java.sql.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

public final class Database {
    private static final String URL = "jdbc:sqlite:data/university_management.db";
    private Database() {}

    public static Connection connect() throws SQLException {
        Connection c = DriverManager.getConnection(URL);
        try (Statement s = c.createStatement()) {
            s.execute("PRAGMA foreign_keys = ON");
        }
        return c;
    }

    public static void initialize() {
        try {
            Files.createDirectories(Path.of("data"));
            try (Connection c = connect(); Statement s = c.createStatement()) {
                s.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS users (
                      id INTEGER PRIMARY KEY AUTOINCREMENT,
                      username TEXT NOT NULL UNIQUE,
                      password_hash TEXT NOT NULL,
                      role TEXT NOT NULL DEFAULT 'ADMIN'
                    )""");
                s.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS students (
                      id INTEGER PRIMARY KEY AUTOINCREMENT,
                      student_no TEXT NOT NULL UNIQUE,
                      full_name TEXT NOT NULL,
                      email TEXT, phone TEXT, department TEXT, year_level TEXT,
                      created_at TEXT DEFAULT CURRENT_TIMESTAMP
                    )""");
                s.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS lecturers (
                      id INTEGER PRIMARY KEY AUTOINCREMENT,
                      lecturer_no TEXT NOT NULL UNIQUE,
                      full_name TEXT NOT NULL,
                      email TEXT, phone TEXT, department TEXT
                    )""");
                s.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS courses (
                      id INTEGER PRIMARY KEY AUTOINCREMENT,
                      course_code TEXT NOT NULL UNIQUE,
                      course_name TEXT NOT NULL,
                      credits INTEGER DEFAULT 3,
                      department TEXT,
                      lecturer_id INTEGER,
                      FOREIGN KEY(lecturer_id) REFERENCES lecturers(id) ON DELETE SET NULL
                    )""");
                s.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS enrollments (
                      id INTEGER PRIMARY KEY AUTOINCREMENT,
                      student_id INTEGER NOT NULL,
                      course_id INTEGER NOT NULL,
                      semester TEXT NOT NULL,
                      enrolled_on TEXT,
                      FOREIGN KEY(student_id) REFERENCES students(id) ON DELETE CASCADE,
                      FOREIGN KEY(course_id) REFERENCES courses(id) ON DELETE CASCADE,
                      UNIQUE(student_id, course_id, semester)
                    )""");
                s.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS attendance (
                      id INTEGER PRIMARY KEY AUTOINCREMENT,
                      student_id INTEGER NOT NULL,
                      course_id INTEGER NOT NULL,
                      attendance_date TEXT NOT NULL,
                      status TEXT NOT NULL,
                      FOREIGN KEY(student_id) REFERENCES students(id) ON DELETE CASCADE,
                      FOREIGN KEY(course_id) REFERENCES courses(id) ON DELETE CASCADE
                    )""");
                s.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS results (
                      id INTEGER PRIMARY KEY AUTOINCREMENT,
                      student_id INTEGER NOT NULL,
                      course_id INTEGER NOT NULL,
                      assessment TEXT NOT NULL,
                      marks REAL,
                      grade TEXT,
                      FOREIGN KEY(student_id) REFERENCES students(id) ON DELETE CASCADE,
                      FOREIGN KEY(course_id) REFERENCES courses(id) ON DELETE CASCADE
                    )""");
                s.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS payments (
                      id INTEGER PRIMARY KEY AUTOINCREMENT,
                      student_id INTEGER NOT NULL,
                      amount REAL NOT NULL,
                      payment_date TEXT NOT NULL,
                      payment_type TEXT,
                      status TEXT DEFAULT 'PAID',
                      reference_no TEXT,
                      FOREIGN KEY(student_id) REFERENCES students(id) ON DELETE CASCADE
                    )""");
                try (PreparedStatement p = c.prepareStatement(
                        "INSERT OR IGNORE INTO users(username,password_hash,role) VALUES(?,?,?)")) {
                    p.setString(1, "admin");
                    p.setString(2, hash("admin123"));
                    p.setString(3, "ADMIN");
                    p.executeUpdate();
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Could not initialize database: " + e.getMessage(), e);
        }
    }

    public static String hash(String value) throws Exception {
        byte[] bytes = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
        StringBuilder out = new StringBuilder();
        for (byte b : bytes) out.append(String.format("%02x", b));
        return out.toString();
    }

    public static boolean authenticate(String username, String password) {
        try (Connection c = connect();
             PreparedStatement p = c.prepareStatement("SELECT password_hash FROM users WHERE username=?")) {
            p.setString(1, username.trim());
            try (ResultSet r = p.executeQuery()) {
                return r.next() && r.getString(1).equals(hash(password));
            }
        } catch (Exception e) {
            return false;
        }
    }
}
