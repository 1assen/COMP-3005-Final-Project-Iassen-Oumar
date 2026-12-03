package fitnessclub;

import java.sql.*;



public class fitnessclub {
    private static final String DB_URL = "jdbc:postgresql://Localhost:5432/Final Project";
    private static final String DB_USER = "postgres";
    private static final String DB_PASSWORD = "postgrespw";


        

    public void testFunc(){
        System.out.println("test function");
    }
    

    public void getAllMembers(){
        String query = "SELECT first_name, last_name, member_id FROM member";

        try (Connection conn=DriverManager.getConnection(DB_URL,DB_USER,DB_PASSWORD);
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query)) {
                while (rs.next()) {
                    System.out.println("First Name: " + rs.getString("first_name"));
                    System.out.println("Last Name: " + rs.getString("last_name"));
                    System.out.println("Member ID: " + rs.getInt("member_id"));
                
             
                }
            }    
        catch (SQLException e) {
            e.printStackTrace();
            }
    
        
    }
    public void registerTrainer(String firstName, String lastName, String email, String phone) {
        String query = "INSERT INTO trainer (first_name, last_name, email, phone) VALUES (?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, firstName);
            pstmt.setString(2, lastName);
            pstmt.setString(3, email);
            pstmt.setString(4, phone);

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Trainer registered successfully.");
            } else {
                System.out.println("Failed to register trainer.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

    }


    public void registerAdmin(String firstName, String lastName, String email, String phone) {
        String query = "INSERT INTO admin_staff (first_name, last_name, email, phone) VALUES (?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, firstName);
            pstmt.setString(2, lastName);
            pstmt.setString(3, email);
            pstmt.setString(4, phone);

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Trainer registered successfully.");
            } else {
                System.out.println("Failed to register trainer.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

    }



    public void registerMember(String firstName, String lastName, String email, String phone, String date_of_birth, String gender) {
        String query = "INSERT INTO member (first_name, last_name, email, phone, date_of_birth, gender) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, firstName);
            pstmt.setString(2, lastName);
            pstmt.setString(3, email);
            pstmt.setString(4, phone);
            pstmt.setDate(5, Date.valueOf(date_of_birth));
            pstmt.setString(6, gender);

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Member registered successfully.");
            } else {
                System.out.println("Failed to register member.");
            }
        

        }
        catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void editMember(){}

    public void healthEntry(java.sql.Timestamp recordedAt, int member_id, double height, double weight_kgs, double body_fat_pct, int heart_rate){
        String query = "INSERT INTO health_entry (recorded_at, member_id, height, weight_kgs, body_fat_pct, heart_rate) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setTimestamp(1, recordedAt);
            pstmt.setInt(2, member_id);
            pstmt.setDouble(3, height);
            pstmt.setDouble(4, weight_kgs);
            pstmt.setDouble(5, body_fat_pct);
            pstmt.setInt(6, heart_rate);

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Health entry added successfully.");
            } else {
                System.out.println("Failed to add health entry.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void health_history(int member_id){
        String query = "SELECT recorded_at, heart_rate, body_fat_pct, height, weight_kgs "
        + "FROM health_entry WHERE member_id = ?";


        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, member_id);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    System.out.println("Entry Time: " + rs.getString("recorded_at"));
                    System.out.println("Heart Rate: " + rs.getString("heart_rate"));
                    System.out.println("Body Fat Percentage: " + rs.getInt("body_fat_pct"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
