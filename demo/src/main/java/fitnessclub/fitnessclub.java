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
                System.out.println("Admin registered successfully.");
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

    //we dont want the user to be able to change member_id that seems like a hazard but everything else is good.
    public void editMember(int member_id, String first_name_new, String last_name_new, String email_new, String phone_new, Date date_of_birth_new, String gender_new){
        //we double check that the member exists as our erorr check!
        String query1 = "SELECT member_id FROM member WHERE member_id = "+member_id;
       
        String query2 ="""
            UPDATE member
            SET first_name = ?, last_name = ?, email = ?, phone = ?, date_of_birth = ?, gender = ?
            WHERE member_id = ?""";
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            PreparedStatement pstmt = conn.prepareStatement(query1);
            PreparedStatement pstmt2 = conn.prepareStatement(query2)) {

                try (ResultSet rs = pstmt.executeQuery()){
                    if (!rs.next()){
                        System.out.println("Member with ID: "+member_id+" not found! Unable to edit");
                        return;
                    }
                }

                pstmt2.setString(1, first_name_new);
                pstmt2.setString(2, last_name_new);
                pstmt2.setString(3, email_new);
                pstmt2.setString(4, phone_new);
                pstmt2.setDate(5, date_of_birth_new);
                pstmt2.setString(6, gender_new);
                pstmt2.setInt(7,member_id);

             int rowsAffected = pstmt2.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Member Edited successfully.");
            } else {
                System.out.println("Failed to Edit Member.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

    } 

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
        System.out.println("Printhing health history for member ID: " + member_id);


        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, member_id);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    System.out.println("Entry Time: " + rs.getString("recorded_at"));
                    System.out.println("Heart Rate: " + rs.getString("heart_rate"));
                    System.out.println("Body Fat Percentage: " + rs.getFloat("body_fat_pct"));
                    System.out.println("Weight: "+ rs.getFloat("weight_kgs"));
                    System.out.println("Height: "+ rs.getFloat("Height"));
                    System.out.println("Heart Rate: "+ rs.getInt("heart_rate"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void add_fitness_goal(int goal_id, int member_id, String goal_type, Date start_date, Date target_date, String status, float target_value){
        String query1 = "SELECT member_id FROM member WHERE member_id = "+member_id;

        System.out.println("Attempting to add goal for member with ID:" + member_id);

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            PreparedStatement pstmt = conn.prepareStatement(query1)) {



                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()==false) {
                        System.out.println("Member with id "+member_id+" not found!");
                        return;
                    
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }

        
        String query2 = " INSERT INTO fitness_goal (goal_id, member_id, goal_type, start_date, target_date, status, target_value) VALUES (?,?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(query2)) {

            pstmt.setInt(1,goal_id); 
            pstmt.setInt(2, member_id);
            pstmt.setString(3, goal_type);
            pstmt.setDate(4, start_date);
            pstmt.setDate(5, target_date);
            pstmt.setString(6, status);
            pstmt.setFloat(7, target_value);

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Fitness Goal added successfully.");
            } else {
                System.out.println("Failed to add Fitness Goal.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }


    }

    public void dasboard(int member_id){
        String query_check = "SELECT * FROM member WHERE member_id = "+member_id;
        String query_stats = "SELECT * FROM health_entry WHERE member_id = "+member_id 
        + " ORDER BY recorded_at DESC LIMIT 1";
        String query_goals = "SELECT * FROM fitness_goal WHERE member_id = "+member_id;
        String query_classes ="SELECT * FROM group_class NATURAL JOIN (SELECT class_id FROM registers_for WHERE member_id = "+member_id+")";
        String query_sessions="SELECT * FROM trainer NATURAL JOIN(SELECT * FROM pt_session WHERE member_id = "+member_id+")";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            PreparedStatement pstmt = conn.prepareStatement(query_check);
            PreparedStatement pstmt2 = conn.prepareStatement(query_stats);
            PreparedStatement pstmt3 = conn.prepareStatement(query_goals);
            PreparedStatement pstmt4 = conn.prepareStatement(query_classes);
            PreparedStatement pstmt5 = conn.prepareStatement(query_sessions);
        ) {
                ResultSet rs = pstmt.executeQuery();
                    if (!rs.next()){
                        System.out.println("Unable to show member dashboard: Member with id "+ member_id+" not found!");
                        return;
                    }

                ResultSet rs2 = pstmt2.executeQuery();
                    if(!rs2.next()){
                        System.out.println("No health entries found for member with id "+member_id);
                    }
                    else{
                        System.out.println("Displaiying most recent health entry for member with id: "+member_id);
                        System.out.println("Entry Time: " + rs2.getString("recorded_at"));
                        System.out.println("Heart Rate: " + rs2.getString("heart_rate"));
                        System.out.println("Body Fat Percentage: " + rs2.getFloat("body_fat_pct"));
                        System.out.println("Weight: "+ rs2.getFloat("weight_kgs"));
                        System.out.println("Height: "+ rs2.getFloat("Height"));
                        System.out.println("Heart Rate: "+ rs2.getInt("heart_rate"));
                    }


                ResultSet rs3 = pstmt3.executeQuery();
                System.out.println("\nShowing fintess goals for member with id "+member_id);
                while(rs3.next()){
                    System.out.println("Goal id:"+rs3.getString("goal_id")+"\n"
                    +"Goal type: "+rs3.getString("goal_type")+'\n'
                    +"Start date: "+rs3.getDate("start_date")+'\n'
                    +"Target date: "+rs3.getDate("target_date")+'\n'
                    +"Status: "+rs3.getString("status")+'\n'
                    +"Target value: "+rs3.getFloat("target_value")+'\n');
                }

                ResultSet rs4 =pstmt4.executeQuery();
                System.out.println("Showing classes in which member "+member_id+" is registered in:\n");
                while(rs4.next()){
                    System.out.println("Class name: "+rs4.getString("class_name")+"\n"
                    +"Class date: "+rs4.getDate("class_date")+"\n"
                    +"Class id: "+rs4.getInt("class_id")+"\n"
                    +"Class status: "+rs4.getString("class_status")+"\n"
                    +"Room number: "+rs4.getString("room_id")+"\n");
                }

                ResultSet rs5=pstmt5.executeQuery();
                System.out.println("Showing personal training sessions in which member "+member_id+" is registered in:\n");
                while (rs5.next()){
                    System.out.println("Session date: "+rs5.getDate("session_date")+"\n"
                    +"Start time : "+rs5.getTimestamp("start_time")+"\n"
                    +"End time : "+rs5.getTimestamp("end_time")+"\n"
                    +"Status: "+rs5.getString("status")+"\n"
                    +"Room number: "+rs5.getInt("room_id")+"\n"
                    +"Trainer name : "+rs5.getString("first_name")+" "+rs5.getString("last_name")+"\n");

                }
          

            } catch (SQLException e) {
                e.printStackTrace();
        }
    }

    //this will thorw an sql stack trace if we try and add an already added member. 
    public void group_class_registration(int member_id, int class_id){
        String query_capacity = "SELECT g.class_id, g.class_name, g.max_capacity, COUNT(r.class_id) AS count "
        + "FROM group_class g LEFT JOIN registers_for r ON g.class_id = r.class_id "
        + "WHERE g.class_id = " + class_id
        + " GROUP BY g.class_id, g.class_name, g.max_capacity";
        String query_insert="INSERT INTO registers_for (member_id, class_id, registration_date) VALUES ("+member_id+","+class_id+", CURRENT_DATE)";

         try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        PreparedStatement pstmt = conn.prepareStatement(query_capacity);
        PreparedStatement pstmt2 = conn.prepareStatement(query_insert)){

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()){
                System.out.println("Class member count: "+rs.getInt("count")+"\n"
                +"class id: "+rs.getInt("class_id")+"\n"
                +"class capacity: "+rs.getInt("max_capacity")+"\n");
                if (rs.getInt("count")<rs.getInt("max_capacity")){
                    int rowsAffected = pstmt2.executeUpdate();
                    if (rowsAffected > 0) {
                        System.out.println("Member with id "+member_id+" inserted into class "+rs.getString("class_name")+" with id "+class_id);
                    } else {
                        System.out.println("Failed to add member");
                    }
                    
                }else{
                    System.out.println("MAX CAPACITY REACHED, unable to register member!");
                }
            
            } else {
                System.out.println("Class with id " + class_id + " not found!");
            }

        }    


         catch (SQLException e) {
            e.printStackTrace();
         }
    }


    //Registers a pt_session given the trainer has availability at the time, and the room has no pt sessions or group classes in it
    //DOES NOT update trainer availability afterwards for two reasons. First of all the assignment spec says that admin_staff should handle availability conflicts
    //and secondly, this function is already a beast with many lines and a lot of busines logic. 
    public void pt_session_registration(int member_id, int trainer_id, int room_id, Date day, Timestamp start_time, Timestamp end_time, int session_id){
        String query_availability = "SELECT * FROM trainer_availability NATURAL JOIN trainer WHERE trainer_id ="+trainer_id;
        String query_group_class_rooms ="SELECT * FROM group_class WHERE room_id = "+room_id;
        String query_pt_sessions ="SELECT * FROM pt_session WHERE room_id = "+room_id;
        String query_register_session="INSERT INTO pt_session (session_id, trainer_id, member_id, session_date, room_id, start_time, end_time, status) VALUES (?,?,?,?,?,?,?,?)";

        if (start_time.compareTo(end_time)>0){
            System.out.println("start time cannot be after end time.");
            return;
        }
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        PreparedStatement pstmt = conn.prepareStatement(query_availability);
        PreparedStatement pstmt2 = conn.prepareStatement(query_group_class_rooms);
        PreparedStatement pstmt3 =conn.prepareStatement(query_pt_sessions);
        PreparedStatement pstmt4 = conn.prepareStatement(query_register_session);){
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()){
                System.out.println("Availiability date: "+rs.getDate("day_of_week")+"\n"
                +"Start time: "+rs.getTimestamp("start_time")+"\n"
                +"End time: "+rs.getTimestamp("end_time")+"\n");

                if (day.equals(rs.getDate("day_of_week"))){
                    if(start_time.compareTo( rs.getTimestamp("start_time"))>=0&& end_time.compareTo( rs.getTimestamp("end_time"))<=0){
                        System.out.println("Matching time available with trainer!");

                        ResultSet rs2= pstmt2.executeQuery();
                        System.out.println("Checking for conlficting classes in room "+room_id);
                        while (rs2.next()){
                            System.out.println("class date: "+ rs2.getDate("class_date"));
                            System.out.println("class start time: "+ rs2.getTimestamp("start_time"));
                            System.out.println("class end time: "+ rs2.getTimestamp("end_time"));
                            if (day.equals(rs2.getDate("class_date"))){
                                if (!(start_time.compareTo(rs2.getTimestamp("end_time"))>=0 || end_time.compareTo(rs2.getTimestamp("start_time"))<=0)){
                                System.out.println("Error: conflicting class occuring in selected room at this time, unable to regsiter pt session!");
                                return;
                                }
                            }
                        }

                        System.out.println("No conflicting group classes occuring at this time, checking for conflicting pt sessions...");
                        ResultSet rs3= pstmt3.executeQuery();
                        while (rs3.next()){
                            System.out.println("session date: "+ rs3.getDate("session_date"));
                            System.out.println("session start time: "+ rs3.getTimestamp("start_time"));
                            System.out.println("session end time: "+ rs3.getTimestamp("end_time"));
                            if (day.equals(rs3.getDate("session_date"))){
                                if (!(start_time.compareTo(rs3.getTimestamp("end_time"))>=0 || end_time.compareTo(rs3.getTimestamp("start_time"))<=0)){
                                System.out.println("Error: conflicting session occuring in selected room at this time, unable to regsiter pt session!");
                                return;
                                }
                            }
                        }
                        
                        System.out.println("Trainer Availability Check PASSED");
                        System.out.println("No conflicting classes or sessions found");
                        System.out.println("Registering Personal Training Session...");

                        pstmt4.setInt(1, session_id);
                        pstmt4.setInt(2,trainer_id);
                        pstmt4.setInt(3,member_id);
                        pstmt4.setDate(4,day);
                        pstmt4.setInt(5,room_id);
                        pstmt4.setTimestamp(6,start_time);
                        pstmt4.setTimestamp(7,end_time);
                        pstmt4.setString(8,"scheduled");

                        int rowsAffected = pstmt4.executeUpdate();
                        if (rowsAffected > 0) {
                            System.out.println("Session with id "+session_id+" created on "+day+" starting at "+start_time+" and ending at "+end_time+"\n"
                            +"with member id "+member_id+" and trainer "+trainer_id+" in room "+room_id);
                            
                        } else {
                            System.out.println("Failed to add session");
                        }
                            



                        return;


                    } else{
                        System.out.println("mathching availability not found :(");
                    }
                }
                
            }

        }
        
        
        
        catch (SQLException e) {
            e.printStackTrace();
         }
    }

    public boolean idExists(String table, String column, int id) {
        String query = "SELECT 1 FROM " + table + " WHERE " + column + " = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
