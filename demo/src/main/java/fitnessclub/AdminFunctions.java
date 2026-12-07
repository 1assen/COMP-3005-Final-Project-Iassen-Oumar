package fitnessclub;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class AdminFunctions {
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

    private static BigDecimal readMoney(Scanner sc, String prompt) {
        while (true) {
            try {
                return new BigDecimal(readLine(sc, prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter an amount like 49.99");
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

    //CHECKS USED BY ROOM BOOKING AND CLASS MANAGEMENT
    private String roomConflict(Connection conn, int roomId, LocalDateTime start, LocalDateTime end,
                                int excludeClassId, int excludeSessionId) throws SQLException {
        String q =
            "SELECT 'group class #' || class_id || ' (' || class_name || ')' AS what FROM group_class " +
            "WHERE room_id = ? AND class_status <> 'cancelled' AND class_id <> ? " +
            "  AND start_time < ? AND ? < end_time " +
            "UNION ALL " +
            "SELECT 'PT session #' || session_id FROM pt_session " +
            "WHERE room_id = ? AND status <> 'cancelled' AND session_id <> ? " +
            "  AND start_time < ? AND ? < end_time";
        try (PreparedStatement ps = conn.prepareStatement(q)) {
            ps.setInt(1, roomId);    ps.setInt(2, excludeClassId);
            ps.setObject(3, end);    ps.setObject(4, start);
            ps.setInt(5, roomId);    ps.setInt(6, excludeSessionId);
            ps.setObject(7, end);    ps.setObject(8, start);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("what") : null;
            }
        }
    }

    private String trainerConflict(Connection conn, int trainerId, LocalDateTime start, LocalDateTime end,
                                   int excludeClassId, int excludeSessionId) throws SQLException {
        String q =
            "SELECT 'group class #' || class_id || ' (' || class_name || ')' AS what FROM group_class " +
            "WHERE trainer_id = ? AND class_status <> 'cancelled' AND class_id <> ? " +
            "  AND start_time < ? AND ? < end_time " +
            "UNION ALL " +
            "SELECT 'PT session #' || session_id FROM pt_session " +
            "WHERE trainer_id = ? AND status <> 'cancelled' AND session_id <> ? " +
            "  AND start_time < ? AND ? < end_time";
        try (PreparedStatement ps = conn.prepareStatement(q)) {
            ps.setInt(1, trainerId); ps.setInt(2, excludeClassId);
            ps.setObject(3, end);    ps.setObject(4, start);
            ps.setInt(5, trainerId); ps.setInt(6, excludeSessionId);
            ps.setObject(7, end);    ps.setObject(8, start);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("what") : null;
            }
        }
    }

    private boolean trainerAvailable(Connection conn, int trainerId, LocalDateTime start, LocalDateTime end)
            throws SQLException {
        if (!start.toLocalDate().equals(end.toLocalDate())) return false;
        String q =
            "SELECT 1 FROM trainer_availability a " +
            "WHERE a.trainer_id = ? " +
            "  AND ( (a.is_recurring AND EXTRACT(DOW FROM a.day_of_week) = EXTRACT(DOW FROM ?::date)) " +
            "        OR a.day_of_week = ?::date ) " +
            "  AND a.start_time::time <= ?::time AND a.end_time::time >= ?::time";
        try (PreparedStatement ps = conn.prepareStatement(q)) {
            ps.setInt(1, trainerId);
            ps.setObject(2, start.toLocalDate());
            ps.setObject(3, start.toLocalDate());
            ps.setObject(4, start.toLocalTime());
            ps.setObject(5, end.toLocalTime());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private int roomCapacity(Connection conn, int roomId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT capacity FROM room WHERE room_id = ?")) {
            ps.setInt(1, roomId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }

    //ROOM BOOKING
    public void findFreeRooms(LocalDateTime start, LocalDateTime end, int minCapacity) {
        String q =
            "SELECT r.room_id, r.room_name, r.room_type, r.capacity FROM room r " +
            "WHERE r.capacity >= ? " +
            "  AND NOT EXISTS (SELECT 1 FROM group_class g WHERE g.room_id = r.room_id " +
            "                  AND g.class_status <> 'cancelled' AND g.start_time < ? AND ? < g.end_time) " +
            "  AND NOT EXISTS (SELECT 1 FROM pt_session p WHERE p.room_id = r.room_id " +
            "                  AND p.status <> 'cancelled' AND p.start_time < ? AND ? < p.end_time) " +
            "ORDER BY r.capacity";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(q)) {
            ps.setInt(1, minCapacity);
            ps.setObject(2, end); ps.setObject(3, start);
            ps.setObject(4, end); ps.setObject(5, start);
            try (ResultSet rs = ps.executeQuery()) {
                System.out.println("\n--- Free rooms " + start + " to " + end.toLocalTime() + " ---");
                boolean any = false;
                while (rs.next()) {
                    any = true;
                    System.out.printf("Room %d: %-12s %-15s capacity %d%n", rs.getInt("room_id"),
                        rs.getString("room_name"), rs.getString("room_type"), rs.getInt("capacity"));
                }
                if (!any) System.out.println("No free rooms for that time.");
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    public void assignRoomToClass(int classId, int roomId) {
        try (Connection conn = getConnection()) {
            LocalDateTime start, end;
            int capacity;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT start_time, end_time, max_capacity FROM group_class WHERE class_id = ?")) {
                ps.setInt(1, classId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) { System.out.println("Error: class " + classId + " does not exist."); return; }
                    start = rs.getTimestamp("start_time").toLocalDateTime();
                    end = rs.getTimestamp("end_time").toLocalDateTime();
                    capacity = rs.getInt("max_capacity");
                }
            }
            int roomCap = roomCapacity(conn, roomId);
            if (roomCap < 0) { System.out.println("Error: room " + roomId + " does not exist."); return; }
            if (capacity > roomCap) {
                System.out.println("Error: room holds " + roomCap + " people but the class allows " + capacity + ".");
                return;
            }
            String clash = roomConflict(conn, roomId, start, end, classId, -1);
            if (clash != null) {
                System.out.println("Error: room already booked at that time by " + clash + ".");
                return;
            }
            try (PreparedStatement ps = conn.prepareStatement("UPDATE group_class SET room_id = ? WHERE class_id = ?")) {
                ps.setInt(1, roomId);
                ps.setInt(2, classId);
                ps.executeUpdate();
            }
            System.out.println("Class " + classId + " is now in room " + roomId + ".");
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    public void assignRoomToSession(int sessionId, int roomId) {
        try (Connection conn = getConnection()) {
            LocalDateTime start, end;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT start_time, end_time FROM pt_session WHERE session_id = ?")) {
                ps.setInt(1, sessionId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) { System.out.println("Error: session " + sessionId + " does not exist."); return; }
                    start = rs.getTimestamp("start_time").toLocalDateTime();
                    end = rs.getTimestamp("end_time").toLocalDateTime();
                }
            }
            if (roomCapacity(conn, roomId) < 0) { System.out.println("Error: room " + roomId + " does not exist."); return; }
            String clash = roomConflict(conn, roomId, start, end, -1, sessionId);
            if (clash != null) {
                System.out.println("Error: room already booked at that time by " + clash + ".");
                return;
            }
            try (PreparedStatement ps = conn.prepareStatement("UPDATE pt_session SET room_id = ? WHERE session_id = ?")) {
                ps.setInt(1, roomId);
                ps.setInt(2, sessionId);
                ps.executeUpdate();
            }
            System.out.println("PT session " + sessionId + " is now in room " + roomId + ".");
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    //EQUIPMENT MAINTENANCE
    public void logIssue(int equipmentId, int adminId, String description) {
        String insert = "INSERT INTO maintenance_log (equipment_id, admin_id, issue_description, reported_date, repair_status) " +
                        "VALUES (?, ?, ?, CURRENT_DATE, 'reported') RETURNING log_id";
        String update = "UPDATE equipment SET status = 'needs_repair' WHERE equipment_id = ?";
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps1 = conn.prepareStatement(insert);
                 PreparedStatement ps2 = conn.prepareStatement(update)) {
                ps1.setInt(1, equipmentId);
                ps1.setInt(2, adminId);
                ps1.setString(3, description);
                int logId;
                try (ResultSet rs = ps1.executeQuery()) { rs.next(); logId = rs.getInt(1); }
                ps2.setInt(1, equipmentId);
                ps2.executeUpdate();
                conn.commit();
                System.out.println("Issue logged as #" + logId + "; equipment " + equipmentId + " marked as needs_repair.");
            } catch (SQLException e) {
                conn.rollback();
                System.out.println("Error: could not log issue - " + e.getMessage());
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    public void updateRepairStatus(int logId, int adminId, String newStatus) {
        if (!newStatus.equals("in_progress") && !newStatus.equals("resolved")) {
            System.out.println("Error: status must be in_progress or resolved.");
            return;
        }
        String updateLog =
            "UPDATE maintenance_log SET repair_status = ?, admin_id = ?, " +
            "       resolved_date = CASE WHEN ? = 'resolved' THEN CURRENT_DATE ELSE NULL END " +
            "WHERE log_id = ? RETURNING equipment_id";
        String updateEquip = "UPDATE equipment SET status = ? WHERE equipment_id = ?";
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps1 = conn.prepareStatement(updateLog);
                 PreparedStatement ps2 = conn.prepareStatement(updateEquip)) {
                ps1.setString(1, newStatus);
                ps1.setInt(2, adminId);
                ps1.setString(3, newStatus);
                ps1.setInt(4, logId);
                int equipmentId;
                try (ResultSet rs = ps1.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        System.out.println("Error: maintenance log " + logId + " does not exist.");
                        return;
                    }
                    equipmentId = rs.getInt(1);
                }
                ps2.setString(1, newStatus.equals("resolved") ? "operational" : "under_repair");
                ps2.setInt(2, equipmentId);
                ps2.executeUpdate();
                conn.commit();
                System.out.println("Log #" + logId + " is now " + newStatus + " (equipment " + equipmentId + " updated).");
            } catch (SQLException e) {
                conn.rollback();
                System.out.println("Error: " + e.getMessage());
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    public void viewOpenIssues() {
        String q =
            "SELECT ml.log_id, e.equipment_name, r.room_name, e.status AS eq_status, ml.issue_description, " +
            "       ml.reported_date, ml.repair_status, a.first_name || ' ' || a.last_name AS handler " +
            "FROM maintenance_log ml " +
            "JOIN equipment e   ON e.equipment_id = ml.equipment_id " +
            "JOIN room r        ON r.room_id = e.room_id " +
            "JOIN admin_staff a ON a.admin_id = ml.admin_id " +
            "WHERE ml.repair_status <> 'resolved' ORDER BY ml.reported_date";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(q);
             ResultSet rs = ps.executeQuery()) {
            System.out.println("\n--- Open maintenance issues ---");
            boolean any = false;
            while (rs.next()) {
                any = true;
                System.out.printf("#%d %s (%s) [%s] - %s | reported %s | %s | handler: %s%n",
                    rs.getInt("log_id"), rs.getString("equipment_name"), rs.getString("room_name"),
                    rs.getString("eq_status"), rs.getString("issue_description"),
                    rs.getString("reported_date"), rs.getString("repair_status"), rs.getString("handler"));
            }
            if (!any) System.out.println("No open issues.");
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    //CLASS MANAGEMENT
    private String validateClass(Connection conn, int classId, int trainerId, int roomId,
                                 LocalDateTime start, LocalDateTime end, int capacity) throws SQLException {
        if (!end.isAfter(start)) return "end time must be after start time";
        if (capacity <= 0) return "capacity must be more than 0";
        int roomCap = roomCapacity(conn, roomId);
        if (roomCap < 0) return "room " + roomId + " does not exist";
        if (capacity > roomCap) return "room holds only " + roomCap + " people";
        if (!trainerAvailable(conn, trainerId, start, end)) return "trainer " + trainerId + " is not available at that time";
        String t = trainerConflict(conn, trainerId, start, end, classId, -1);
        if (t != null) return "trainer is already busy with " + t;
        String r = roomConflict(conn, roomId, start, end, classId, -1);
        if (r != null) return "room already booked by " + r;
        return null;
    }

    public void createClass(String name, int trainerId, int roomId, int adminId,
                            LocalDateTime start, LocalDateTime end, int capacity) {
        try (Connection conn = getConnection()) {
            String problem = validateClass(conn, -1, trainerId, roomId, start, end, capacity);
            if (problem != null) { System.out.println("Error: " + problem + "."); return; }

            String insert =
                "INSERT INTO group_class (trainer_id, room_id, admin_id, start_time, end_time, max_capacity, " +
                "                         class_date, class_name, class_status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'scheduled') RETURNING class_id";
            try (PreparedStatement ps = conn.prepareStatement(insert)) {
                ps.setInt(1, trainerId);
                ps.setInt(2, roomId);
                ps.setInt(3, adminId);
                ps.setObject(4, start);
                ps.setObject(5, end);
                ps.setInt(6, capacity);
                ps.setObject(7, start.toLocalDate());
                ps.setString(8, name);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    System.out.println("Class '" + name + "' created with ID " + rs.getInt(1) + ".");
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    public void rescheduleClass(int classId, LocalDateTime newStart, LocalDateTime newEnd) {
        try (Connection conn = getConnection()) {
            int trainerId, roomId, capacity;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT trainer_id, room_id, max_capacity, class_status FROM group_class WHERE class_id = ?")) {
                ps.setInt(1, classId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) { System.out.println("Error: class " + classId + " does not exist."); return; }
                    if ("cancelled".equals(rs.getString("class_status"))) {
                        System.out.println("Error: class " + classId + " is cancelled."); return;
                    }
                    trainerId = rs.getInt("trainer_id");
                    roomId = rs.getInt("room_id");
                    capacity = rs.getInt("max_capacity");
                }
            }
            String problem = validateClass(conn, classId, trainerId, roomId, newStart, newEnd, capacity);
            if (problem != null) { System.out.println("Error: " + problem + "."); return; }

            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE group_class SET start_time = ?, end_time = ?, class_date = ? WHERE class_id = ?")) {
                ps.setObject(1, newStart);
                ps.setObject(2, newEnd);
                ps.setObject(3, newStart.toLocalDate());
                ps.setInt(4, classId);
                ps.executeUpdate();
            }
            System.out.println("Class " + classId + " moved to " + newStart + " - " + newEnd.toLocalTime() + ".");
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    public void cancelClass(int classId) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "UPDATE group_class SET class_status = 'cancelled' " +
                 "WHERE class_id = ? AND class_status = 'scheduled'")) {
            ps.setInt(1, classId);
            if (ps.executeUpdate() == 1) System.out.println("Class " + classId + " cancelled.");
            else System.out.println("Error: class " + classId + " does not exist or is not scheduled.");
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    public void viewUpcomingClasses() {
        String q =
            "SELECT g.class_id, g.class_name, t.first_name || ' ' || t.last_name AS trainer, r.room_name, " +
            "       g.start_time, g.end_time, g.class_status, g.max_capacity, " +
            "       (SELECT COUNT(*) FROM registers_for rf WHERE rf.class_id = g.class_id) AS registered " +
            "FROM group_class g " +
            "JOIN trainer t ON t.trainer_id = g.trainer_id " +
            "JOIN room r ON r.room_id = g.room_id " +
            "WHERE g.start_time >= NOW() ORDER BY g.start_time";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(q);
             ResultSet rs = ps.executeQuery()) {
            System.out.println("\n--- Upcoming classes ---");
            boolean any = false;
            while (rs.next()) {
                any = true;
                System.out.printf("#%-3d %-16s %-14s %-10s %s -> %s  %d/%d  [%s]%n",
                    rs.getInt("class_id"), rs.getString("class_name"), rs.getString("trainer"),
                    rs.getString("room_name"), rs.getTimestamp("start_time").toLocalDateTime(),
                    rs.getTimestamp("end_time").toLocalDateTime().toLocalTime(),
                    rs.getInt("registered"), rs.getInt("max_capacity"), rs.getString("class_status"));
            }
            if (!any) System.out.println("No upcoming classes.");
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    //BILLING AND PAYMENT
    public void createBill(int memberId, int adminId, LocalDate dueDate) {
        if (dueDate.isBefore(LocalDate.now())) {
            System.out.println("Error: due date cannot be in the past.");
            return;
        }
        String q = "INSERT INTO bill (member_id, admin_id, issue_date, due_date, status) " +
                   "VALUES (?, ?, CURRENT_DATE, ?, 'pending') RETURNING bill_id";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(q)) {
            ps.setInt(1, memberId);
            ps.setInt(2, adminId);
            ps.setObject(3, dueDate);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                System.out.println("Bill created with ID " + rs.getInt(1) + ". Now add line items to it.");
            }
        } catch (SQLException e) {
            System.out.println("Error: could not create bill - " + e.getMessage());
        }
    }

    public void addLineItem(int billId, String description, String serviceType, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Error: amount must be more than 0.");
            return;
        }
        String q =
            "INSERT INTO bill_line_item (line_no, bill_id, description, service_type, amount) " +
            "SELECT COALESCE(MAX(line_no), 0) + 1, ?, ?, ?, ? FROM bill_line_item WHERE bill_id = ? " +
            "RETURNING line_no";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(q)) {
            ps.setInt(1, billId);
            ps.setString(2, description);
            ps.setString(3, serviceType);
            ps.setBigDecimal(4, amount);
            ps.setInt(5, billId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                System.out.println("Added line " + rs.getInt(1) + " to bill " + billId + ".");
            }
            updateBillStatus(conn, billId);
        } catch (SQLException e) {
            System.out.println("Error: could not add line item - " + e.getMessage());
        }
    }

    public void recordPayment(int billId, BigDecimal amount, String method) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Error: payment must be more than 0.");
            return;
        }
        String balanceQ =
            "SELECT bt.bill_amount - COALESCE((SELECT SUM(amount) FROM payment WHERE bill_id = ?), 0) AS balance " +
            "FROM bill_total bt WHERE bt.bill_id = ?";
        String insert =
            "INSERT INTO payment (bill_id, amount, payment_method, payment_done, status) " +
            "VALUES (?, ?, ?, TRUE, 'completed')";
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try {
                BigDecimal balance;
                try (PreparedStatement ps = conn.prepareStatement(balanceQ)) {
                    ps.setInt(1, billId);
                    ps.setInt(2, billId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            System.out.println("Error: bill " + billId + " does not exist.");
                            return;
                        }
                        balance = rs.getBigDecimal("balance");
                    }
                }
                if (balance.compareTo(BigDecimal.ZERO) <= 0) {
                    conn.rollback();
                    System.out.println("Error: bill " + billId + " is already fully paid.");
                    return;
                }
                if (amount.compareTo(balance) > 0) {
                    conn.rollback();
                    System.out.println("Error: payment of " + amount + " is more than the balance of " + balance + ".");
                    return;
                }
                try (PreparedStatement ps = conn.prepareStatement(insert)) {
                    ps.setInt(1, billId);
                    ps.setBigDecimal(2, amount);
                    ps.setString(3, method);
                    ps.executeUpdate();
                }
                String status = updateBillStatus(conn, billId);
                conn.commit();
                System.out.println("Payment of " + amount + " recorded. Remaining balance: "
                    + balance.subtract(amount) + ". Bill status: " + status + ".");
            } catch (SQLException e) {
                conn.rollback();
                System.out.println("Error: payment not recorded - " + e.getMessage());
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private String updateBillStatus(Connection conn, int billId) throws SQLException {
        String q =
            "UPDATE bill b SET status = CASE " +
            "    WHEN bt.bill_amount > 0 AND paid.total >= bt.bill_amount THEN 'paid' " +
            "    WHEN paid.total > 0 THEN 'partially_paid' " +
            "    ELSE 'pending' END " +
            "FROM bill_total bt, " +
            "     (SELECT COALESCE(SUM(amount), 0) AS total FROM payment WHERE bill_id = ?) paid " +
            "WHERE b.bill_id = ? AND bt.bill_id = b.bill_id " +
            "RETURNING b.status";
        try (PreparedStatement ps = conn.prepareStatement(q)) {
            ps.setInt(1, billId);
            ps.setInt(2, billId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    public void viewBills() {
        String q =
            "SELECT b.bill_id, m.first_name || ' ' || m.last_name AS member, b.due_date, b.status, " +
            "       bt.bill_amount AS total, " +
            "       COALESCE((SELECT SUM(amount) FROM payment p WHERE p.bill_id = b.bill_id), 0) AS paid " +
            "FROM bill b " +
            "JOIN member m ON m.member_id = b.member_id " +
            "JOIN bill_total bt ON bt.bill_id = b.bill_id " +
            "ORDER BY b.bill_id";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(q);
             ResultSet rs = ps.executeQuery()) {
            System.out.println("\n--- Bills ---");
            while (rs.next()) {
                BigDecimal total = rs.getBigDecimal("total");
                BigDecimal paid = rs.getBigDecimal("paid");
                System.out.printf("#%-3d %-16s due %s  total %8s  paid %8s  balance %8s  [%s]%n",
                    rs.getInt("bill_id"), rs.getString("member"), rs.getString("due_date"),
                    total, paid, total.subtract(paid), rs.getString("status"));
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    //ADMIN MENU
    public void menu(Scanner sc) {
        menu(sc, readInt(sc, "Enter your admin ID: "));
    }

    public void menu(Scanner sc, int adminId) {
        while (true) {
            System.out.println("\n===== ADMIN MENU (admin " + adminId + ") =====");
            System.out.println("-- Room booking --");
            System.out.println(" 1. Find free rooms");
            System.out.println(" 2. Assign room to a group class");
            System.out.println(" 3. Assign room to a PT session");
            System.out.println("-- Equipment maintenance --");
            System.out.println(" 4. Log equipment issue");
            System.out.println(" 5. Update repair status");
            System.out.println(" 6. View open issues");
            System.out.println("-- Class management --");
            System.out.println(" 7. Create class");
            System.out.println(" 8. Reschedule class");
            System.out.println(" 9. Cancel class");
            System.out.println("10. View upcoming classes");
            System.out.println("-- Billing --");
            System.out.println("11. Create bill");
            System.out.println("12. Add line item to bill");
            System.out.println("13. Record payment");
            System.out.println("14. View bills");
            System.out.println(" 0. Back");
            int choice = readInt(sc, "Choose: ");
            switch (choice) {
                case 1 -> {
                    LocalDate d = readDate(sc, "Date (YYYY-MM-DD): ");
                    LocalDateTime s = LocalDateTime.of(d, readTime(sc, "Start (HH:MM): "));
                    LocalDateTime e = LocalDateTime.of(d, readTime(sc, "End (HH:MM): "));
                    findFreeRooms(s, e, readInt(sc, "Minimum capacity: "));
                }
                case 2 -> assignRoomToClass(readInt(sc, "Class ID: "), readInt(sc, "Room ID: "));
                case 3 -> assignRoomToSession(readInt(sc, "PT session ID: "), readInt(sc, "Room ID: "));
                case 4 -> logIssue(readInt(sc, "Equipment ID: "), adminId,
                                   readLine(sc, "Describe the issue: "));
                case 5 -> updateRepairStatus(readInt(sc, "Maintenance log ID: "), adminId,
                                   readLine(sc, "New status (in_progress / resolved): "));
                case 6 -> viewOpenIssues();
                case 7 -> {
                    String name = readLine(sc, "Class name: ");
                    int trainer = readInt(sc, "Trainer ID: ");
                    int room = readInt(sc, "Room ID: ");
                    LocalDate d = readDate(sc, "Date (YYYY-MM-DD): ");
                    LocalDateTime s = LocalDateTime.of(d, readTime(sc, "Start (HH:MM): "));
                    LocalDateTime e = LocalDateTime.of(d, readTime(sc, "End (HH:MM): "));
                    int cap = readInt(sc, "Capacity: ");
                    createClass(name, trainer, room, adminId, s, e, cap);
                }
                case 8 -> {
                    int id = readInt(sc, "Class ID: ");
                    LocalDate d = readDate(sc, "New date (YYYY-MM-DD): ");
                    LocalDateTime s = LocalDateTime.of(d, readTime(sc, "New start (HH:MM): "));
                    LocalDateTime e = LocalDateTime.of(d, readTime(sc, "New end (HH:MM): "));
                    rescheduleClass(id, s, e);
                }
                case 9 -> cancelClass(readInt(sc, "Class ID: "));
                case 10 -> viewUpcomingClasses();
                case 11 -> createBill(readInt(sc, "Member ID: "), adminId,
                                      readDate(sc, "Due date (YYYY-MM-DD): "));
                case 12 -> addLineItem(readInt(sc, "Bill ID: "),
                                       readLine(sc, "Description: "),
                                       readLine(sc, "Service type (membership / personal_training / group_class / other): "),
                                       readMoney(sc, "Amount: "));
                case 13 -> recordPayment(readInt(sc, "Bill ID: "),
                                         readMoney(sc, "Amount: "),
                                         readLine(sc, "Method (credit_card / debit_card / cash / e_transfer): "));
                case 14 -> viewBills();
                case 0 -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }
}