package fitnessclub;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class TrainerFunctions {
    //DATABASE CONNECTION
    private static final String DB_URL = "jdbc:postgresql://localhost:5432/Final Project";
    private static final String DB_USER = "postgres";
    private static final String DB_PASSWORD = "postgrespw";

    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    //INPUT HELPERS
    private static String readLine(Scanner sc, String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    private static int readInt(Scanner sc, String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readLine(sc, prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private static LocalDate readDate(Scanner sc, String prompt) {
        while (true) {
            try {
                return LocalDate.parse(readLine(sc, prompt));
            } catch (DateTimeParseException e) {
                System.out.println("Please use the format YYYY-MM-DD, e.g. 2026-12-07");
            }
        }
    }

    private static LocalTime readTime(Scanner sc, String prompt) {
        while (true) {
            try {
                return LocalTime.parse(readLine(sc, prompt));
            } catch (DateTimeParseException e) {
                System.out.println("Please use the format HH:MM, e.g. 09:30");
            }
        }
    }

    private static boolean readYesNo(Scanner sc, String prompt) {
        while (true) {
            String s = readLine(sc, prompt).toLowerCase();
            if (s.equals("y") || s.equals("yes")) return true;
            if (s.equals("n") || s.equals("no")) return false;
            System.out.println("Please type y or n.");
        }
    }

    //SET AVAILABILITY
    public void setAvailability(int trainerId, LocalDate date, LocalTime start, LocalTime end, boolean recurring) {
        if (!end.isAfter(start)) {
            System.out.println("Error: end time must be after start time.");
            return;
        }

        String overlapQuery =
            "SELECT availability_id, day_of_week, start_time::time AS s, end_time::time AS e, is_recurring " +
            "FROM trainer_availability a " +
            "WHERE a.trainer_id = ? " +
            "  AND a.start_time::time < ? AND ? < a.end_time::time " +
            "  AND ( ((a.is_recurring OR ?) AND EXTRACT(DOW FROM a.day_of_week) = EXTRACT(DOW FROM ?::date)) " +
            "        OR a.day_of_week = ?::date )";

        String insertQuery =
            "INSERT INTO trainer_availability (trainer_id, day_of_week, start_time, end_time, is_recurring) " +
            "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(overlapQuery)) {
                ps.setInt(1, trainerId);
                ps.setObject(2, end);
                ps.setObject(3, start);
                ps.setBoolean(4, recurring);
                ps.setObject(5, date);
                ps.setObject(6, date);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("Error: this overlaps an existing slot (#" + rs.getInt("availability_id")
                            + ", " + rs.getString("s") + "-" + rs.getString("e")
                            + (rs.getBoolean("is_recurring") ? ", weekly" : ", on " + rs.getString("day_of_week")) + ").");
                        return;
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(insertQuery)) {
                ps.setInt(1, trainerId);
                ps.setObject(2, date);
                ps.setObject(3, LocalDateTime.of(date, start));
                ps.setObject(4, LocalDateTime.of(date, end));
                ps.setBoolean(5, recurring);
                ps.executeUpdate();
                System.out.println("Availability added: " + (recurring ? "every " + date.getDayOfWeek() : "on " + date)
                    + " " + start + "-" + end + ".");
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    //VIEW AVAILABILITY
    public void viewAvailability(int trainerId) {
        String query =
            "SELECT availability_id, is_recurring, day_of_week, " +
            "       TRIM(TO_CHAR(day_of_week, 'Day')) AS weekday, start_time::time AS s, end_time::time AS e " +
            "FROM trainer_availability WHERE trainer_id = ? " +
            "ORDER BY is_recurring DESC, EXTRACT(DOW FROM day_of_week), start_time::time";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, trainerId);
            try (ResultSet rs = ps.executeQuery()) {
                System.out.println("\n--- Availability for trainer " + trainerId + " ---");
                boolean any = false;
                while (rs.next()) {
                    any = true;
                    String when = rs.getBoolean("is_recurring")
                        ? "Every " + rs.getString("weekday")
                        : "Only on " + rs.getString("day_of_week");
                    System.out.printf("#%-3d %-20s %s - %s%n", rs.getInt("availability_id"), when,
                        rs.getString("s"), rs.getString("e"));
                }
                if (!any) System.out.println("No availability set.");
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    //SCHEDULE VIEW
    public void viewSchedule(int trainerId) {
        String query =
            "SELECT 'PT Session' AS type, p.session_id AS id, " +
            "       m.first_name || ' ' || m.last_name AS details, r.room_name, p.start_time, p.end_time " +
            "FROM pt_session p " +
            "JOIN member m ON m.member_id = p.member_id " +
            "JOIN room r   ON r.room_id   = p.room_id " +
            "WHERE p.trainer_id = ? AND p.start_time >= NOW() AND p.status = 'scheduled' " +
            "UNION ALL " +
            "SELECT 'Group Class', g.class_id, " +
            "       g.class_name || ' (' || (SELECT COUNT(*) FROM registers_for rf WHERE rf.class_id = g.class_id) " +
            "                    || '/' || g.max_capacity || ' registered)', " +
            "       r.room_name, g.start_time, g.end_time " +
            "FROM group_class g JOIN room r ON r.room_id = g.room_id " +
            "WHERE g.trainer_id = ? AND g.start_time >= NOW() AND g.class_status = 'scheduled' " +
            "ORDER BY start_time";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, trainerId);
            ps.setInt(2, trainerId);
            try (ResultSet rs = ps.executeQuery()) {
                System.out.println("\n--- Upcoming schedule for trainer " + trainerId + " ---");
                boolean any = false;
                while (rs.next()) {
                    any = true;
                    System.out.printf("%-12s #%-3d %-16s %s -> %s  %s%n",
                        rs.getString("type"), rs.getInt("id"), rs.getString("room_name"),
                        rs.getTimestamp("start_time").toLocalDateTime(),
                        rs.getTimestamp("end_time").toLocalDateTime().toLocalTime(),
                        rs.getString("details"));
                }
                if (!any) System.out.println("No upcoming sessions or classes.");
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    //MEMBER LOOKUP (read only, only this trainer's clients)
    public void lookupMember(int trainerId, String name) {
        String query =
            "SELECT m.member_id, m.first_name, m.last_name, " +
            "       DATE_PART('year', AGE(m.date_of_birth))::int AS age, " +
            "       g.goal_type, g.target_value, g.target_date, " +
            "       h.recorded_at, h.weight_kgs, h.heart_rate, h.body_fat_pct " +
            "FROM member m " +
            "LEFT JOIN LATERAL (SELECT * FROM fitness_goal fg WHERE fg.member_id = m.member_id " +
            "                   AND fg.status = 'active' ORDER BY fg.start_date DESC LIMIT 1) g ON TRUE " +
            "LEFT JOIN LATERAL (SELECT * FROM health_entry he WHERE he.member_id = m.member_id " +
            "                   ORDER BY he.recorded_at DESC LIMIT 1) h ON TRUE " +
            "WHERE (m.first_name ILIKE ? OR m.last_name ILIKE ? " +
            "       OR (m.first_name || ' ' || m.last_name) ILIKE ?) " +
            "  AND m.member_id IN (SELECT member_id FROM pt_session WHERE trainer_id = ? " +
            "                      UNION " +
            "                      SELECT rf.member_id FROM registers_for rf " +
            "                      JOIN group_class gc ON gc.class_id = rf.class_id WHERE gc.trainer_id = ?) " +
            "ORDER BY m.last_name, m.first_name";

        String pattern = "%" + name.trim() + "%";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setInt(4, trainerId);
            ps.setInt(5, trainerId);
            try (ResultSet rs = ps.executeQuery()) {
                boolean any = false;
                while (rs.next()) {
                    any = true;
                    System.out.println("\nMember #" + rs.getInt("member_id") + ": "
                        + rs.getString("first_name") + " " + rs.getString("last_name")
                        + " (age " + rs.getInt("age") + ")");
                    if (rs.getString("goal_type") != null) {
                        System.out.println("  Current goal : " + rs.getString("goal_type") + " -> "
                            + rs.getDouble("target_value") + " by " + rs.getString("target_date"));
                    } else {
                        System.out.println("  Current goal : none");
                    }
                    if (rs.getTimestamp("recorded_at") != null) {
                        System.out.println("  Last metric  : " + rs.getTimestamp("recorded_at").toLocalDateTime()
                            + " | weight " + rs.getDouble("weight_kgs") + " kg"
                            + " | heart rate " + rs.getInt("heart_rate")
                            + " | body fat " + rs.getDouble("body_fat_pct") + "%");
                    } else {
                        System.out.println("  Last metric  : none recorded");
                    }
                }
                if (!any) System.out.println("No matching member among your clients.");
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    //TRAINER MENU
    public void menu(Scanner sc) {
        menu(sc, readInt(sc, "Enter your trainer ID: "));
    }

    public void menu(Scanner sc, int trainerId) {
        while (true) {
            System.out.println("\n===== TRAINER MENU (trainer " + trainerId + ") =====");
            System.out.println("1. Add availability");
            System.out.println("2. View my availability");
            System.out.println("3. View my upcoming schedule");
            System.out.println("4. Look up a member");
            System.out.println("0. Back");
            int choice = readInt(sc, "Choose: ");
            switch (choice) {
                case 1 -> {
                    LocalDate date = readDate(sc, "Date (YYYY-MM-DD) - for a weekly slot, any date on that weekday: ");
                    LocalTime start = readTime(sc, "Start time (HH:MM): ");
                    LocalTime end = readTime(sc, "End time (HH:MM): ");
                    boolean recurring = readYesNo(sc, "Repeat every week? (y/n): ");
                    setAvailability(trainerId, date, start, end, recurring);
                }
                case 2 -> viewAvailability(trainerId);
                case 3 -> viewSchedule(trainerId);
                case 4 -> lookupMember(trainerId, readLine(sc, "Member name (or part of it): "));
                case 0 -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }
}