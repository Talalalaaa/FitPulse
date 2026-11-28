package com.fitpulse.database;

import com.fitpulse.Config;
import com.fitpulse.model.GymMember;
import com.fitpulse.model.RegularMember;
import com.fitpulse.model.StudentMember;
import com.fitpulse.model.VIPMember;

import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {

    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE;
    private static boolean dbAvailable = true;

    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("[!] SQLite JDBC driver not found on classpath.");
            dbAvailable = false;
        }
    }

    public static void initialize() {
        if (!dbAvailable) return;
        String membersSql = """
            CREATE TABLE IF NOT EXISTS members (
                member_id   TEXT PRIMARY KEY,
                name        TEXT NOT NULL,
                tier        TEXT NOT NULL,
                status      TEXT NOT NULL,
                balance     REAL DEFAULT 0,
                expiration  TEXT,
                monthly_fee REAL,
                has_trainer INTEGER DEFAULT 0,
                school_id   TEXT
            )
            """;
        String checkinsSql = """
            CREATE TABLE IF NOT EXISTS checkins (
                id           INTEGER PRIMARY KEY AUTOINCREMENT,
                member_id    TEXT NOT NULL,
                checkin_time TEXT,
                recorded_at  TEXT DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (member_id) REFERENCES members(member_id)
            )
            """;
        try (Connection conn = DriverManager.getConnection(Config.DB_URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute(membersSql);
            stmt.execute(checkinsSql);
        } catch (SQLException e) {
            System.err.println("[!] DB init error (running in-memory only): " + e.getMessage());
            dbAvailable = false;
        }
    }

    public static boolean saveMember(GymMember m) {
        if (!dbAvailable) return false;
        String sql = """
            INSERT OR REPLACE INTO members
            (member_id, name, tier, status, balance, expiration, monthly_fee, has_trainer, school_id)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection conn = DriverManager.getConnection(Config.DB_URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getMemberId());
            ps.setString(2, m.getName());
            ps.setString(3, m.getMembershipTier());
            ps.setString(4, m.getStatus());
            ps.setDouble(5, m.getBalance());
            ps.setString(6, m.getExpirationDate() != null
                    ? m.getExpirationDate().format(ISO) : null);

            double fee = m.calculateMonthlyDues();
            int hasTrainer = 0;
            String schoolId = null;
            if (m instanceof VIPMember vip) {
                hasTrainer = vip.isHasPersonalTrainer() ? 1 : 0;
            } else if (m instanceof StudentMember stu) {
                schoolId = stu.getSchoolId();
            }
            ps.setDouble(7, fee);
            ps.setInt(8, hasTrainer);
            ps.setString(9, schoolId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public static List<GymMember> loadAllMembers() {
        List<GymMember> list = new ArrayList<>();
        if (!dbAvailable) return list;
        String sql = "SELECT * FROM members ORDER BY member_id";
        try (Connection conn = DriverManager.getConnection(Config.DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                GymMember m = reconstruct(rs);
                if (m != null) list.add(m);
            }
        } catch (SQLException e) {
            System.err.println("[!] loadAllMembers error: " + e.getMessage());
        }
        return list;
    }

    private static GymMember reconstruct(ResultSet rs) throws SQLException {
        String id = rs.getString("member_id");
        String name = rs.getString("name");
        String tier = rs.getString("tier");
        String status = rs.getString("status");
        double balance = rs.getDouble("balance");
        String expStr = rs.getString("expiration");
        double fee = rs.getDouble("monthly_fee");
        boolean hasTrainer = rs.getInt("has_trainer") == 1;
        String schoolId = rs.getString("school_id");

        GymMember m;
        switch (tier.toUpperCase()) {
            case "VIP" -> m = new VIPMember(id, name, hasTrainer);
            case "STUDENT" -> m = new StudentMember(id, name, schoolId != null ? schoolId : "");
            default -> m = new RegularMember(id, name, fee > 0 ? fee : Config.FEE_REGULAR);
        }
        m.setStatus(status);
        m.setBalance(balance);
        if (expStr != null && !expStr.isBlank()) {
            try {
                m.setExpirationDate(LocalDate.parse(expStr, ISO));
            } catch (Exception ignored) {
                m.setExpirationDate(expStr);
            }
        }
        m.refreshStatusFromDate();
        return m;
    }

    public static void logCheckIn(String memberId, String checkInTime) {
        if (!dbAvailable) return;
        String sql = "INSERT INTO checkins (member_id, checkin_time) VALUES (?, ?)";
        try (Connection conn = DriverManager.getConnection(Config.DB_URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, memberId);
            ps.setString(2, checkInTime);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[!] logCheckIn error: " + e.getMessage());
        }
    }

    public static int getTotalCheckIns() {
        if (!dbAvailable) return 0;
        try (Connection conn = DriverManager.getConnection(Config.DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM checkins")) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            // ignore
        }
        return 0;
    }

    public static boolean deleteMember(String memberId) {
        if (!dbAvailable) return false;
        String sql = "DELETE FROM members WHERE member_id = ?";
        try (Connection conn = DriverManager.getConnection(Config.DB_URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, memberId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }
}
